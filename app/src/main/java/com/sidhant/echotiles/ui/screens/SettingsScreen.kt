package com.sidhant.echotiles.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sidhant.echotiles.R
import com.sidhant.echotiles.service.Haptics
import com.sidhant.echotiles.service.StorageService
import com.sidhant.echotiles.ui.components.rememberBackgroundImageBitmap
import com.sidhant.echotiles.ui.theme.AppThemeId
import com.sidhant.echotiles.ui.theme.EchoThemes
import com.sidhant.echotiles.ui.theme.ErrorRed
import com.sidhant.echotiles.ui.theme.FredokaFontFamily
import com.sidhant.echotiles.ui.theme.LocalEchoTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    storage: StorageService,
    haptics: Haptics,
    onScoresReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalEchoTheme.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hapticEnabled by storage.hapticEnabledFlow.collectAsStateWithLifecycle()
    val allowMistakes by storage.allowMistakesFlow.collectAsStateWithLifecycle()
    val fastSpeed by storage.fastSpeedFlow.collectAsStateWithLifecycle()
    val currentLocale by storage.localeCodeFlow.collectAsStateWithLifecycle()
    val backgroundImagePath by storage.backgroundImagePathFlow.collectAsStateWithLifecycle()
    val backgroundBitmap = rememberBackgroundImageBitmap(backgroundImagePath)
    val bgErrorText = stringResource(R.string.background_error)
    var showResetDialog by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    storage.saveBackgroundImageFromUri(context, uri)
                }
                if (!saved) {
                    Toast.makeText(context, bgErrorText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp,
                color = theme.appBarFg
            )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        ) {
            item {
                SectionLabel(stringResource(R.string.haptics_section))
                SettingsCard {
                    SwitchRow(
                        title = stringResource(R.string.haptic_feedback),
                        checked = hapticEnabled,
                        onCheckedChange = { storage.setHapticEnabled(it) },
                        testTag = "haptics_switch"
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))
            }

            item {
                SectionLabel(stringResource(R.string.gameplay_section))
                SettingsCard {
                    SwitchRow(
                        title = stringResource(R.string.allow_mistakes),
                        checked = allowMistakes,
                        onCheckedChange = { storage.setAllowMistakes(it) },
                        testTag = "allow_mistakes_switch"
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))
            }

            item {
                SectionLabel(stringResource(R.string.speed_section))
                SettingsCard {
                    SelectableRow(
                        title = stringResource(R.string.speed_normal),
                        selected = !fastSpeed,
                        onClick = {
                            haptics.select()
                            storage.setFastSpeed(false)
                        },
                        testTag = "speed_normal_option"
                    )
                    SettingsDivider()
                    SelectableRow(
                        title = stringResource(R.string.speed_fast),
                        selected = fastSpeed,
                        onClick = {
                            haptics.select()
                            storage.setFastSpeed(true)
                        },
                        testTag = "speed_fast_option"
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))
            }

            item {
                SectionLabel(stringResource(R.string.theme_section))
                SettingsCard {
                    EchoThemes.All.forEachIndexed { index, option ->
                        SelectableRow(
                            title = stringResource(themeNameRes(option.id)),
                            selected = option.id == theme.id,
                            onClick = {
                                haptics.select()
                                storage.setThemeId(option.id.storageName)
                            },
                            testTag = "theme_${option.id.storageName}"
                        )
                        if (index < EchoThemes.All.lastIndex) {
                            SettingsDivider()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }

            item {
                SectionLabel(stringResource(R.string.background_section))
                SettingsCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(theme.surfaceVariant)
                                    .border(1.dp, theme.border, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (backgroundBitmap != null) {
                                    Image(
                                        bitmap = backgroundBitmap,
                                        contentDescription = stringResource(R.string.cd_background_preview),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = null,
                                        tint = theme.textMuted,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.background_image),
                                    style = TextStyle(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = theme.textPrimary
                                    )
                                )
                                Text(
                                    text = stringResource(
                                        if (backgroundBitmap != null) R.string.background_custom
                                        else R.string.background_default
                                    ),
                                    style = TextStyle(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = theme.textMuted
                                    )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptics.select()
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("choose_background_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = theme.playBg,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.choose_image),
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp
                                    )
                                )
                            }

                            if (backgroundBitmap != null) {
                                OutlinedButton(
                                    onClick = {
                                        haptics.select()
                                        storage.clearBackgroundImage()
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("clear_background_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, theme.border),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = theme.textPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.clear_background),
                                        maxLines = 1,
                                        style = TextStyle(
                                            fontFamily = FredokaFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }

            item {
                SectionLabel(stringResource(R.string.language_section))
                SettingsCard {
                    SelectableRow(
                        title = stringResource(R.string.system_default),
                        selected = currentLocale == null,
                        onClick = {
                            haptics.select()
                            storage.setLocaleCode(null)
                        },
                        testTag = "lang_system"
                    )
                    SettingsDivider()
                    SelectableRow(
                        title = stringResource(R.string.lang_english),
                        selected = currentLocale == "en",
                        onClick = {
                            haptics.select()
                            storage.setLocaleCode("en")
                        },
                        testTag = "lang_en"
                    )
                    SettingsDivider()
                    SelectableRow(
                        title = stringResource(R.string.lang_italian),
                        selected = currentLocale == "it",
                        onClick = {
                            haptics.select()
                            storage.setLocaleCode("it")
                        },
                        testTag = "lang_it"
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                OutlinedButton(
                    onClick = {
                        haptics.select()
                        showResetDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reset_scores_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.8.dp, ErrorRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                ) {
                    Text(
                        text = stringResource(R.string.reset_high_scores),
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            color = ErrorRed
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = theme.dialogBg,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = stringResource(R.string.reset_scores_title),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = theme.textPrimary
                    )
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_scores_message),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = theme.textSecondary
                    )
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("reset_cancel_button")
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
                        storage.resetHighScores()
                        onScoresReset()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("reset_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.reset),
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Black
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    val theme = LocalEchoTheme.current
    Text(
        text = text,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        style = TextStyle(
            fontFamily = FredokaFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp,
            color = theme.textMuted
        )
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val theme = LocalEchoTheme.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = theme.cardBg,
        border = BorderStroke(1.8.dp, theme.border)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val theme = LocalEchoTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = theme.textPrimary
            )
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.switchActiveColor,
                checkedTrackColor = theme.switchActiveColor.copy(alpha = 0.42f),
                checkedBorderColor = theme.switchActiveColor.copy(alpha = 0.42f),
                uncheckedThumbColor = theme.textMuted,
                uncheckedTrackColor = theme.surfaceVariant,
                uncheckedBorderColor = theme.border
            )
        )
    }
}

@Composable
private fun SelectableRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val theme = LocalEchoTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = theme.textPrimary
            )
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = theme.switchActiveColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    val theme = LocalEchoTheme.current
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        thickness = 1.dp,
        color = theme.border.copy(alpha = 0.3f)
    )
}

private fun themeNameRes(id: AppThemeId): Int = when (id) {
    AppThemeId.CLEAN -> R.string.theme_name_clean
    AppThemeId.DARK -> R.string.theme_name_dark
    AppThemeId.AMOLED -> R.string.theme_name_amoled
    AppThemeId.FOREST -> R.string.theme_name_forest
    AppThemeId.OCEAN -> R.string.theme_name_ocean
    AppThemeId.SUNSET -> R.string.theme_name_sunset
}
