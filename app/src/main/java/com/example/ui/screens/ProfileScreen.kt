package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.NotificationEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.ProfileAvatarImage
import com.example.ui.components.SecondaryTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    profile: UserProfileEntity?,
    notifications: List<NotificationEntity>,
    onUpdatePhoto: (String?) -> Unit,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenAdmin: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val current = profile ?: return

    var name by remember(current.displayName) { mutableStateOf(current.displayName) }
    var handle by remember(current.handle) { mutableStateOf(current.handle) }
    var email by remember(current.email) { mutableStateOf(current.email) }
    var bio by remember(current.bio) { mutableStateOf(current.bio) }
    var country by remember(current.country) { mutableStateOf(current.country) }
    var role by remember(current.role) { mutableStateOf(current.role) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {}
            onUpdatePhoto(uri.toString())
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = "Profile & Settings",
            subtitle = "Account, security, personal photo & alerts",
            onBack = onBack
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    AiNoticeBanner(
                        text = "Local Workspace Mode — Firebase Auth & Cloud Sync were declined during setup. All profile changes persist locally on device."
                    )
                }

                // Personal Photo & Identity Card
                item {
                    GlassCard(accentGlow = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileAvatarImage(photoUri = current.personalPhotoUri, size = 104.dp)
                            Text(current.displayName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text("${current.handle} • ${current.email}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NeonGradientButton(
                                    text = "Upload Personal Photo",
                                    icon = Icons.Rounded.PhotoCamera,
                                    onClick = {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    testTag = "profile_pick_photo"
                                )
                            }
                        }
                    }
                }

                // Edit Details
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(title = "Account Details")
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("Handle") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country / Region") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                            Text("Active Account Role:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Creator", "Worker", "Employer", "Admin").forEach { r ->
                                    FilterChip(
                                        selected = role == r,
                                        onClick = { role = r },
                                        label = { Text(r) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonPurple.copy(alpha = 0.28f),
                                            selectedLabelColor = TextPrimary,
                                            containerColor = SurfaceDark,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }
                            NeonGradientButton(
                                text = "Save Profile Changes",
                                icon = Icons.Rounded.Save,
                                onClick = {
                                    onSaveProfile(
                                        current.copy(
                                            displayName = name.trim().ifEmpty { current.displayName },
                                            handle = handle.trim().ifEmpty { current.handle },
                                            email = email.trim().ifEmpty { current.email },
                                            country = country.trim().ifEmpty { current.country },
                                            bio = bio.trim(),
                                            role = role
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "profile_save_button"
                            )
                        }
                    }
                }

                // Privacy & Security
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        SectionHeader(title = "Privacy & Security")
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingSwitchRow(
                            title = "Push & Platform Notifications",
                            subtitle = "Payouts, uploads & job alerts",
                            checked = current.notificationsEnabled,
                            onCheckedChange = { onSaveProfile(current.copy(notificationsEnabled = it)) }
                        )
                        SettingSwitchRow(
                            title = "Two-Factor Security Lock",
                            subtitle = "Protect withdrawals & settings",
                            checked = current.twoFactorEnabled,
                            onCheckedChange = { onSaveProfile(current.copy(twoFactorEnabled = it)) }
                        )
                        SettingSwitchRow(
                            title = "Private Creator Profile",
                            subtitle = "Hide activity from public discovery",
                            checked = current.privateProfile,
                            onCheckedChange = { onSaveProfile(current.copy(privateProfile = it)) }
                        )
                        SettingSwitchRow(
                            title = "AI Personalization",
                            subtitle = "Applies when Firebase AI Logic is connected",
                            checked = current.aiPersonalization,
                            onCheckedChange = { onSaveProfile(current.copy(aiPersonalization = it)) }
                        )
                    }
                }

                // Admin Shortcut
                item {
                    GlassCard(accentGlow = true, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(label = "ADMIN CONTROLS", color = AmberGold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Admin Command Center", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text("Manage users, content, licensing, jobs, referrals & payouts.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            NeonGradientButton(
                                text = "Open",
                                icon = Icons.Rounded.AdminPanelSettings,
                                onClick = onOpenAdmin,
                                testTag = "profile_open_admin"
                            )
                        }
                    }
                }

                // Notifications List
                item {
                    SectionHeader(
                        title = "Notifications (${notifications.count { !it.isRead }} unread)",
                        actionLabel = "Mark all read",
                        onActionClick = onMarkAllRead
                    )
                }

                items(notifications, key = { it.id }) { note ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, style = MaterialTheme.typography.titleSmall, color = if (note.isRead) TextSecondary else TextPrimary)
                                Text(note.body, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            StatusPill(
                                label = if (note.isRead) "Read" else note.category,
                                color = if (note.isRead) TextMuted else PlasmaMagenta
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = NeonPurple,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceDark
            )
        )
    }
}
