package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.PlaybackState
import com.example.data.CreatorContentEntity
import com.example.data.JobEntity
import com.example.data.NotificationEntity
import com.example.data.TrackEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.AnimatedEqualizerBars
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.ProfileAvatarImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatUsd
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderGlass
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.SurfaceGlassStrong
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    profile: UserProfileEntity?,
    tracks: List<TrackEntity>,
    jobs: List<JobEntity>,
    contents: List<CreatorContentEntity>,
    notifications: List<NotificationEntity>,
    playback: PlaybackState,
    onUpdatePhoto: (String?) -> Unit,
    onNavigateMusic: () -> Unit,
    onNavigateJobs: () -> Unit,
    onNavigateStudio: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateRefer: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onPlayFeaturedTrack: (TrackEntity) -> Unit,
    onTogglePlayPause: () -> Unit
) {
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {}
            onUpdatePhoto(uri.toString())
        }
    }

    val unreadCount = notifications.count { !it.isRead }
    val featuredTrack = playback.currentTrack ?: tracks.firstOrNull()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Brush.linearGradient(listOf(NeonPurple, PlasmaMagenta))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ObsidianBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "YOUR BRAND",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "International AI Super Platform",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricViolet
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onNavigateAdmin,
                            modifier = Modifier.testTag("home_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = stringResource(R.string.cd_admin),
                                tint = AmberGold
                            )
                        }
                        IconButton(
                            onClick = onNavigateProfile,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = PlasmaMagenta, contentColor = ObsidianBlack) {
                                            Text(unreadCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Futuristic Hero Banner with User Photo
            item {
                val shape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(shape)
                        .border(
                            width = 1.25.dp,
                            brush = Brush.linearGradient(listOf(NeonPurple, PlasmaMagenta.copy(alpha = 0.7f), CyberCyan.copy(alpha = 0.5f))),
                            shape = shape
                        )
                        .clickable(onClick = onNavigateProfile)
                        .testTag("home_hero_banner")
                ) {
                    // Background banner artwork or personal photo backdrop
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner_1798047571206),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (!profile?.personalPhotoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.personalPhotoUri,
                            contentDescription = stringResource(R.string.cd_profile_avatar),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            alpha = 0.32f
                        )
                    }
                    // Smooth obsidian vignette for crystal-clear legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianBlack.copy(alpha = 0.90f),
                                        ObsidianBlack.copy(alpha = 0.60f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                label = "50% REV SHARE LIVE",
                                color = PlasmaMagenta
                            )
                            Text(
                                text = "Welcome back,\n${profile?.displayName ?: "Creator"}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${profile?.role ?: "Admin"} • ${profile?.country ?: "Global"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SurfaceGlassStrong,
                                border = BorderStroke(1.dp, BorderGlass),
                                modifier = Modifier
                                    .clickable {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("pick_personal_photo_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = null,
                                        tint = ElectricViolet,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (profile?.personalPhotoUri.isNullOrBlank()) "Add Your Photo" else "Change Photo",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                        ProfileAvatarImage(
                            photoUri = profile?.personalPhotoUri,
                            size = 86.dp,
                            showGlowRing = true
                        )
                    }
                }
            }

            // Wallet Balance Glass Card
            item {
                GlassCard(
                    accentGlow = true,
                    onClick = onNavigateWallet,
                    modifier = Modifier.fillMaxWidth().testTag("home_wallet_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Available Wallet Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = formatUsd(profile?.walletBalance ?: 0.0),
                                style = MaterialTheme.typography.displayMedium,
                                color = TextPrimary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Earned: ${formatUsd(profile?.totalEarned ?: 0.0)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSignal
                                )
                            }
                        }
                        NeonGradientButton(
                            text = "Withdraw",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            onClick = onNavigateWallet,
                            testTag = "home_withdraw_button"
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatChip("Referrals", formatUsd(profile?.referralEarnings ?: 0.0), PlasmaMagenta, Modifier.weight(1f))
                        MiniStatChip("Jobs", formatUsd(profile?.jobEarnings ?: 0.0), CyberCyan, Modifier.weight(1f))
                        MiniStatChip("Studio", formatUsd(profile?.creatorEarnings ?: 0.0), EmeraldSignal, Modifier.weight(1f))
                    }
                }
            }

            // AI Music Player Spotlight
            if (featuredTrack != null) {
                item {
                    SectionHeader(
                        title = "AI Music Player",
                        subtitle = "${tracks.size} licensed & creator tracks",
                        actionLabel = "Open Player",
                        onActionClick = onNavigateMusic
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().testTag("home_music_card"),
                        onClick = onNavigateMusic
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DeepPurple)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_album_cosmic_1798047570677),
                                    contentDescription = stringResource(R.string.cd_album_art),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = featuredTrack.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    AnimatedEqualizerBars(
                                        isPlaying = playback.isPlaying && playback.currentTrack?.id == featuredTrack.id
                                    )
                                }
                                Text(
                                    text = "${featuredTrack.artist} • ${featuredTrack.genre}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusPill(label = featuredTrack.licenseType, color = CyberCyan)
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonPurple, PlasmaMagenta)))
                                    .clickable {
                                        if (playback.currentTrack?.id == featuredTrack.id) {
                                            onTogglePlayPause()
                                        } else {
                                            onPlayFeaturedTrack(featuredTrack)
                                        }
                                    }
                                    .testTag("home_featured_play_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (playback.isPlaying && playback.currentTrack?.id == featuredTrack.id) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = stringResource(R.string.cd_play),
                                    tint = ObsidianBlack
                                )
                            }
                        }
                    }
                }
            }

            // Super App Quick Hub Grid
            item {
                SectionHeader(
                    title = "Super App Hub",
                    subtitle = "Everything to create, work & earn globally"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HubActionCard(
                            title = "Find Jobs",
                            subtitle = "${jobs.count { it.status == "Open" }} open worldwide",
                            icon = Icons.Rounded.WorkOutline,
                            accent = CyberCyan,
                            onClick = onNavigateJobs,
                            modifier = Modifier.weight(1f),
                            testTag = "hub_find_jobs"
                        )
                        HubActionCard(
                            title = "Online Work",
                            subtitle = "Freelance & tasks",
                            icon = Icons.Rounded.TaskAlt,
                            accent = EmeraldSignal,
                            onClick = onNavigateJobs,
                            modifier = Modifier.weight(1f),
                            testTag = "hub_online_work"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HubActionCard(
                            title = "Refer & Earn",
                            subtitle = "50% revenue share",
                            icon = Icons.Rounded.GroupAdd,
                            accent = PlasmaMagenta,
                            onClick = onNavigateRefer,
                            modifier = Modifier.weight(1f),
                            testTag = "hub_refer_earn"
                        )
                        HubActionCard(
                            title = "Creator Studio",
                            subtitle = "${contents.size} media assets",
                            icon = Icons.Rounded.VideoLibrary,
                            accent = ElectricViolet,
                            onClick = onNavigateStudio,
                            modifier = Modifier.weight(1f),
                            testTag = "hub_creator_studio"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HubActionCard(
                            title = "Upload Content",
                            subtitle = "Video, audio, photo",
                            icon = Icons.Rounded.CloudUpload,
                            accent = AmberGold,
                            onClick = onNavigateStudio,
                            modifier = Modifier.weight(1f),
                            testTag = "hub_upload_content"
                        )
                        HubActionCard(
                            title = "Earnings Hub",
                            subtitle = "Track & withdraw",
                            icon = Icons.Rounded.ShowChart,
                            accent = NeonPurple,
                            onClick = onNavigateWallet,
                            modifier = Modifier.weight(1f),
                            testTag = "hub_earnings"
                        )
                    }
                }
            }

            // Latest Activity / Notifications
            item {
                SectionHeader(
                    title = "Live Activity",
                    subtitle = "Recent payouts, uploads & platform alerts",
                    actionLabel = "Profile",
                    onActionClick = onNavigateProfile
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    notifications.take(3).forEach { note ->
                        GlassCard(contentPadding = 14.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NeonPurple.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (note.category) {
                                            "Wallet" -> Icons.Rounded.AccountBalanceWallet
                                            "Jobs" -> Icons.Rounded.WorkOutline
                                            "Music" -> Icons.Rounded.GraphicEq
                                            "Admin" -> Icons.Rounded.AdminPanelSettings
                                            else -> Icons.Rounded.AutoAwesome
                                        },
                                        contentDescription = null,
                                        tint = ElectricViolet,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = note.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (!note.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(PlasmaMagenta)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.04f),
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HubActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    GlassCard(
        modifier = modifier.then(tagMod),
        onClick = onClick,
        contentPadding = 14.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(0.75.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
