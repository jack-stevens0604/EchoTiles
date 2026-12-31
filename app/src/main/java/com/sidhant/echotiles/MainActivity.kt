package com.sidhant.echotiles

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sidhant.echotiles.model.SongItem
import com.sidhant.echotiles.service.AudioService
import com.sidhant.echotiles.service.Haptics
import com.sidhant.echotiles.service.SongCatalog
import com.sidhant.echotiles.service.StorageService
import com.sidhant.echotiles.ui.components.EchoBackgroundLayer
import com.sidhant.echotiles.ui.screens.GameScreen
import com.sidhant.echotiles.ui.screens.HomeScreen
import com.sidhant.echotiles.ui.screens.HowToPlayScreen
import com.sidhant.echotiles.ui.screens.SettingsScreen
import com.sidhant.echotiles.ui.theme.EchoTilesTheme
import com.sidhant.echotiles.ui.theme.EchoThemes
import com.sidhant.echotiles.ui.theme.LocalEchoTheme
import java.util.Locale

private sealed interface AppScreen {
    data object Main : AppScreen
    data object HowToPlay : AppScreen
    data class Playing(val song: SongItem) : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val storage = StorageService(applicationContext)
        val audioService = AudioService(applicationContext, storage)
        val haptics = Haptics(applicationContext, storage)

        setContent {
            val themeIdName by storage.themeIdFlow.collectAsStateWithLifecycle()
            val localeCode by storage.localeCodeFlow.collectAsStateWithLifecycle()
            val theme = remember(themeIdName) { EchoThemes.fromName(themeIdName) }

            LaunchedEffect(theme.isDark) {
                val barStyle = if (theme.isDark) {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                } else {
                    SystemBarStyle.light(
                        Color.Transparent.toArgb(),
                        Color.Transparent.toArgb()
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            LocalizedContextProvider(localeCode = localeCode) {
                EchoTilesTheme(themeData = theme) {
                    EchoTilesRoot(
                        storage = storage,
                        audioService = audioService,
                        haptics = haptics
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalizedContextProvider(
    localeCode: String?,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current

    val localizedContext = remember(baseContext, baseConfig, localeCode) {
        if (localeCode.isNullOrBlank()) {
            baseContext
        } else {
            val locale = Locale.forLanguageTag(localeCode)
            val config = Configuration(baseConfig).apply {
                setLocale(locale)
            }
            baseContext.createConfigurationContext(config)
        }
    }

    val localizedConfig = remember(baseConfig, localeCode) {
        if (localeCode.isNullOrBlank()) {
            baseConfig
        } else {
            Configuration(baseConfig).apply {
                setLocale(Locale.forLanguageTag(localeCode))
            }
        }
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig
    ) {
        content()
    }
}

@Composable
private fun EchoTilesRoot(
    storage: StorageService,
    audioService: AudioService,
    haptics: Haptics
) {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Main) }
    var currentTab by remember { mutableIntStateOf(0) }
    var songs by remember { mutableStateOf(SongCatalog.getSongs(storage)) }
    val backgroundImagePath by storage.backgroundImagePathFlow.collectAsStateWithLifecycle()
    val hasCustomBg = !backgroundImagePath.isNullOrBlank()
    val theme = LocalEchoTheme.current

    fun refreshSongs() {
        songs = SongCatalog.getSongs(storage)
    }

    EchoBackgroundLayer(
        backgroundImagePath = backgroundImagePath,
        scrimAlphaOverride = when (currentScreen) {
            is AppScreen.Playing -> if (theme.isDark) 0.56f else 0.62f
            else -> null
        }
    ) {
        when (val screen = currentScreen) {
            AppScreen.Main -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (currentTab == 0) {
                            HomeScreen(
                                songs = songs,
                                storage = storage,
                                haptics = haptics,
                                onPlaySong = { song ->
                                    if (songs.isNotEmpty() &&
                                        song.audioSource.isNotBlank() &&
                                        songs.any { it.id == song.id }
                                    ) {
                                        currentScreen = AppScreen.Playing(song)
                                    }
                                },
                                onOpenHowToPlay = {
                                    currentScreen = AppScreen.HowToPlay
                                },
                                onSongsChanged = { refreshSongs() }
                            )
                        } else {
                            SettingsScreen(
                                storage = storage,
                                haptics = haptics,
                                onScoresReset = { refreshSongs() }
                            )
                        }
                    }

                    // Minimalist icon-only bottom navigation bar matching original app
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(theme.cardBg.copy(alpha = if (hasCustomBg) 0.92f else 1f))
                            .navigationBarsPadding()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.5.dp)
                                .background(theme.border)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clickable {
                                        haptics.select()
                                        currentTab = 0
                                        refreshSongs()
                                    }
                                    .testTag("nav_home_tab"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = stringResource(R.string.cd_home_tab),
                                    tint = if (currentTab == 0) theme.playBg else theme.textMuted,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clickable {
                                        haptics.select()
                                        currentTab = 1
                                    }
                                    .testTag("nav_settings_tab"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = stringResource(R.string.cd_settings_tab),
                                    tint = if (currentTab == 1) theme.playBg else theme.textMuted,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }

            AppScreen.HowToPlay -> {
                HowToPlayScreen(
                    haptics = haptics,
                    onBack = { currentScreen = AppScreen.Main }
                )
            }

            is AppScreen.Playing -> {
                if (songs.isEmpty() || screen.song.audioSource.isBlank()) {
                    LaunchedEffect(Unit) {
                        currentScreen = AppScreen.Main
                    }
                } else {
                    GameScreen(
                        song = screen.song,
                        storage = storage,
                        audioService = audioService,
                        haptics = haptics,
                        onExit = {
                            refreshSongs()
                            currentScreen = AppScreen.Main
                        }
                    )
                }
            }
        }
    }
}
