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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.secretsanta.app.data.model.Assignment
import com.secretsanta.app.data.model.QuestionnaireCatalog
import com.secretsanta.app.data.model.SantaGroup
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.ui.components.ReadOnlyTagChip
import com.secretsanta.app.ui.components.SelectablePillChip
import com.secretsanta.app.ui.components.UserAvatar
import com.secretsanta.app.ui.theme.BorderLight
import com.secretsanta.app.ui.theme.SantaRed
import com.secretsanta.app.ui.theme.SurfaceWhite
import com.secretsanta.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchScreen(
    drawnGroups: List<SantaGroup>,
    selectedGroup: SantaGroup?,
    assignment: Assignment?,
    receiverProfile: UserProfile?,
    onSelectGroup: (SantaGroup) -> Unit,
    onUpdateGiftStatus: (status: String) -> Unit,
    onOpenAnonChat: (receiverId: String, receiverName: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("My Match", style = MaterialTheme.typography.headlineMedium)

        if (drawnGroups.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("No draw yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Once a group creator taps \"Draw Names\", your Secret Santa match will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            return
        }

        if (drawnGroups.size > 1) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                drawnGroups.forEach { group ->
                    SelectablePillChip(
                        label = group.name,
                        selected = selectedGroup?.id == group.id,
                        onClick = { onSelectGroup(group) }
                    )
                }
            }
        }

        if (receiverProfile != null && assignment != null) {
            // Clean Red Reveal Card (inspired by reference template, zero clutter)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SantaRed,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "You are Secret Santa for",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    UserAvatar(
                        name = receiverProfile.fullName,
                        avatarUrl = receiverProfile.avatarUrl,
                        size = 84.dp
                    )
                    Text(
                        text = receiverProfile.fullName,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    if (!selectedGroup?.budget.isNullOrBlank()) {
                        Text(
                            text = "Budget: ${selectedGroup?.budget}",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Anonymous Q&A button
            Button(
                onClick = { onOpenAnonChat(receiverProfile.id, receiverProfile.fullName) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceWhite, contentColor = SantaRed),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Outlined.QuestionAnswer, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ask ${receiverProfile.firstName} Anonymously", fontWeight = FontWeight.SemiBold)
            }

            // Giftee Questionnaire Answers
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("What They Like", style = MaterialTheme.typography.titleMedium)
                    if (receiverProfile.interests.isEmpty()) {
                        Text("No preferences selected yet.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            receiverProfile.interests.forEach { ReadOnlyTagChip(label = it) }
                        }
                    }

                    if (receiverProfile.dislikes.isNotEmpty()) {
                        Text("Allergies / Avoid", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            receiverProfile.dislikes.forEach { ReadOnlyTagChip(label = it, isWarning = true) }
                        }
                    }

                    if (receiverProfile.shirtSize.isNotBlank()) {
                        Text(
                            text = "T-Shirt / Hoodie Size: ${receiverProfile.shirtSize}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (receiverProfile.wishlist.isNotBlank()) {
                        Text("Wishlist Notes", style = MaterialTheme.typography.titleMedium)
                        Text(receiverProfile.wishlist, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            // Zero-cost local gift idea propositions
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Gift Ideas Based on Their Picks", style = MaterialTheme.typography.titleMedium)
                    QuestionnaireCatalog.suggestGiftIdeas(receiverProfile.interests).forEach { idea ->
                        Text("• $idea", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            // Private Gift Status Tracker
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Your Gift Progress (Private)", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuestionnaireCatalog.giftStatuses.forEach { status ->
                            SelectablePillChip(
                                label = status,
                                selected = assignment.giftStatus == status,
                                onClick = { onUpdateGiftStatus(status) }
                            )
                        }
                    }
                }
            }
        }
    }
}
