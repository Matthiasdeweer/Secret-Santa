package com.secretsanta.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.secretsanta.app.data.model.Assignment
import com.secretsanta.app.data.model.ChatMessage
import com.secretsanta.app.data.model.CustomSticker
import com.secretsanta.app.data.model.SantaGroup
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.ui.components.PeekingBlackCat
import com.secretsanta.app.ui.components.SelectablePillChip
import com.secretsanta.app.ui.components.StickerMakerDialog
import com.secretsanta.app.ui.components.UserAvatar
import com.secretsanta.app.ui.i18n.AppStrings
import com.secretsanta.app.ui.theme.BorderLight
import com.secretsanta.app.ui.theme.SantaBlush
import com.secretsanta.app.ui.theme.SantaRed
import com.secretsanta.app.ui.theme.SurfaceWhite
import com.secretsanta.app.ui.theme.TextPrimary
import com.secretsanta.app.ui.theme.TextSecondary

sealed class ChatChannel {
    data object None : ChatChannel()
    data class Group(val group: SantaGroup) : ChatChannel()
    data class AnonThread(val group: SantaGroup, val toGiftee: Boolean, val label: String) : ChatChannel()
}

private val CHAT_STICKERS = listOf(
    "🎅", "🎄", "🎁", "⛄", "🦌", "❄️", "🔔", "🧦",
    "🍪", "✨", "🎉", "❤️", "😂", "🤔", "👍", "🤫"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    strings: AppStrings,
    currentUserId: String,
    groups: List<SantaGroup>,
    profilesById: Map<String, UserProfile>,
    assignmentsByGroup: Map<String, Assignment> = emptyMap(),
    activeChannel: ChatChannel,
    messages: List<ChatMessage>,
    customStickers: List<CustomSticker> = emptyList(),
    typingUserName: String? = null,
    errorMessage: String? = null,
    onSelectChannel: (ChatChannel) -> Unit,
    onSendMessage: (String) -> Unit,
    onCreateSticker: (ByteArray) -> Unit = {},
    onTyping: () -> Unit = {}
) {
    var draft by remember { mutableStateOf("") }
    var showStickers by remember { mutableStateOf(false) }
    var showStickerMaker by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Channel selector header (only Party groups & Anon Santa Q&A — no General chat)
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(strings.chatTitle, style = MaterialTheme.typography.headlineMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groups.forEach { group ->
                        SelectablePillChip(
                            label = group.name,
                            selected = (activeChannel as? ChatChannel.Group)?.group?.id == group.id,
                            onClick = { onSelectChannel(ChatChannel.Group(group)) }
                        )
                    }
                }
                val drawnGroups = groups.filter { it.isDrawn }
                if (drawnGroups.isNotEmpty()) {
                    Text(
                        text = "Anonymous Secret Santa",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        drawnGroups.forEach { group ->
                            val gifteeName = assignmentsByGroup[group.id]?.receiverId
                                ?.let { profilesById[it]?.firstName }
                                ?.takeIf { it.isNotBlank() } ?: "Giftee"
                            val toGifteeLabel = "🎁 To: $gifteeName (${group.name})"
                            SelectablePillChip(
                                label = toGifteeLabel,
                                selected = (activeChannel as? ChatChannel.AnonThread)?.let {
                                    it.group.id == group.id && it.toGiftee
                                } == true,
                                onClick = {
                                    onSelectChannel(ChatChannel.AnonThread(group, toGiftee = true, label = toGifteeLabel))
                                }
                            )
                            val fromSantaLabel = "🎅 From: ${strings.yourSecretSanta} (${group.name})"
                            SelectablePillChip(
                                label = fromSantaLabel,
                                selected = (activeChannel as? ChatChannel.AnonThread)?.let {
                                    it.group.id == group.id && !it.toGiftee
                                } == true,
                                onClick = {
                                    onSelectChannel(ChatChannel.AnonThread(group, toGiftee = false, label = fromSantaLabel))
                                }
                            )
                        }
                    }
                }
            }
        }

        if (activeChannel is ChatChannel.None) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Text(
                        text = strings.noChatGroups,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
            return@Column
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id.ifBlank { "${it.senderId}-${it.createdAt}-${it.body}" } }) { msg ->
                val isMe = msg.senderId == currentUserId
                val senderProfile = profilesById[msg.senderId]
                val displayName = when {
                    msg.channelType == "anon" && msg.isFromSanta && !isMe -> strings.yourSecretSanta
                    isMe -> strings.youLabel
                    else -> senderProfile?.fullName ?: "Friend"
                }
                val isEmojiSticker = msg.body.startsWith("[sticker:") && msg.body.endsWith("]")
                val stickerGlyph = if (isEmojiSticker) msg.body.removePrefix("[sticker:").removeSuffix("]") else ""
                val isImgSticker = msg.body.startsWith("[imgsticker:") && msg.body.endsWith("]")
                val imgStickerUrl = if (isImgSticker) msg.body.removePrefix("[imgsticker:").removeSuffix("]") else ""

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (!isMe) {
                        UserAvatar(
                            name = if (msg.channelType == "anon" && msg.isFromSanta) "?" else displayName,
                            avatarUrl = if (msg.channelType == "anon" && msg.isFromSanta) "" else senderProfile?.avatarUrl.orEmpty(),
                            size = 32.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }

                    if (isImgSticker) {
                        Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                            if (!isMe) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            AsyncImage(
                                model = imgStickerUrl,
                                contentDescription = "Sticker",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    } else if (isEmojiSticker) {
                        Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                            if (!isMe) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            Text(text = stickerGlyph, fontSize = 46.sp)
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isMe) SantaRed else SurfaceWhite,
                            border = if (isMe) null else BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                if (!isMe) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = msg.body,
                                    color = if (isMe) Color.White else TextPrimary,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // Peeking Black Cat typing indicator (like Snapchat Bitmoji)
        if (!typingUserName.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                PeekingBlackCat(modifier = Modifier.size(width = 48.dp, height = 38.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$typingUserName...",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }

        // Sticker tray
        if (showStickers) {
            Surface(
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            strings.stickersLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SantaRed,
                            modifier = Modifier.clickable { showStickerMaker = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Brush,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "+ Draw",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        customStickers.forEach { cs ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SantaBlush,
                                modifier = Modifier.clickable {
                                    onSendMessage("[imgsticker:${cs.imageUrl}]")
                                    showStickers = false
                                }
                            ) {
                                AsyncImage(
                                    model = cs.imageUrl,
                                    contentDescription = "Custom Sticker",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .padding(4.dp)
                                )
                            }
                        }
                        CHAT_STICKERS.forEach { sticker ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SantaBlush,
                                modifier = Modifier.clickable {
                                    onSendMessage("[sticker:$sticker]")
                                    showStickers = false
                                }
                            ) {
                                Text(
                                    text = sticker,
                                    fontSize = 28.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = SantaRed,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        // Input bar
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showStickers = !showStickers }) {
                    Icon(
                        Icons.Outlined.EmojiEmotions,
                        contentDescription = strings.stickersLabel,
                        tint = if (showStickers) SantaRed else TextSecondary
                    )
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = {
                        draft = it
                        if (it.isNotBlank()) onTyping()
                    },
                    placeholder = { Text(strings.messageHint) },
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = SantaRed,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send")
                }
            }
        }
    }

    if (showStickerMaker) {
        StickerMakerDialog(
            onDismiss = { showStickerMaker = false },
            onSaveSticker = { pngBytes ->
                showStickerMaker = false
                showStickers = false
                onCreateSticker(pngBytes)
            }
        )
    }
}
