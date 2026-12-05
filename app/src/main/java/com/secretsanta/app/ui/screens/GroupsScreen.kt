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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.secretsanta.app.data.model.Exclusion
import com.secretsanta.app.data.model.SantaGroup
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.ui.components.ReadOnlyTagChip
import com.secretsanta.app.ui.components.UserAvatar
import com.secretsanta.app.ui.i18n.AppStrings
import com.secretsanta.app.ui.theme.BackgroundOffWhite
import com.secretsanta.app.ui.theme.BorderLight
import com.secretsanta.app.ui.theme.SantaBlush
import com.secretsanta.app.ui.theme.SantaRed
import com.secretsanta.app.ui.theme.SantaRedDark
import com.secretsanta.app.ui.theme.SuccessGreen
import com.secretsanta.app.ui.theme.SurfaceWhite
import com.secretsanta.app.ui.theme.TextSecondary

@Composable
fun GroupsScreen(
    strings: AppStrings,
    groups: List<SantaGroup>,
    errorMessage: String? = null,
    onCreateGroup: (name: String, budget: String, date: String) -> Unit,
    onJoinGroup: (code: String) -> Unit,
    onSelectGroup: (SantaGroup) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(strings.groupsTitle, style = MaterialTheme.typography.headlineMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { showCreateDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SantaRed),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.createBtn)
            }
            OutlinedButton(
                onClick = { showJoinDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = SantaRed)
                Spacer(Modifier.width(6.dp))
                Text(strings.joinCodeBtn, color = SantaRed)
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = SantaRedDark,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (groups.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(strings.noGroupsTitle, style = MaterialTheme.typography.titleMedium)
                    Text(
                        strings.noGroupsBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(groups, key = { it.id }) { group ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectGroup(group) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(group.name, style = MaterialTheme.typography.titleMedium)
                                val meta = listOfNotNull(
                                    group.budget.takeIf { it.isNotBlank() }?.let { "Budget: $it" },
                                    group.exchangeDate.takeIf { it.isNotBlank() }
                                ).joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = "Code: ${group.inviteCode}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (group.isDrawn) Color(0xFFDCFCE7) else SantaBlush
                            ) {
                                Text(
                                    text = if (group.isDrawn) "Drawn" else "Open",
                                    color = if (group.isDrawn) SuccessGreen else SantaRedDark,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var budget by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(strings.createGroupTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.groupNameHint) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = budget,
                        onValueChange = { budget = it },
                        label = { Text(strings.budgetHint) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text(strings.dateHint) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateGroup(name, budget, date)
                        showCreateDialog = false
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = SantaRed)
                ) {
                    Text(strings.createBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }

    if (showJoinDialog) {
        var code by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            title = { Text(strings.joinGroupTitle) },
            text = {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = { Text(strings.inviteCodeHint) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onJoinGroup(code)
                        showJoinDialog = false
                    },
                    enabled = code.trim().length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = SantaRed)
                ) {
                    Text(strings.joinBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) { Text(strings.cancelBtn) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GroupDetailScreen(
    group: SantaGroup,
    currentUserId: String,
    members: List<UserProfile>,
    exclusions: List<Exclusion>,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBack: () -> Unit,
    onOpenGroupChat: () -> Unit,
    onOpenMatch: () -> Unit,
    onAddExclusion: (userA: String, userB: String) -> Unit,
    onRemoveExclusion: (exclusionId: String) -> Unit,
    onRemoveMember: (userId: String) -> Unit,
    onDeleteGroup: () -> Unit = {},
    onPerformDraw: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val isCreator = group.createdBy == currentUserId
    var showExclusionDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var viewingMember by remember { mutableStateOf<UserProfile?>(null) }

    Scaffold(
        containerColor = BackgroundOffWhite,
        topBar = {
            TopAppBar(
                title = { Text(group.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenGroupChat) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Group Chat")
                    }
                    if (isCreator) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete Group", tint = SantaRed)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Invite Code", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(group.inviteCode, style = MaterialTheme.typography.titleLarge, color = SantaRed)
                        }
                        OutlinedButton(
                            onClick = { clipboard.setText(AnnotatedString(group.inviteCode)) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Copy")
                        }
                    }
                }
            }

            if (group.isDrawn) {
                item {
                    Button(
                        onClick = onOpenMatch,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SantaRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Reveal My Match", fontWeight = FontWeight.SemiBold)
                    }
                }
            } else if (isCreator) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPerformDraw,
                            enabled = !isLoading && members.size >= 2,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SantaRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (members.size >= 2) "Draw Names (${members.size} friends)"
                                else "Need at least 2 members",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = { showExclusionDialog = true },
                            enabled = members.size >= 3,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Manage Exclusions (${exclusions.size})")
                        }
                        if (!errorMessage.isNullOrBlank()) {
                            Text(
                                text = errorMessage,
                                color = SantaRedDark,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item {
                Text("Members (${members.size})", style = MaterialTheme.typography.titleMedium)
            }

            items(members, key = { it.id }) { member ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewingMember = member }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            UserAvatar(name = member.fullName, avatarUrl = member.avatarUrl, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(member.fullName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                if (member.interests.isNotEmpty()) {
                                    Text(
                                        member.interests.take(3).joinToString(" • "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                        if (isCreator && !group.isDrawn && member.id != currentUserId) {
                            IconButton(onClick = { onRemoveMember(member.id) }) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove member",
                                    tint = SantaRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    viewingMember?.let { member ->
        AlertDialog(
            onDismissRequest = { viewingMember = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserAvatar(name = member.fullName, avatarUrl = member.avatarUrl, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(member.fullName)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (member.interests.isNotEmpty()) {
                        Text("Interests", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            member.interests.forEach { ReadOnlyTagChip(label = it) }
                        }
                    } else {
                        Text("No interests selected yet.", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (member.dislikes.isNotEmpty()) {
                        Text("Allergies / Avoid", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            member.dislikes.forEach { ReadOnlyTagChip(label = it, isWarning = true) }
                        }
                    }
                    if (member.shirtSize.isNotBlank()) {
                        Text("Size: ${member.shirtSize}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (member.wishlist.isNotBlank()) {
                        Text("Wishlist: ${member.wishlist}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingMember = null }) { Text("Close") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Group?") },
            text = { Text("This permanently deletes \"${group.name}\" and its chat/matches for everyone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteGroup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SantaRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showExclusionDialog && members.size >= 2) {
        var userA by remember { mutableStateOf(members.first()) }
        var userB by remember { mutableStateOf(members.last()) }
        var expandA by remember { mutableStateOf(false) }
        var expandB by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showExclusionDialog = false },
            title = { Text("Exclusions (Cannot Draw Each Other)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box {
                        OutlinedButton(onClick = { expandA = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Person 1: ${userA.fullName}")
                        }
                        DropdownMenu(expanded = expandA, onDismissRequest = { expandA = false }) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.fullName) },
                                    onClick = { userA = m; expandA = false }
                                )
                            }
                        }
                    }
                    Box {
                        OutlinedButton(onClick = { expandB = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Person 2: ${userB.fullName}")
                        }
                        DropdownMenu(expanded = expandB, onDismissRequest = { expandB = false }) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.fullName) },
                                    onClick = { userB = m; expandB = false }
                                )
                            }
                        }
                    }
                    exclusions.forEach { ex ->
                        val nameA = members.find { it.id == ex.userA }?.fullName ?: "?"
                        val nameB = members.find { it.id == ex.userB }?.fullName ?: "?"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$nameA ↔ $nameB", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { onRemoveExclusion(ex.id) }) {
                                Text("Remove", color = SantaRed)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (userA.id != userB.id) {
                            onAddExclusion(userA.id, userB.id)
                        }
                    },
                    enabled = userA.id != userB.id,
                    colors = ButtonDefaults.buttonColors(containerColor = SantaRed)
                ) {
                    Text("Add Pair")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExclusionDialog = false }) { Text("Done") }
            }
        )
    }
}
