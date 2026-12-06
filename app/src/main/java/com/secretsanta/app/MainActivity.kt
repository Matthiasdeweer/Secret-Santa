package com.secretsanta.app.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.secretsanta.app.ui.i18n.stringsFor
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
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {}
    LaunchedEffect(Unit) {
        vm.initLanguage(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val state by vm.uiState.collectAsState()
    val strings = remember(state.language) { stringsFor(state.language) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var viewingGroupDetail by remember { mutableStateOf(false) }

    when {
        state.isRestoringSession -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SantaRed)
            }
        }

        !state.isSignedIn -> {
            AuthScreen(
                language = state.language,
                strings = strings,
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                onSelectLanguage = { vm.setLanguage(context, it) },
                onSignIn = vm::signIn,
                onSignUp = vm::signUp
            )
        }

        state.isOnboarding -> {
            ProfileQuestionnaireScreen(
                profile = state.currentProfile,
                language = state.language,
                strings = strings,
                isLoading = state.isLoading,
                isOnboarding = true,
                onSelectLanguage = { vm.setLanguage(context, it) },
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
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                onBack = {
                    vm.clearError()
                    viewingGroupDetail = false
                },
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
                onRemoveMember = { userId -> vm.removeMemberFromGroup(grp.id, userId) },
                onDeleteGroup = {
                    viewingGroupDetail = false
                    vm.deleteGroup(grp.id)
                },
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
                            icon = { Icon(Icons.Outlined.Groups, contentDescription = strings.navGroups) },
                            label = { Text(strings.navGroups) },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = strings.navChat) },
                            label = { Text(strings.navChat) },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = {
                                selectedTab = 2
                                vm.ensureMatchLoaded()
                            },
                            icon = { Icon(Icons.Outlined.CardGiftcard, contentDescription = strings.navMatch) },
                            label = { Text(strings.navMatch) },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.Outlined.PersonOutline, contentDescription = strings.navProfile) },
                            label = { Text(strings.navProfile) },
                            colors = navColors
                        )
                    }
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .padding(padding)
                        .consumeWindowInsets(padding)
                ) {
                    when (selectedTab) {
                        0 -> GroupsScreen(
                            strings = strings,
                            groups = state.groups,
                            errorMessage = state.errorMessage,
                            onCreateGroup = vm::createGroup,
                            onJoinGroup = vm::joinGroup,
                            onSelectGroup = { group ->
                                vm.openGroupDetail(group)
                                viewingGroupDetail = true
                            }
                        )

                        1 -> ChatScreen(
                            strings = strings,
                            currentUserId = state.currentUserId,
                            groups = state.groups,
                            profilesById = state.profilesById,
                            assignmentsByGroup = state.assignmentsByGroup,
                            activeChannel = state.activeChatChannel,
                            messages = state.messages,
                            customStickers = state.customStickers,
                            typingUserName = state.typingUserName,
                            errorMessage = state.errorMessage,
                            onSelectChannel = vm::selectChatChannel,
                            onSendMessage = vm::sendMessage,
                            onCreateSticker = vm::createAndSendSticker,
                            onTyping = vm::notifyTyping
                        )

                        2 -> {
                            val drawnGroups = state.groups.filter { it.isDrawn }
                            val receiver = state.currentAssignment?.receiverId?.let { state.profilesById[it] }
                            MatchScreen(
                                strings = strings,
                                drawnGroups = drawnGroups,
                                selectedGroup = state.selectedGroup,
                                assignment = state.currentAssignment,
                                receiverProfile = receiver,
                                onSelectGroup = vm::selectMatchGroup,
                                onUpdateGiftStatus = vm::updateGiftStatus,
                                onOpenAnonChat = { _, receiverName ->
                                    val grp = state.selectedGroup ?: drawnGroups.firstOrNull()
                                    if (grp != null) {
                                        vm.selectChatChannel(
                                            ChatChannel.AnonThread(
                                                group = grp,
                                                toGiftee = true,
                                                label = "🎁 → $receiverName (${grp.name})"
                                            )
                                        )
                                        selectedTab = 1
                                    }
                                }
                            )
                        }

                        3 -> ProfileQuestionnaireScreen(
                            profile = state.currentProfile,
                            language = state.language,
                            strings = strings,
                            isLoading = state.isLoading,
                            isOnboarding = false,
                            errorMessage = state.errorMessage,
                            statusMessage = state.statusMessage,
                            onSelectLanguage = { vm.setLanguage(context, it) },
                            onChangePassword = vm::changePassword,
                            onSaveProfile = vm::saveProfile,
                            onSignOut = vm::signOut
                        )
                    }
                }
            }
        }
    }
}
