package com.secretsanta.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.secretsanta.app.data.model.Assignment
import com.secretsanta.app.data.model.ChatMessage
import com.secretsanta.app.data.model.CustomSticker
import com.secretsanta.app.data.model.Exclusion
import com.secretsanta.app.data.model.SantaGroup
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.data.repository.SecretSantaRepository
import com.secretsanta.app.data.repository.TypingEvent
import com.secretsanta.app.ui.i18n.AppLanguage
import com.secretsanta.app.ui.i18n.LanguagePrefs
import com.secretsanta.app.ui.screens.ChatChannel
import com.secretsanta.app.util.NotificationHelper
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val language: AppLanguage = AppLanguage.EN,
    val isRestoringSession: Boolean = true,
    val isSignedIn: Boolean = false,
    val isOnboarding: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val currentUserId: String = "",
    val currentProfile: UserProfile = UserProfile(),
    val profilesById: Map<String, UserProfile> = emptyMap(),
    val groups: List<SantaGroup> = emptyList(),
    val selectedGroup: SantaGroup? = null,
    val groupMembers: List<UserProfile> = emptyList(),
    val groupExclusions: List<Exclusion> = emptyList(),
    val currentAssignment: Assignment? = null,
    val assignmentsByGroup: Map<String, Assignment> = emptyMap(),
    val activeChatChannel: ChatChannel = ChatChannel.None,
    val messages: List<ChatMessage> = emptyList(),
    val customStickers: List<CustomSticker> = emptyList(),
    val typingUserName: String? = null
)

