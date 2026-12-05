package com.secretsanta.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.secretsanta.app.data.model.QuestionnaireCatalog
import com.secretsanta.app.data.model.UserProfile
import com.secretsanta.app.ui.components.SelectablePillChip
import com.secretsanta.app.ui.components.UserAvatar
import com.secretsanta.app.ui.i18n.AppLanguage
import com.secretsanta.app.ui.i18n.AppStrings
import com.secretsanta.app.ui.theme.BackgroundOffWhite
import com.secretsanta.app.ui.theme.SantaRed
import com.secretsanta.app.ui.theme.SurfaceWhite
import com.secretsanta.app.ui.theme.TextSecondary
import com.secretsanta.app.util.ImageUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileQuestionnaireScreen(
    profile: UserProfile,
    language: AppLanguage,
    strings: AppStrings,
    isLoading: Boolean,
    isOnboarding: Boolean,
    errorMessage: String? = null,
    statusMessage: String? = null,
    onSelectLanguage: (AppLanguage) -> Unit,
    onChangePassword: (String) -> Unit = {},
    onSaveProfile: (
        firstName: String,
        lastName: String,
        interests: List<String>,
        dislikes: List<String>,
        shirtSize: String,
        wishlist: String,
        newAvatarBytes: ByteArray?
    ) -> Unit,
    onSignOut: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var firstName by remember(profile.id) { mutableStateOf(profile.firstName) }
    var lastName by remember(profile.id) { mutableStateOf(profile.lastName) }
    var selectedInterests by remember(profile.id) { mutableStateOf(profile.interests.toSet()) }
    var selectedDislikes by remember(profile.id) { mutableStateOf(profile.dislikes.toSet()) }
    var shirtSize by remember(profile.id) { mutableStateOf(profile.shirtSize.ifBlank { "Skip" }) }
    var wishlist by remember(profile.id) { mutableStateOf(profile.wishlist) }
    var pickedAvatarUri by remember { mutableStateOf<Uri?>(null) }
    var compressedAvatarBytes by remember { mutableStateOf<ByteArray?>(null) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedAvatarUri = uri
            compressedAvatarBytes = ImageUtils.compressImageUri(context, uri)
        }
    }

    Scaffold(containerColor = BackgroundOffWhite) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isOnboarding) strings.questionnaireTitle else strings.profileTitle,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = strings.questionnaireSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            if (!isOnboarding) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(strings.settingsTitle, style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                SelectablePillChip(
                                    label = lang.nativeLabel,
                                    selected = language == lang,
                                    onClick = { onSelectLanguage(lang) }
                                )
                            }
                        }
                        if (onSignOut != null) {
                            OutlinedButton(
                                onClick = { showPasswordDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Change Password", color = SantaRed)
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.signOutBtn, color = SantaRed)
                            }
                        }
                        if (!statusMessage.isNullOrBlank()) {
                            Text(statusMessage, color = Color(0xFF15803D), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (!errorMessage.isNullOrBlank()) {
                            Text(errorMessage, color = SantaRed, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // PFP + Name card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatar(
                            name = "$firstName $lastName",
                            avatarUrl = pickedAvatarUri?.toString() ?: profile.avatarUrl,
                            size = 64.dp
                        )
                        Spacer(Modifier.width(16.dp))
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(strings.choosePhoto)
                        }
                    }

                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text(strings.firstNameLabel) },
                        placeholder = { Text(strings.firstNameHint) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text(strings.lastNameLabel) },
                        placeholder = { Text(strings.lastNameHint) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Proposition categories
            QuestionnaireCatalog.interestCategories.forEach { category ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            category.options.forEach { option ->
                                val isSelected = option in selectedInterests
                                SelectablePillChip(
                                    label = option,
                                    selected = isSelected,
                                    onClick = {
                                        selectedInterests = if (isSelected) {
                                            selectedInterests - option
                                        } else {
                                            selectedInterests + option
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Dislikes / Allergies
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.dislikesTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuestionnaireCatalog.dislikeOptions.forEach { option ->
                            val isSelected = option in selectedDislikes
                            SelectablePillChip(
                                label = option,
                                selected = isSelected,
                                onClick = {
                                    selectedDislikes = if (isSelected) {
                                        selectedDislikes - option
                                    } else {
                                        selectedDislikes + option
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Size & Wishlist
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.shirtSizeTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuestionnaireCatalog.shirtSizes.forEach { size ->
                            SelectablePillChip(
                                label = size,
                                selected = shirtSize == size,
                                onClick = { shirtSize = size }
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = wishlist,
                        onValueChange = { wishlist = it },
                        label = { Text(strings.wishlistLabel) },
                        placeholder = { Text(strings.wishlistHint) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    onSaveProfile(
                        firstName,
                        lastName,
                        selectedInterests.toList(),
                        selectedDislikes.toList(),
                        if (shirtSize == "Skip") "" else shirtSize,
                        wishlist,
                        compressedAvatarBytes
                    )
                },
                enabled = !isLoading && firstName.isNotBlank() && lastName.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SantaRed,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = if (isOnboarding) strings.saveEnterBtn else strings.saveChangesBtn,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (onSignOut != null) {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.signOutBtn, color = SantaRed)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showPasswordDialog) {
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Change Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password (min 6 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = { Text("Confirm Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onChangePassword(newPass)
                        showPasswordDialog = false
                    },
                    enabled = newPass.length >= 6 && newPass == confirmPass,
                    colors = ButtonDefaults.buttonColors(containerColor = SantaRed)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) { Text("Cancel") }
            }
        )
    }
}
