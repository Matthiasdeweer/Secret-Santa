package com.secretsanta.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.secretsanta.app.ui.screens.AuthScreen
import com.secretsanta.app.ui.screens.ChatChannel
import com.secretsanta.app.ui.screens.ChatScreen
import com.secretsanta.app.ui.screens.GroupDetailScreen
import com.secretsanta.app.ui.screens.GroupsScreen
import com.secretsanta.app.ui.screens.MatchScreen
import com.secretsanta.app.ui.screens.ProfileQuestionnaireScreen
import com.secretsanta.app.ui.theme.BackgroundOffWhite
import com.secretsanta.app.ui.theme.SantaBlush
import com.secretsanta.app.ui.theme.SantaRed
import com.secretsanta.app.ui.theme.SecretSantaTheme
import com.secretsanta.app.ui.theme.SurfaceWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SecretSantaTheme {
                SecretSantaRoot()
            }
        }
    }
}

@Composable
private fun SecretSantaRoot(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var viewingGroupDetail by remember { mutableStateOf(false) }

    when {
        !state.isSignedIn -> {
            AuthScreen(
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                onSignIn = vm::signIn,
                onSignUp = vm::signUp
            )
        }

        state.isOnboarding -> {
            ProfileQuestionnaireScreen(
                profile = state.currentProfile,
                isLoading = state.isLoading,
                isOnboarding = true,
                onSaveProfile = vm::saveProfile
            )
        }

        viewingGroupDetail && state.selectedGroup != null -> {
            val grp = state.selectedGroup!!
            GroupDetailScreen(
                group = grp,
                currentUserId = state.currentUserId,
                members = state.groupMembers,
                exclusions = state.groupExclusions,
                onBack = { viewingGroupDetail = false },
                onOpenGroupChat = {
                    viewingGroupDetail = false
                    vm.selectChatChannel(ChatChannel.Group(grp))
                    selectedTab = 1
                },
                onOpenMatch = {
                    viewingGroupDetail = false
                    vm.selectMatchGroup(grp)
                    selectedTab = 2
                },
                onAddExclusion = vm::addExclusion,
                onRemoveExclusion = vm::removeExclusion,
                onPerformDraw = { vm.performDraw(grp.id) }
            )
        }

        else -> {
            Scaffold(
                containerColor = BackgroundOffWhite,
                bottomBar = {
                    NavigationBar(containerColor = SurfaceWhite) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SantaRed,
                            selectedTextColor = SantaRed,
                            indicatorColor = SantaBlush
                        )
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.Outlined.Groups, contentDescription = "Groups") },
                            label = { Text("Groups") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Chat") },
                            label = { Text("Chat") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Outlined.CardGiftcard, contentDescription = "My Match") },
                            label = { Text("My Match") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.Outlined.PersonOutline, contentDescription = "Profile") },
                            label = { Text("Profile") },
                            colors = navColors
                        )
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    when (selectedTab) {
                        0 -> GroupsScreen(
                            groups = state.groups,
                            onCreateGroup = vm::createGroup,
                            onJoinGroup = vm::joinGroup,
                            onSelectGroup = { group ->
                                vm.openGroupDetail(group)
                                viewingGroupDetail = true
                            }
                        )

                        1 -> ChatScreen(
                            currentUserId = state.currentUserId,
                            groups = state.groups,
                            profilesById = state.profilesById,
                            activeChannel = state.activeChatChannel,
                            messages = state.messages,
                            onSelectChannel = vm::selectChatChannel,
                            onSendMessage = vm::sendMessage
                        )

                        2 -> {
                            val drawnGroups = state.groups.filter { it.isDrawn }
                            val receiver = state.currentAssignment?.receiverId?.let { state.profilesById[it] }
                            MatchScreen(
                                drawnGroups = drawnGroups,
                                selectedGroup = state.selectedGroup,
                                assignment = state.currentAssignment,
                                receiverProfile = receiver,
                                onSelectGroup = vm::selectMatchGroup,
                                onUpdateGiftStatus = vm::updateGiftStatus,
                                onOpenAnonChat = { receiverId, receiverName ->
                                    vm.selectChatChannel(
                                        ChatChannel.AnonSanta(
                                            recipientId = receiverId,
                                            recipientName = receiverName,
                                            isFromSanta = true
                                        )
                                    )
                                    selectedTab = 1
                                }
                            )
                        }

                        3 -> ProfileQuestionnaireScreen(
                            profile = state.currentProfile,
                            isLoading = state.isLoading,
                            isOnboarding = false,
                            onSaveProfile = vm::saveProfile,
                            onSignOut = vm::signOut
                        )
                    }
                }
            }
        }
    }
}