class MainViewModel(
    private val repo: SecretSantaRepository = SecretSantaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var chatJob: Job? = null
    private var typingJob: Job? = null
    private var typingClearJob: Job? = null
    private var lastTypingSentMs = 0L
    private var appContext: Context? = null

    init {
        viewModelScope.launch {
            repo.sessionStatusFlow().collect { status ->
                when (status) {
                    is SessionStatus.Initializing -> {
                        _uiState.update { it.copy(isRestoringSession = true) }
                    }
                    is SessionStatus.Authenticated -> {
                        val uid = status.session.user?.id ?: repo.currentUserId()
                        if (uid != null && !_uiState.value.isSignedIn) {
                            loadInitialData(uid)
                        } else {
                            _uiState.update { it.copy(isRestoringSession = false) }
                        }
                    }
                    is SessionStatus.NotAuthenticated -> {
                        _uiState.update { it.copy(isRestoringSession = false) }
                    }
                    else -> {
                        _uiState.update { it.copy(isRestoringSession = false) }
                    }
                }
            }
        }
    }

    fun initLanguage(context: Context) {
        appContext = context.applicationContext
        val saved = LanguagePrefs.load(context)
        _uiState.update { it.copy(language = saved) }
    }

    fun setLanguage(context: Context, lang: AppLanguage) {
        LanguagePrefs.save(context, lang)
        _uiState.update { it.copy(language = lang) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    fun changePassword(newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, statusMessage = null) }
            runCatching {
                repo.updatePassword(newPassword)
                _uiState.update { it.copy(isLoading = false, statusMessage = "Password updated") }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        val msg = e.localizedMessage ?: "Something went wrong"
        return msg.substringBefore("URL:").substringBefore("Headers:").trim()
    }

    fun signIn(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                repo.signIn(username, password)
                val uid = repo.currentUserId() ?: error("Unable to sign in")
                loadInitialData(uid)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun signUp(username: String, password: String, firstName: String, lastName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val uid = repo.signUp(username, password)
                val newProfile = UserProfile(
                    id = uid,
                    firstName = firstName.trim(),
                    lastName = lastName.trim()
                )
                repo.upsertProfile(newProfile)
                _uiState.update {
                    it.copy(
                        isRestoringSession = false,
                        isLoading = false,
                        isSignedIn = true,
                        isOnboarding = true,
                        currentUserId = uid,
                        currentProfile = newProfile
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            chatJob?.cancel()
            typingJob?.cancel()
            typingClearJob?.cancel()
            repo.signOut()
            _uiState.update { AppUiState(language = it.language, isRestoringSession = false) }
        }
    }

    private fun loadInitialData(uid: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val profile = repo.getProfile(uid) ?: UserProfile(id = uid)
                val allProfiles = repo.getAllProfiles().associateBy { it.id }
                val groups = repo.getMyGroups()
                val assignments = repo.getMyAssignments().associateBy { it.groupId }
                val firstDrawn = groups.firstOrNull { it.isDrawn }
                val assignment = firstDrawn?.let { assignments[it.id] ?: repo.getMyAssignment(it.id) }
                val defaultChat = groups.firstOrNull()?.let { ChatChannel.Group(it) } ?: ChatChannel.None

                _uiState.update {
                    it.copy(
                        isRestoringSession = false,
                        isLoading = false,
                        isSignedIn = true,
                        isOnboarding = profile.firstName.isBlank(),
                        currentUserId = uid,
                        currentProfile = profile,
                        profilesById = allProfiles,
                        groups = groups,
                        selectedGroup = firstDrawn,
                        currentAssignment = assignment,
                        assignmentsByGroup = assignments,
                        activeChatChannel = defaultChat
                    )
                }
                if (defaultChat !is ChatChannel.None) {
                    loadMessages(defaultChat)
                }
                observeRealtimeMessages()
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun saveProfile(
        firstName: String,
        lastName: String,
        interests: List<String>,
        dislikes: List<String>,
        shirtSize: String,
        wishlist: String,
        newAvatarBytes: ByteArray?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val uid = _uiState.value.currentUserId
                val avatarUrl = if (newAvatarBytes != null) {
                    repo.uploadAvatar(uid, newAvatarBytes)
                } else {
                    _uiState.value.currentProfile.avatarUrl
                }
                val updated = _uiState.value.currentProfile.copy(
                    id = uid,
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    avatarUrl = avatarUrl,
                    interests = interests,
                    dislikes = dislikes,
                    shirtSize = shirtSize,
                    wishlist = wishlist.trim()
                )
                repo.upsertProfile(updated)
                val wasOnboarding = _uiState.value.isOnboarding
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isOnboarding = false,
                        currentProfile = updated,
                        profilesById = it.profilesById + (uid to updated)
                    )
                }
                if (wasOnboarding) {
                    loadInitialData(uid)
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun createGroup(name: String, budget: String, date: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val created = repo.createGroup(name, budget, date)
                val groups = repo.getMyGroups()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        groups = groups,
                        activeChatChannel = if (it.activeChatChannel is ChatChannel.None) ChatChannel.Group(created) else it.activeChatChannel
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun joinGroup(code: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                repo.joinGroupByCode(code)
                val groups = repo.getMyGroups()
                val allProfiles = repo.getAllProfiles().associateBy { it.id }
                val ch = if (_uiState.value.activeChatChannel is ChatChannel.None && groups.isNotEmpty()) {
                    ChatChannel.Group(groups.first())
                } else {
                    _uiState.value.activeChatChannel
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        groups = groups,
                        profilesById = allProfiles,
                        activeChatChannel = ch
                    )
                }
                if (ch !is ChatChannel.None) loadMessages(ch)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun openGroupDetail(group: SantaGroup) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    errorMessage = null,
                    selectedGroup = group,
                    groupMembers = emptyList(),
                    groupExclusions = emptyList()
                )
            }
            runCatching {
                val members = repo.getGroupMembers(group.id)
                val exclusions = repo.getExclusions(group.id)
                val assignment = if (group.isDrawn) repo.getMyAssignment(group.id) else null
                _uiState.update {
                    it.copy(
                        selectedGroup = group,
                        groupMembers = members,
                        groupExclusions = exclusions,
                        currentAssignment = assignment
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = friendlyError(e)) }
            }
        }
    }

    fun addExclusion(userA: String, userB: String) {
        val st = _uiState.value
        val groupId = st.selectedGroup?.id ?: return
        if (userA == userB) return
        val alreadyExists = st.groupExclusions.any {
            (it.userA == userA && it.userB == userB) || (it.userA == userB && it.userB == userA)
        }
        if (alreadyExists) return
        viewModelScope.launch {
            runCatching {
                repo.addExclusion(groupId, userA, userB)
                val exclusions = repo.getExclusions(groupId)
                _uiState.update { it.copy(groupExclusions = exclusions) }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = friendlyError(e)) }
            }
        }
    }

    fun removeExclusion(exclusionId: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        viewModelScope.launch {
            runCatching {
                repo.removeExclusion(exclusionId)
                val exclusions = repo.getExclusions(groupId)
                _uiState.update { it.copy(groupExclusions = exclusions) }
            }
        }
    }

    fun removeMemberFromGroup(groupId: String, userId: String) {
        viewModelScope.launch {
            runCatching {
                repo.removeGroupMember(groupId, userId)
                val members = repo.getGroupMembers(groupId)
                val exclusions = repo.getExclusions(groupId)
                _uiState.update {
                    it.copy(groupMembers = members, groupExclusions = exclusions)
                }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = friendlyError(e)) }
            }
        }
    }

    fun deleteGroup(groupId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                repo.deleteGroup(groupId)
                val groups = repo.getMyGroups()
                val nextChat = groups.firstOrNull()?.let { ChatChannel.Group(it) } ?: ChatChannel.None
                val firstDrawn = groups.firstOrNull { it.isDrawn }
                val nextAssignment = firstDrawn?.let { repo.getMyAssignment(it.id) }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        groups = groups,
                        selectedGroup = firstDrawn,
                        currentAssignment = nextAssignment,
                        activeChatChannel = nextChat
                    )
                }
                loadMessages(nextChat)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun performDraw(groupId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                repo.performDraw(groupId)
                val allProfiles = repo.getAllProfiles().associateBy { it.id }
                val groups = repo.getMyGroups()
                val assignments = repo.getMyAssignments().associateBy { it.groupId }
                val updatedGroup = groups.find { it.id == groupId }
                val assignment = assignments[groupId] ?: repo.getMyAssignment(groupId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        profilesById = allProfiles,
                        groups = groups,
                        selectedGroup = updatedGroup,
                        currentAssignment = assignment,
                        assignmentsByGroup = assignments
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = friendlyError(e)) }
            }
        }
    }

    fun ensureMatchLoaded() {
        viewModelScope.launch {
            runCatching {
                val allProfiles = repo.getAllProfiles().associateBy { it.id }
                val groups = repo.getMyGroups()
                val drawn = groups.filter { it.isDrawn }
                val target = _uiState.value.selectedGroup?.takeIf { it.isDrawn } ?: drawn.firstOrNull()
                val assignment = target?.let { repo.getMyAssignment(it.id) }
                _uiState.update {
                    it.copy(
                        profilesById = allProfiles,
                        groups = groups,
                        selectedGroup = target,
                        currentAssignment = assignment
                    )
                }
            }
        }
    }

    fun selectMatchGroup(group: SantaGroup) {
        viewModelScope.launch {
            val allProfiles = repo.getAllProfiles().associateBy { it.id }
            val assignment = repo.getMyAssignment(group.id)
            _uiState.update {
                it.copy(
                    profilesById = allProfiles,
                    selectedGroup = group,
                    currentAssignment = assignment
                )
            }
        }
    }

    fun updateGiftStatus(status: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        viewModelScope.launch {
            runCatching {
                repo.updateGiftStatus(groupId, status)
                _uiState.update {
                    it.copy(currentAssignment = it.currentAssignment?.copy(giftStatus = status))
                }
            }
        }
    }

    fun selectChatChannel(channel: ChatChannel) {
        loadMessages(channel)
    }

    private fun loadMessages(channel: ChatChannel) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeChatChannel = channel,
                    messages = emptyList(),
                    typingUserName = null,
                    errorMessage = null
                )
            }
            if (channel is ChatChannel.None) {
                _uiState.update { it.copy(customStickers = emptyList()) }
                return@launch
            }
            runCatching {
                val list = when (channel) {
                    is ChatChannel.None -> emptyList()
                    is ChatChannel.Group -> repo.getMessages("group", channel.group.id)
                    is ChatChannel.AnonThread -> repo.getAnonMessages(channel.group.id, channel.toGiftee)
                }
                val stickers = when (channel) {
                    is ChatChannel.Group -> repo.getCustomStickers(channel.group.id)
                    else -> emptyList()
                }
                _uiState.update { it.copy(messages = list, customStickers = stickers) }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = friendlyError(e)) }
            }
        }
    }

    fun createAndSendSticker(pngBytes: ByteArray) {
        val st = _uiState.value
        val uid = st.currentUserId
        if (uid.isBlank()) return
        val groupId = (st.activeChatChannel as? ChatChannel.Group)?.group?.id
        viewModelScope.launch {
            runCatching {
                val saved = repo.uploadAndSaveSticker(uid, groupId, pngBytes)
                _uiState.update { it.copy(customStickers = listOf(saved) + it.customStickers) }
                sendMessage("[imgsticker:${saved.imageUrl}]")
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = friendlyError(e)) }
            }
        }
    }

    fun sendMessage(body: String) {
        val channel = _uiState.value.activeChatChannel
        viewModelScope.launch {
            runCatching {
                val inserted = when (channel) {
                    is ChatChannel.None -> null
                    is ChatChannel.Group -> repo.sendMessage("group", body, groupId = channel.group.id)
                    is ChatChannel.AnonThread -> repo.sendAnonMessage(channel.group.id, channel.toGiftee, body)
                }
                if (inserted != null) {
                    _uiState.update {
                        val updated = if (it.messages.any { m -> m.id == inserted.id }) {
                            it.messages
                        } else {
                            it.messages + inserted
                        }
                        it.copy(messages = updated, errorMessage = null)
                    }
                }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = friendlyError(e)) }
            }
        }
    }

    private fun currentChannelKey(ch: ChatChannel): String = when (ch) {
        is ChatChannel.None -> ""
        is ChatChannel.Group -> "group:${ch.group.id}"
        is ChatChannel.AnonThread -> "anon:${ch.group.id}"
    }

    fun notifyTyping() {
        val now = System.currentTimeMillis()
        if (now - lastTypingSentMs < 1500L) return
        val st = _uiState.value
        val key = currentChannelKey(st.activeChatChannel)
        if (key.isBlank() || st.currentUserId.isBlank()) return
        lastTypingSentMs = now
        val name = if (st.activeChatChannel is ChatChannel.AnonThread && st.activeChatChannel.toGiftee) {
            "Secret Santa"
        } else {
            st.currentProfile.firstName.ifBlank { st.currentProfile.fullName }
        }
        viewModelScope.launch {
            runCatching {
                repo.sendTyping(TypingEvent(channelKey = key, senderId = st.currentUserId, senderName = name))
            }
        }
    }

    private fun observeRealtimeMessages() {
        chatJob?.cancel()
        typingJob?.cancel()
        chatJob = viewModelScope.launch {
            runCatching {
                repo.observeNewMessages("public-messages").collect { msg ->
                    val st = _uiState.value
                    if (msg.senderId != st.currentUserId) {
                        val title = if (msg.channelType == "anon" && msg.isFromSanta) {
                            "Your Secret Santa"
                        } else {
                            st.profilesById[msg.senderId]?.fullName ?: "Secret Santa"
                        }
                        appContext?.let { NotificationHelper.showChatNotification(it, title, msg.body) }
                    }
                    val matchesActive = when (val ch = st.activeChatChannel) {
                        is ChatChannel.None -> false
                        is ChatChannel.Group -> msg.channelType == "group" && msg.groupId == ch.group.id
                        is ChatChannel.AnonThread -> msg.channelType == "anon" && msg.groupId == ch.group.id &&
                            ((ch.toGiftee && ((msg.isFromSanta && msg.senderId == st.currentUserId) || (!msg.isFromSanta && msg.recipientId == st.currentUserId))) ||
                                (!ch.toGiftee && ((!msg.isFromSanta && msg.senderId == st.currentUserId) || (msg.isFromSanta && msg.recipientId == st.currentUserId))))
                    }
                    if (matchesActive) {
                        val masked = if (msg.channelType == "anon" && msg.isFromSanta && msg.senderId != st.currentUserId) {
                            msg.copy(senderId = "00000000-0000-0000-0000-000000000000")
                        } else {
                            msg
                        }
                        _uiState.update {
                            val updated = if (masked.id.isNotBlank() && it.messages.any { m -> m.id == masked.id }) {
                                it.messages
                            } else {
                                it.messages + masked
                            }
                            it.copy(messages = updated, typingUserName = null)
                        }
                    }
                }
            }
        }
        typingJob = viewModelScope.launch {
            runCatching {
                repo.ensureRealtimeChannel("public-messages")
                repo.observeTypingEvents()?.collect { ev ->
                    val st = _uiState.value
                    val matchesChannel = when (val ch = st.activeChatChannel) {
                        is ChatChannel.Group -> ev.channelKey == "group:${ch.group.id}"
                        is ChatChannel.AnonThread -> ev.channelKey == "anon:${ch.group.id}"
                        is ChatChannel.None -> false
                    }
                    if (ev.senderId != st.currentUserId && matchesChannel) {
                        _uiState.update { it.copy(typingUserName = ev.senderName) }
                        typingClearJob?.cancel()
                        typingClearJob = viewModelScope.launch {
                            delay(3000L)
                            _uiState.update { it.copy(typingUserName = null) }
                        }
                    }
                }
            }
        }
    }
}
