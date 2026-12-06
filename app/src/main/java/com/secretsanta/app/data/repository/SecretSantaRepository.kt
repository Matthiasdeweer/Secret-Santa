package com.secretsanta.app.data.repository

import com.secretsanta.app.data.model.Assignment
import com.secretsanta.app.data.model.ChatMessage
import com.secretsanta.app.data.model.CustomSticker
import com.secretsanta.app.data.model.Exclusion
import com.secretsanta.app.data.model.GroupMember
import com.secretsanta.app.data.model.SantaGroup
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.broadcast
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

@Serializable
private data class NewChatMessage(
    @SerialName("channel_type") val channelType: String,
    @SerialName("group_id") val groupId: String? = null,
    @SerialName("sender_id") val senderId: String,
    @SerialName("recipient_id") val recipientId: String? = null,
    @SerialName("is_from_santa") val isFromSanta: Boolean,
    val body: String
)

@Serializable
data class TypingEvent(
    val channelKey: String,
    val senderId: String,
    val senderName: String
)

class SecretSantaRepository {
    private val client = SupabaseClientProvider.client
    private val json = Json { ignoreUnknownKeys = true }
    private var realtimeChannel: RealtimeChannel? = null

    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id

    fun sessionStatusFlow(): Flow<SessionStatus> = client.auth.sessionStatus

    /**
     * Converts any UTF-8 username (Latin, Cyrillic, Turkish, Spanish, French)
     * into a deterministic ASCII email for Supabase Auth so users never need an email.
     */
    private fun usernameToInternalEmail(username: String): String {
        val hex = username.trim().lowercase()
            .toByteArray(Charsets.UTF_8)
            .joinToString("") { "%02x".format(it) }
        return "u_$hex@secretsanta.app"
    }

    suspend fun signUp(username: String, password: String): String {
        val internalEmail = usernameToInternalEmail(username)
        client.auth.signUpWith(Email) {
            this.email = internalEmail
            this.password = password
        }
        return currentUserId() ?: throw IllegalStateException("Disable 'Confirm email' in Supabase Auth settings.")
    }

    suspend fun signIn(username: String, password: String) {
        val internalEmail = usernameToInternalEmail(username)
        client.auth.signInWith(Email) {
            this.email = internalEmail
            this.password = password
        }
    }

    suspend fun updatePassword(newPassword: String) {
        client.auth.updateUser {
            password = newPassword
        }
    }

    suspend fun signOut() {
        closeRealtime()
        client.auth.signOut()
    }

    suspend fun closeRealtime() {
        runCatching {
            realtimeChannel?.unsubscribe()
        }
        realtimeChannel = null
    }

    suspend fun getProfile(userId: String): UserProfile? {
        return client.from("profiles")
            .select {
                filter { eq("id", userId) }
            }
            .decodeSingleOrNull<UserProfile>()
    }

    suspend fun getAllProfiles(): List<UserProfile> {
        return client.from("profiles")
            .select()
            .decodeList<UserProfile>()
    }

    suspend fun upsertProfile(profile: UserProfile) {
        client.from("profiles").upsert(profile)
    }

    suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): String {
        val path = "$userId/avatar_${System.currentTimeMillis()}.jpg"
        val bucket = client.storage.from("avatars")
        bucket.upload(path, imageBytes) {
            upsert = true
        }
        return bucket.publicUrl(path)
    }

    suspend fun getMyGroups(): List<SantaGroup> {
        return client.from("groups")
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<SantaGroup>()
    }

    suspend fun createGroup(name: String, budget: String, exchangeDate: String): SantaGroup {
        val uid = currentUserId() ?: error("Not signed in")
        val code = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        val group = SantaGroup(
            name = name.trim(),
            inviteCode = code,
            budget = budget.trim(),
            exchangeDate = exchangeDate.trim(),
            createdBy = uid
        )
        val created = client.from("groups")
            .insert(group) { select() }
            .decodeSingle<SantaGroup>()

        client.from("group_members").insert(
            GroupMember(groupId = created.id, userId = uid)
        )
        return created
    }

    suspend fun joinGroupByCode(code: String) {
        client.postgrest.rpc(
            function = "join_group_by_code",
            parameters = buildJsonObject { put("p_code", code.trim()) }
        )
    }

    suspend fun getGroupMembers(groupId: String): List<UserProfile> {
        val memberRows = client.from("group_members")
            .select { filter { eq("group_id", groupId) } }
            .decodeList<GroupMember>()
        val ids = memberRows.map { it.userId }.toSet()
        if (ids.isEmpty()) return emptyList()
        return getAllProfiles().filter { it.id in ids }
    }

    suspend fun getExclusions(groupId: String): List<Exclusion> {
        return client.from("exclusions")
            .select { filter { eq("group_id", groupId) } }
            .decodeList<Exclusion>()
    }

    suspend fun addExclusion(groupId: String, userA: String, userB: String) {
        client.from("exclusions").insert(
            Exclusion(groupId = groupId, userA = userA, userB = userB)
        )
    }

    suspend fun removeExclusion(exclusionId: String) {
        client.from("exclusions").delete {
            filter { eq("id", exclusionId) }
        }
    }

    suspend fun performDraw(groupId: String) {
        client.postgrest.rpc(
            function = "perform_secret_santa_draw",
            parameters = buildJsonObject { put("p_group_id", groupId) }
        )
    }

    suspend fun removeGroupMember(groupId: String, userId: String) {
        client.postgrest.rpc(
            function = "remove_group_member",
            parameters = buildJsonObject {
                put("p_group_id", groupId)
                put("p_user_id", userId)
            }
        )
    }

    suspend fun deleteGroup(groupId: String) {
        client.postgrest.rpc(
            function = "delete_group",
            parameters = buildJsonObject { put("p_group_id", groupId) }
        )
    }

    suspend fun getMyAssignment(groupId: String): Assignment? {
        val uid = currentUserId() ?: return null
        return client.from("assignments")
            .select {
                filter {
                    eq("group_id", groupId)
                    eq("giver_id", uid)
                }
            }
            .decodeSingleOrNull<Assignment>()
    }

    suspend fun getMyAssignments(): List<Assignment> {
        val uid = currentUserId() ?: return emptyList()
        return client.from("assignments")
            .select {
                filter { eq("giver_id", uid) }
            }
            .decodeList<Assignment>()
    }

    suspend fun updateGiftStatus(groupId: String, status: String) {
        val uid = currentUserId() ?: return
        client.from("assignments").update(
            { set("gift_status", status) }
        ) {
            filter {
                eq("group_id", groupId)
                eq("giver_id", uid)
            }
        }
    }

    suspend fun getMessages(channelType: String, groupId: String? = null): List<ChatMessage> {
        return client.from("messages")
            .select {
                filter {
                    eq("channel_type", channelType)
                    if (groupId != null) {
                        eq("group_id", groupId)
                    }
                }
                order("created_at", Order.ASCENDING)
            }
            .decodeList<ChatMessage>()
    }

    suspend fun getAnonMessages(groupId: String, withGiftee: Boolean): List<ChatMessage> {
        return client.postgrest.rpc(
            function = "get_anon_messages",
            parameters = buildJsonObject {
                put("p_group_id", groupId)
                put("p_with_giftee", withGiftee)
            }
        ).decodeList<ChatMessage>()
    }

    suspend fun sendAnonMessage(groupId: String, toGiftee: Boolean, body: String): ChatMessage? {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        return client.postgrest.rpc(
            function = "send_anon_message",
            parameters = buildJsonObject {
                put("p_group_id", groupId)
                put("p_to_giftee", toGiftee)
                put("p_body", trimmed)
            }
        ).decodeSingle<ChatMessage>()
    }

    suspend fun sendMessage(
        channelType: String,
        body: String,
        groupId: String? = null,
        recipientId: String? = null,
        isFromSanta: Boolean = false
    ): ChatMessage? {
        val uid = currentUserId() ?: error("Not signed in")
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        return client.from("messages").insert(
            NewChatMessage(
                channelType = channelType,
                groupId = groupId,
                senderId = uid,
                recipientId = recipientId,
                isFromSanta = isFromSanta,
                body = trimmed
            )
        ) { select() }.decodeSingle<ChatMessage>()
    }

    suspend fun ensureRealtimeChannel(channelName: String): RealtimeChannel {
        realtimeChannel?.let { return it }
        val ch = client.channel(channelName)
        realtimeChannel = ch
        return ch
    }

    suspend fun observeNewMessages(channelName: String): Flow<ChatMessage> {
        val channel = ensureRealtimeChannel(channelName)
        val flow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
            table = "messages"
        }.map { action ->
            json.decodeFromString(ChatMessage.serializer(), action.record.toString())
        }
        channel.subscribe()
        return flow
    }

    fun observeTypingEvents(): Flow<TypingEvent>? {
        return realtimeChannel?.broadcastFlow<TypingEvent>(event = "typing")
    }

    suspend fun sendTyping(event: TypingEvent) {
        realtimeChannel?.broadcast(event = "typing", message = event)
    }

    suspend fun getCustomStickers(groupId: String?): List<CustomSticker> {
        return client.from("custom_stickers")
            .select {
                if (groupId != null) {
                    filter { eq("group_id", groupId) }
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<CustomSticker>()
    }

    suspend fun uploadAndSaveSticker(userId: String, groupId: String?, pngBytes: ByteArray): CustomSticker {
        val path = "$userId/sticker_${System.currentTimeMillis()}.png"
        val bucket = client.storage.from("avatars")
        bucket.upload(path, pngBytes) {
            upsert = true
        }
        val url = bucket.publicUrl(path)
        return client.from("custom_stickers")
            .insert(
                CustomSticker(
                    groupId = groupId,
                    createdBy = userId,
                    imageUrl = url
                )
            ) { select() }
            .decodeSingle<CustomSticker>()
    }
}
