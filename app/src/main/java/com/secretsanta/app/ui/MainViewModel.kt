package com.secretsanta.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.secretsanta.app.data.model.Assignment
import com.secretsanta.app.data.model.ChatMessage
import com.secretsanta.app.data.model.Exclusion
import com.secretsanta.app.data.model.SantaGroup
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.data.repository.SecretSantaRepository
import com.secretsanta.app.ui.screens.ChatChannel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val isSignedIn: Boolean = false,
    val isOnboarding: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUserId: String = "",
    val currentProfile: UserProfile = UserProfile(),
    val profilesById: Map<String, UserProfile> = emptyMap(),
    val groups: List<SantaGroup> = emptyList(),
    val selectedGroup: SantaGroup? = null,
    val groupMembers: List<UserProfile> = emptyList(),
    val groupExclusions: List<Exclusion> = emptyList(),
    val currentAssignment: Assignment? = null,
    val activeChatChannel: ChatChannel = ChatChannel.General,
    val messages: List<ChatMessage> = emptyList()
)

class MainViewModel(
    private val repo: SecretSantaRepository = SecretSantaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var chatJob: Job? = null

    init {
        runCatching {
            repo.currentUserId()
        }.onSuccess { uid ->
            if (uid != null) {
                loadInitialData(uid)
            }
        }.onFailure { e ->
            _uiState.update { it.copy(errorMessage = e.localizedMessage) }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                repo.signIn(email, password)
                val uid = repo.currentUserId() ?: error("Unable to sign in")
                loadInitialData(uid)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    fun signUp(email: String, password: String, firstName: String, lastName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val uid = repo.signUp(email, password)
                val newProfile = UserProfile(
                    id = uid,
                    firstName = firstName.trim(),
                    lastName = lastName.trim()
                )
                repo.upsertProfile(newProfile)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSignedIn = true,
                        isOnboarding = true,
                        currentUserId = uid,
                        currentProfile = newProfile
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            chatJob?.cancel()
            repo.signOut()
            _uiState.value = AppUiState()
        }
    }

    private fun loadInitialData(uid: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val profile = repo.getProfile(uid) ?: UserProfile(id = uid)
                val allProfiles = repo.getAllProfiles().associateBy { it.id }
                val groups = repo.getMyGroups()
                val firstDrawn = groups.firstOrNull { it.isDrawn }
                val assignment = firstDrawn?.let { repo.getMyAssignment(it.id) }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSignedIn = true,
                        isOnboarding = profile.firstName.isBlank(),
                        currentUserId = uid,
                        currentProfile = profile,
                        profilesById = allProfiles,
                        groups = groups,
                        selectedGroup = firstDrawn,
                        currentAssignment = assignment
                    )
                }
                loadMessages(ChatChannel.General)
                observeRealtimeMessages()
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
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
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    fun createGroup(name: String, budget: String, date: String) {
        viewModelScope.launch {
            runCatching {
                repo.createGroup(name, budget, date)
                val groups = repo.getMyGroups()
                _uiState.update { it.copy(groups = groups) }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun joinGroup(code: String) {
        viewModelScope.launch {
            runCatching {
                repo.joinGroupByCode(code)
                val groups = repo.getMyGroups()
                val allProfiles = repo.getAllProfiles().associateBy { it.id }
                _uiState.update { it.copy(groups = groups, profilesById = allProfiles) }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun openGroupDetail(group: SantaGroup) {
        viewModelScope.launch {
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
            }
        }
    }

    fun closeGroupDetail() {
        _uiState.update { it.copy(selectedGroup = null) }
    }

    fun addExclusion(userA: String, userB: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        viewModelScope.launch {
            runCatching {
                repo.addExclusion(groupId, userA, userB)
                val exclusions = repo.getExclusions(groupId)
                _uiState.update { it.copy(groupExclusions = exclusions) }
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

    fun performDraw(groupId: String) {
        viewModelScope.launch {
            runCatching {
                repo.performDraw(groupId)
                val groups = repo.getMyGroups()
                val updatedGroup = groups.find { it.id == groupId }
                val assignment = repo.getMyAssignment(groupId)
                _uiState.update {
                    it.copy(
                        groups = groups,
                        selectedGroup = updatedGroup,
                        currentAssignment = assignment
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    fun selectMatchGroup(group: SantaGroup) {
        viewModelScope.launch {
            val assignment = repo.getMyAssignment(group.id)
            _uiState.update { it.copy(selectedGroup = group, currentAssignment = assignment) }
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
            _uiState.update { it.copy(activeChatChannel = channel) }
            runCatching {
                val list = when (channel) {
                    is ChatChannel.General -> repo.getMessages("general")
                    is ChatChannel.Group -> repo.getMessages("group", channel.group.id)
                    is ChatChannel.AnonSanta -> repo.getMessages("anon").filter {
                        (it.senderId == _uiState.value.currentUserId && it.recipientId == channel.recipientId) ||
                            (it.senderId == channel.recipientId && it.recipientId == _uiState.value.currentUserId)
                    }
                }
                _uiState.update { it.copy(messages = list) }
            }
        }
    }

    fun sendMessage(body: String) {
        val channel = _uiState.value.activeChatChannel
        viewModelScope.launch {
            runCatching {
                when (channel) {
                    is ChatChannel.General -> repo.sendMessage("general", body)
                    is ChatChannel.Group -> repo.sendMessage("group", body, groupId = channel.group.id)
                    is ChatChannel.AnonSanta -> repo.sendMessage(
                        channelType = "anon",
                        body = body,
                        recipientId = channel.recipientId,
                        isFromSanta = channel.isFromSanta
                    )
                }
            }
        }
    }

    private fun observeRealtimeMessages() {
        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            runCatching {
                repo.observeNewMessages("public-messages").collect { msg ->
                    val current = _uiState.value
                    val matchesActive = when (val ch = current.activeChatChannel) {
                        is ChatChannel.General -> msg.channelType == "general"
                        is ChatChannel.Group -> msg.channelType == "group" && msg.groupId == ch.group.id
                        is ChatChannel.AnonSanta -> msg.channelType == "anon" &&
                            ((msg.senderId == current.currentUserId && msg.recipientId == ch.recipientId) ||
                                (msg.senderId == ch.recipientId && msg.recipientId == current.currentUserId))
                    }
                    if (matchesActive) {
                        _uiState.update { it.copy(messages = it.messages + msg) }
                    }
                }
            }
        }
    }
}
