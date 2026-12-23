package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AmbientPurpleBackground
import com.example.ui.components.MiniMusicPlayerBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.FullMusicPlayerSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceGlassStrong
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.SuperAppViewModel

enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    MUSIC("Music", Icons.Rounded.MusicNote, Icons.Outlined.MusicNote),
    JOBS("Jobs", Icons.Rounded.Work, Icons.Outlined.WorkOutline),
    STUDIO("Studio", Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary),
    WALLET("Wallet", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
}

enum class SecondaryOverlay {
    NONE, REFER, PROFILE, ADMIN
}

@Composable
fun SuperAppScaffold(viewModel: SuperAppViewModel) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val applications by viewModel.applications.collectAsStateWithLifecycle()
    val contents by viewModel.creatorContent.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val referrals by viewModel.referrals.collectAsStateWithLifecycle()
    val managedUsers by viewModel.managedUsers.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val aiMusicState by viewModel.aiMusicState.collectAsStateWithLifecycle()
    val aiJobState by viewModel.aiJobState.collectAsStateWithLifecycle()
    val aiStudioState by viewModel.aiStudioState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppDestination.HOME) }
    var overlay by remember { mutableStateOf(SecondaryOverlay.NONE) }
    var showFullPlayer by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    AmbientPurpleBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = SurfaceElevated,
                            contentColor = TextPrimary,
                            actionColor = ElectricViolet
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && overlay == SecondaryOverlay.NONE) {
                        Column(
                            modifier = Modifier
                                .background(SurfaceGlassStrong)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            if (playback.currentTrack != null) {
                                MiniMusicPlayerBar(
                                    playback = playback,
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onNext = viewModel::skipNext,
                                    onExpand = { showFullPlayer = true }
                                )
                            }
                            NavigationBar(
                                containerColor = Color.Transparent,
                                contentColor = TextPrimary
                            ) {
                                AppDestination.entries.forEach { dest ->
                                    val selected = currentTab == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = dest },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianBlack,
                                            selectedTextColor = ElectricViolet,
                                            indicatorColor = NeonPurple,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = SurfaceGlassStrong,
                            contentColor = TextPrimary
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = overlay == SecondaryOverlay.NONE && currentTab == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        overlay = SecondaryOverlay.NONE
                                        currentTab = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianBlack,
                                        selectedTextColor = ElectricViolet,
                                        indicatorColor = NeonPurple,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (overlay) {
                            SecondaryOverlay.REFER -> {
                                ReferScreen(
                                    profile = profile,
                                    referrals = referrals,
                                    onSimulatePartner = viewModel::simulateReferralPartner,
                                    onNotify = viewModel::notifyMessage,
                                    onBack = { overlay = SecondaryOverlay.NONE }
                                )
                            }
                            SecondaryOverlay.PROFILE -> {
                                ProfileScreen(
                                    profile = profile,
                                    notifications = notifications,
                                    onUpdatePhoto = viewModel::updatePersonalPhoto,
                                    onSaveProfile = viewModel::updateProfile,
                                    onMarkAllRead = viewModel::markAllNotificationsRead,
                                    onOpenAdmin = { overlay = SecondaryOverlay.ADMIN },
                                    onBack = { overlay = SecondaryOverlay.NONE }
                                )
                            }
                            SecondaryOverlay.ADMIN -> {
                                AdminScreen(
                                    users = managedUsers,
                                    contents = contents,
                                    tracks = tracks,
                                    jobs = jobs,
                                    referrals = referrals,
                                    transactions = transactions,
                                    onToggleUserStatus = viewModel::adminToggleUserStatus,
                                    onCycleUserRole = viewModel::adminCycleUserRole,
                                    onSetContentStatus = viewModel::adminSetContentStatus,
                                    onDeleteContent = viewModel::adminDeleteContent,
                                    onSetTrackStatus = viewModel::adminSetTrackStatus,
                                    onDeleteTrack = viewModel::adminDeleteTrack,
                                    onUpdateJobStatus = viewModel::adminUpdateJobStatus,
                                    onDeleteJob = viewModel::adminDeleteJob,
                                    onResolveWithdrawal = viewModel::adminResolveWithdrawal,
                                    onBack = { overlay = SecondaryOverlay.NONE }
                                )
                            }
                            SecondaryOverlay.NONE -> {
                                when (currentTab) {
                                    AppDestination.HOME -> HomeScreen(
                                        profile = profile,
                                        tracks = tracks,
                                        jobs = jobs,
                                        contents = contents,
                                        notifications = notifications,
                                        playback = playback,
                                        onUpdatePhoto = viewModel::updatePersonalPhoto,
                                        onNavigateMusic = { currentTab = AppDestination.MUSIC },
                                        onNavigateJobs = { currentTab = AppDestination.JOBS },
                                        onNavigateStudio = { currentTab = AppDestination.STUDIO },
                                        onNavigateWallet = { currentTab = AppDestination.WALLET },
                                        onNavigateRefer = { overlay = SecondaryOverlay.REFER },
                                        onNavigateProfile = { overlay = SecondaryOverlay.PROFILE },
                                        onNavigateAdmin = { overlay = SecondaryOverlay.ADMIN },
                                        onPlayFeaturedTrack = viewModel::playTrack,
                                        onTogglePlayPause = viewModel::togglePlayPause
                                    )
                                    AppDestination.MUSIC -> MusicScreen(
                                        tracks = tracks,
                                        playlists = playlists,
                                        playback = playback,
                                        aiState = aiMusicState,
                                        onPlayTrack = viewModel::playTrack,
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onUploadTrack = viewModel::uploadTrack,
                                        onCreatePlaylist = viewModel::createPlaylist,
                                        onDiscoverMusic = viewModel::discoverMusicWithAi,
                                        onExpandPlayer = { showFullPlayer = true }
                                    )
                                    AppDestination.JOBS -> JobsScreen(
                                        jobs = jobs,
                                        applications = applications,
                                        aiState = aiJobState,
                                        onPostJob = viewModel::postJob,
                                        onApplyJob = viewModel::applyForJob,
                                        onSubmitWork = viewModel::submitWork,
                                        onApproveAndPay = viewModel::approveApplication,
                                        onAiMatchJobs = viewModel::matchJobsWithAi
                                    )
                                    AppDestination.STUDIO -> StudioScreen(
                                        contents = contents,
                                        aiState = aiStudioState,
                                        onUploadContent = viewModel::uploadCreatorContent,
                                        onLikeContent = viewModel::likeContent,
                                        onGenerateBrief = viewModel::generateCreatorBrief
                                    )
                                    AppDestination.WALLET -> WalletScreen(
                                        profile = profile,
                                        transactions = transactions,
                                        onRequestWithdrawal = viewModel::requestWithdrawal,
                                        onOpenRefer = { overlay = SecondaryOverlay.REFER }
                                    )
                                }
                            }
                        }

                        // Floating Mini Player on tablet/expanded NavigationRail layout
                        if (useRail && playback.currentTrack != null) {
                            MiniMusicPlayerBar(
                                playback = playback,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::skipNext,
                                onExpand = { showFullPlayer = true },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFullPlayer && playback.currentTrack != null) {
        FullMusicPlayerSheet(
            playback = playback,
            onDismiss = { showFullPlayer = false },
            onTogglePlayPause = viewModel::togglePlayPause,
            onSeek = viewModel::seekTo,
            onNext = viewModel::skipNext,
            onPrevious = viewModel::skipPrevious,
            onToggleShuffle = viewModel::toggleShuffle,
            onToggleRepeat = viewModel::toggleRepeat,
            onToggleFavorite = viewModel::toggleFavorite
        )
    }
}
