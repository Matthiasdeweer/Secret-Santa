package com.secretsanta.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.secretsanta.app.data.model.ChatMessage
import com.secretsanta.app.data.model.SantaGroup
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.ui.components.SelectablePillChip
import com.secretsanta.app.ui.components.UserAvatar
import com.secretsanta.app.ui.theme.BorderLight
import com.secretsanta.app.ui.theme.SantaRed
import com.secretsanta.app.ui.theme.SurfaceWhite
import com.secretsanta.app.ui.theme.TextPrimary
import com.secretsanta.app.ui.theme.TextSecondary

sealed class ChatChannel {
    data object General : ChatChannel()
    data class Group(val group: SantaGroup) : ChatChannel()
    data class AnonSanta(val recipientId: String, val recipientName: String, val isFromSanta: Boolean) : ChatChannel()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    currentUserId: String,
    groups: List<SantaGroup>,
    profilesById: Map<String, UserProfile>,
    activeChannel: ChatChannel,
    messages: List<ChatMessage>,
    onSelectChannel: (ChatChannel) -> Unit,
    onSendMessage: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Channel selector header
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Chat", style = MaterialTheme.typography.headlineMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectablePillChip(
                        label = "General",
                        selected = activeChannel is ChatChannel.General,
                        onClick = { onSelectChannel(ChatChannel.General) }
                    )
                    groups.forEach { group ->
                        SelectablePillChip(
                            label = group.name,
                            selected = (activeChannel as? ChatChannel.Group)?.group?.id == group.id,
                            onClick = { onSelectChannel(ChatChannel.Group(group)) }
                        )
                    }
                    if (activeChannel is ChatChannel.AnonSanta) {
                        SelectablePillChip(
                            label = "Anon: ${activeChannel.recipientName}",
                            selected = true,
                            onClick = {}
                        )
                    }
                }
            }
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
                    msg.channelType == "anon" && msg.isFromSanta && !isMe -> "Your Secret Santa"
                    isMe -> "You"
                    else -> senderProfile?.fullName ?: "Friend"
                }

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

        // Input bar
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a message...") },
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
}
