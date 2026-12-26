package com.siddhu.music.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.siddhu.music.theme.MusicColors
import com.siddhu.music.ui.components.FloatingDock
import com.siddhu.music.ui.components.MiniPlayer
import com.siddhu.music.ui.components.MusicTab
import com.siddhu.music.ui.screens.HomeScreen
import com.siddhu.music.ui.screens.LibraryScreen
import com.siddhu.music.ui.screens.SearchScreen

@Composable
fun MusicRoot(
    viewModel: MainViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    val audioPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    var selectedTab by remember { mutableStateOf(MusicTab.HOME) }
    var askedOnce by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }

    val hasAudioPermission by viewModel.hasAudioPermission.collectAsStateWithLifecycle()
    val library by viewModel.library.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingLibrary.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { /* Soft optional permission for lockscreen media controls */ }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        askedOnce = true
        viewModel.onPermissionUpdated(granted)
        if (granted) {
            permanentlyDenied = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else if (activity != null) {
            permanentlyDenied = !ActivityCompat.shouldShowRequestPermissionRationale(activity, audioPermission)
        }
    }

    fun checkPermissionState() {
        val granted = ContextCompat.checkSelfPermission(context, audioPermission) ==
            PackageManager.PERMISSION_GRANTED
        viewModel.onPermissionUpdated(granted)
        if (granted) {
            permanentlyDenied = false
        } else if (askedOnce && activity != null) {
            permanentlyDenied = !ActivityCompat.shouldShowRequestPermissionRationale(activity, audioPermission)
        }
    }

    // Immediate non-blocking first-frame setup: bind MediaController lazily & check permissions
    LaunchedEffect(Unit) {
        checkPermissionState()
        viewModel.onFirstFrameRendered()
    }

    // Re-check when returning from Android Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                checkPermissionState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openAppSettings = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        )
        context.startActivity(intent)
    }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val showMiniPlayer = playbackState.currentTrack != null
    val listBottomPadding = navBarBottom + if (showMiniPlayer) 166.dp else 96.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MusicColors.Black),
    ) {
        Crossfade(
            targetState = selectedTab,
            animationSpec = tween(durationMillis = 160),
            label = "tabCrossfade",
        ) { tab ->
            when (tab) {
                MusicTab.HOME -> HomeScreen(
                    hasAudioPermission = hasAudioPermission,
                    permanentlyDenied = permanentlyDenied,
                    library = library,
                    isLoading = isLoading,
                    playbackState = playbackState,
                    topPadding = topPadding,
                    bottomPadding = listBottomPadding,
                    onRequestPermission = { audioPermissionLauncher.launch(audioPermission) },
                    onOpenSettings = openAppSettings,
                    onPlayQueue = viewModel::playQueue,
                    onShuffleAll = viewModel::shuffleAll,
                )

                MusicTab.LIBRARY -> LibraryScreen(
                    hasAudioPermission = hasAudioPermission,
                    permanentlyDenied = permanentlyDenied,
                    library = library,
                    playbackState = playbackState,
                    topPadding = topPadding,
                    bottomPadding = listBottomPadding,
                    onRequestPermission = { audioPermissionLauncher.launch(audioPermission) },
                    onOpenSettings = openAppSettings,
                    onPlayQueue = viewModel::playQueue,
                )

                MusicTab.SEARCH -> SearchScreen(
                    hasAudioPermission = hasAudioPermission,
                    permanentlyDenied = permanentlyDenied,
                    query = searchQuery,
                    results = searchResults,
                    playbackState = playbackState,
                    topPadding = topPadding,
                    bottomPadding = listBottomPadding,
                    onQueryChange = viewModel::onSearchQueryChange,
                    onRequestPermission = { audioPermissionLauncher.launch(audioPermission) },
                    onOpenSettings = openAppSettings,
                    onPlayQueue = viewModel::playQueue,
                )
            }
        }

        // Bottom floating overlay: squircle pill MiniPlayer above translucent floating dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = navBarBottom + 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedVisibility(
                visible = showMiniPlayer,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it / 2 },
                ) + fadeIn(tween(180)),
                exit = slideOutVertically(
                    animationSpec = tween(160),
                    targetOffsetY = { it / 2 },
                ) + fadeOut(tween(140)),
            ) {
                MiniPlayer(
                    state = playbackState,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::skipNext,
                    onPrevious = viewModel::skipPrevious,
                )
            }

            FloatingDock(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
            )
        }
    }
}
