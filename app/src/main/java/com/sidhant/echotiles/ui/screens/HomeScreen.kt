package com.sidhant.echotiles.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidhant.echotiles.R
import com.sidhant.echotiles.model.SongItem
import com.sidhant.echotiles.service.AudioService
import com.sidhant.echotiles.service.Haptics
import com.sidhant.echotiles.service.StorageService
import com.sidhant.echotiles.ui.theme.ErrorRed
import com.sidhant.echotiles.ui.theme.FredokaFontFamily
import com.sidhant.echotiles.ui.theme.GitHubStarYellow
import com.sidhant.echotiles.ui.theme.LocalEchoTheme
import com.sidhant.echotiles.ui.theme.StarGold
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    songs: List<SongItem>,
    storage: StorageService,
    haptics: Haptics,
    onPlaySong: (SongItem) -> Unit,
    onOpenHowToPlay: () -> Unit,
    onSongsChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalEchoTheme.current
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
    ) {
        // Top action bar matching Flutter AppBar (GitHub star + Ko-fi heart)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptics.select()
                    openExternalUrl(context, "https://github.com/sidhant947/EchoTiles")
                },
                modifier = Modifier.testTag("github_star_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = stringResource(R.string.cd_github),
                    tint = GitHubStarYellow,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(
                onClick = {
                    haptics.select()
                    openExternalUrl(context, "https://ko-fi.com/sidhant947")
                },
                modifier = Modifier.testTag("kofi_support_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.cd_support),
                    tint = ErrorRed,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .weight(1f)
        ) {
            // Title header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.echo_tiles_title),
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.5.sp,
                        color = theme.textPrimary,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.12f),
                            offset = Offset(0f, 4f),
                            blurRadius = 4f
                        )
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.tagline),
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.0.sp,
                        color = theme.textMuted
                    )
                )
            }

            if (songs.isEmpty()) {
                EmptySongsState(
                    onAddSong = { showAddDialog = true },
                    onHowToPlay = {
                        haptics.select()
                        onOpenHowToPlay()
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(items = songs, key = { it.id }) { song ->
                        SongCard(
                            song = song,
                            onPlay = {
                                haptics.select()
                                onPlaySong(song)
                            },
                            onDelete = {
                                haptics.select()
                                storage.removeCustomSong(song.id)
                                onSongsChanged()
                            }
                        )
                    }
                    item(key = "footer_actions") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AddSongButton(
                                onClick = {
                                    haptics.select()
                                    showAddDialog = true
                                }
                            )
                            HowToPlayButton(
                                onClick = {
                                    haptics.select()
                                    onOpenHowToPlay()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddSongDialog(
            haptics = haptics,
            onDismiss = { showAddDialog = false },
            onAddSong = { title, uri ->
                val customArtist = context.getString(R.string.custom_artist)
                val durationMs = AudioService.getAudioDurationMs(context, uri)
                val notesCount = if (durationMs != null && durationMs > 0L) {
                    ((durationMs / 1000.0) * 2.3).roundToInt().coerceIn(60, 5000)
                } else {
                    160
                }
                val newSong = SongItem(
                    id = "custom_${System.currentTimeMillis()}",
                    title = title,
                    artist = customArtist,
                    audioSource = uri.toString(),
                    bpm = 120.0,
                    notesCount = notesCount
                )
                storage.addCustomSong(newSong)
                showAddDialog = false
                onSongsChanged()
            }
        )
    }
}

@Composable
private fun SongCard(
    song: SongItem,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val theme = LocalEchoTheme.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPlay)
            .testTag("song_card_${song.id}"),
        shape = RoundedCornerShape(20.dp),
        color = theme.cardBg,
        border = BorderStroke(1.5.dp, theme.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = theme.textPrimary
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.artist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.textMuted
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 0 until 3) {
                            val active = i < song.stars
                            Icon(
                                imageVector = if (active) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(
                                    if (active) R.string.cd_star_filled else R.string.cd_star_empty
                                ),
                                tint = if (active) StarGold else theme.border,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (song.highScore > 0) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.best_score_short, song.highScore),
                            style = TextStyle(
                                fontFamily = FredokaFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = theme.playBg,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                }
            }

            if (song.isCustom) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_song_${song.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_song),
                        tint = theme.textMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(theme.playBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_song),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun AddSongButton(onClick: () -> Unit) {
    val theme = LocalEchoTheme.current
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 10.dp)
            .height(54.dp)
            .testTag("add_song_button"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.8.dp, theme.playBg),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.playBg)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = theme.playBg,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.add_your_song),
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                color = theme.playBg
            )
        )
    }
}

@Composable
private fun HowToPlayButton(onClick: () -> Unit) {
    val theme = LocalEchoTheme.current
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .height(50.dp)
            .testTag("how_to_play_button"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, theme.border),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textSecondary)
    ) {
        Icon(
            imageVector = Icons.Outlined.HelpOutline,
            contentDescription = null,
            tint = theme.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.how_to_play),
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                color = theme.textSecondary
            )
        )
    }
}

@Composable
private fun EmptySongsState(
    onAddSong: () -> Unit,
    onHowToPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalEchoTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(theme.playBg.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = null,
                    tint = theme.playBg,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.no_songs_yet),
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    color = theme.textPrimary
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.no_songs_hint),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.textMuted
                )
            )
        }
        AddSongButton(onClick = onAddSong)
        HowToPlayButton(onClick = onHowToPlay)
    }
}

@Composable
private fun AddSongDialog(
    haptics: Haptics,
    onDismiss: () -> Unit,
    onAddSong: (title: String, uri: Uri) -> Unit
) {
    val theme = LocalEchoTheme.current
    val context = LocalContext.current
    var songTitle by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedFileName by remember { mutableStateOf<String?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Provider may not support persistable permissions; still usable for session.
            }
            pickedUri = uri
            val fileName = queryDisplayName(context, uri) ?: uri.lastPathSegment ?: "Audio"
            pickedFileName = fileName
            if (songTitle.isBlank()) {
                val cleanTitle = if (fileName.contains('.')) {
                    fileName.substringBeforeLast('.')
                } else {
                    fileName
                }
                songTitle = cleanTitle
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.dialogBg,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.add_song),
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    letterSpacing = 1.2.sp,
                    color = theme.textPrimary
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = songTitle,
                    onValueChange = { songTitle = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.song_name)) },
                    placeholder = { Text(stringResource(R.string.song_name_hint)) },
                    textStyle = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.playBg,
                        unfocusedBorderColor = theme.border,
                        focusedLabelColor = theme.playBg,
                        unfocusedLabelColor = theme.textMuted,
                        focusedPlaceholderColor = theme.textMuted.copy(alpha = 0.6f),
                        unfocusedPlaceholderColor = theme.textMuted.copy(alpha = 0.6f),
                        cursorColor = theme.playBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("song_name_input")
                )

                val hasFile = pickedUri != null
                val accent = if (hasFile) theme.playBg else theme.textPrimary
                OutlinedButton(
                    onClick = {
                        haptics.select()
                        audioPicker.launch(arrayOf("audio/*"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("choose_audio_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, if (hasFile) theme.playBg else theme.border)
                ) {
                    Icon(
                        imageVector = if (hasFile) Icons.Rounded.CheckCircle else Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pickedFileName ?: stringResource(R.string.choose_audio),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = accent
                        )
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("add_song_cancel_button")
            ) {
                Text(
                    text = stringResource(R.string.cancel),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = theme.textMuted
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = songTitle.trim()
                    val uri = pickedUri
                    if (trimmed.isNotEmpty() && uri != null) {
                        onAddSong(trimmed, uri)
                    }
                },
                enabled = songTitle.isNotBlank() && pickedUri != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.playBg,
                    contentColor = Color.White,
                    disabledContainerColor = theme.playBg.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_song_confirm_button")
            ) {
                Text(
                    text = stringResource(R.string.add),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Black
                    )
                )
            }
        }
    )
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }
    } catch (_: Exception) {
        null
    }
}

private fun openExternalUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // No browser installed.
    }
}
