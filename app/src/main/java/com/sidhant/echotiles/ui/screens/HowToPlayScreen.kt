package com.sidhant.echotiles.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidhant.echotiles.R
import com.sidhant.echotiles.service.Haptics
import com.sidhant.echotiles.ui.theme.ErrorRed
import com.sidhant.echotiles.ui.theme.FredokaFontFamily
import com.sidhant.echotiles.ui.theme.LocalEchoTheme
import kotlin.math.min

@Composable
fun HowToPlayScreen(
    haptics: Haptics,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalEchoTheme.current

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = {
                    haptics.select()
                    onBack()
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .testTag("how_to_play_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = theme.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = stringResource(R.string.how_to_play_title),
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center),
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    color = theme.textPrimary
                )
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                GuideCard(
                    title = stringResource(R.string.single_tap_title),
                    subtitle = stringResource(R.string.single_tap_subtitle),
                    visual = { SingleTileVisual() },
                    points = listOf(
                        stringResource(R.string.single_tap_point_1),
                        stringResource(R.string.single_tap_point_2),
                        stringResource(R.string.single_tap_point_3)
                    )
                )
            }

            item {
                GuideCard(
                    title = stringResource(R.string.hold_tiles_title),
                    subtitle = stringResource(R.string.hold_tiles_subtitle),
                    visual = { HoldTileVisual() },
                    points = listOf(
                        stringResource(R.string.hold_tiles_point_1),
                        stringResource(R.string.hold_tiles_point_2),
                        stringResource(R.string.hold_tiles_point_3)
                    )
                )
            }

            item {
                GuideCard(
                    title = stringResource(R.string.avoid_mistakes_title),
                    subtitle = stringResource(R.string.avoid_mistakes_subtitle),
                    visual = { MistakeVisual() },
                    points = listOf(
                        stringResource(R.string.avoid_mistakes_point_1),
                        stringResource(R.string.avoid_mistakes_point_2),
                        stringResource(R.string.avoid_mistakes_point_3)
                    )
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        haptics.select()
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("got_it_lets_play_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.playBg,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = stringResource(R.string.got_it_lets_play),
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GuideCard(
    title: String,
    subtitle: String,
    visual: @Composable () -> Unit,
    points: List<String>
) {
    val theme = LocalEchoTheme.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = theme.cardBg,
        border = BorderStroke(1.5.dp, theme.border)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            visual()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.0.sp,
                    color = theme.textPrimary
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = FredokaFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.textMuted
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            points.forEach { point ->
                Row(
                    modifier = Modifier.padding(bottom = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp, end = 10.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(theme.playBg)
                    )
                    Text(
                        text = point,
                        style = TextStyle(
                            fontFamily = FredokaFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textSecondary,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleTileVisual() {
    val theme = LocalEchoTheme.current
    val guideLineColor = if (theme.isDark) Color.White.copy(alpha = 0.4f) else theme.borderStrong
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(theme.background)
            .border(1.5.dp, theme.border.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        // 4 lanes
        Row(modifier = Modifier.fillMaxSize()) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (i < 3) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(theme.border.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        }

        // Judgment line
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(guideLineColor)
        )

        Text(
            text = stringResource(R.string.judgment_line),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
                color = guideLineColor
            )
        )

        // Single tile with TAP badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 2.dp, bottom = 24.dp)
                .size(width = 76.dp, height = 52.dp)
                .background(theme.tileColor)
                .border(2.dp, theme.tileBorder),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(theme.playBg)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(R.string.tap),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 0.8.sp
                    )
                )
            }
        }

        Icon(
            imageVector = Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = theme.playBg,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 24.dp, y = (-4).dp)
                .size(26.dp)
        )
    }
}

@Composable
private fun HoldTileVisual() {
    val theme = LocalEchoTheme.current
    val guideLineColor = if (theme.isDark) Color.White.copy(alpha = 0.4f) else theme.borderStrong
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(theme.background)
            .border(1.5.dp, theme.border.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        // 4 lanes
        Row(modifier = Modifier.fillMaxSize()) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (i < 3) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(theme.border.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        }

        // Judgment line
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(guideLineColor)
        )

        // Hold tile canvas preview
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 80.dp, bottom = 20.dp)
                .size(width = 76.dp, height = 120.dp)
        ) {
            drawRect(color = theme.tileTailColor.copy(alpha = 0.70f))

            val progressHeight = size.height * 0.48f
            val contactY = size.height - progressHeight
            drawRect(
                color = theme.tileHitColor.copy(alpha = 0.85f),
                topLeft = Offset(0f, contactY),
                size = Size(size.width, progressHeight)
            )
            drawLine(
                color = Color.White,
                start = Offset(2.dp.toPx(), contactY),
                end = Offset(size.width - 2.dp.toPx(), contactY),
                strokeWidth = 2.5.dp.toPx()
            )
            drawRect(
                color = theme.tileHitColor,
                style = Stroke(width = 2.dp.toPx())
            )

            val centerX = size.width / 2f
            val circleRadius = min(15.dp.toPx(), (size.width - 14.dp.toPx()) / 2f)
            val circleCenter = Offset(centerX, size.height - circleRadius - 6.dp.toPx())
            val lineTop = 8.dp.toPx()
            val lineBottom = circleCenter.y - circleRadius

            if (lineBottom > lineTop) {
                drawLine(
                    color = Color.White.copy(alpha = 0.95f),
                    start = Offset(centerX, lineTop),
                    end = Offset(centerX, lineBottom),
                    strokeWidth = 3.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.95f),
                    radius = 3.5.dp.toPx(),
                    center = Offset(centerX, lineTop)
                )
            }

            drawCircle(
                color = theme.tileHitColor,
                radius = circleRadius,
                center = circleCenter
            )
            drawCircle(
                color = Color.White,
                radius = circleRadius,
                center = circleCenter,
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawCircle(
                color = Color.White,
                radius = circleRadius * 0.45f,
                center = circleCenter
            )
        }

        Icon(
            imageVector = Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = theme.playBg,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 105.dp, y = (-2).dp)
                .size(26.dp)
        )

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 14.dp, end = 14.dp),
            shape = RoundedCornerShape(10.dp),
            color = theme.playBg.copy(alpha = 0.15f),
            border = BorderStroke(1.2.dp, theme.playBg.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = theme.playBg,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.charging_combo),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        color = theme.playBg
                    )
                )
            }
        }
    }
}

@Composable
private fun MistakeVisual() {
    val theme = LocalEchoTheme.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ErrorRed.copy(alpha = 0.10f),
        border = BorderStroke(1.5.dp, ErrorRed.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ErrorRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.miss_trigger_title),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.0.sp,
                        color = ErrorRed
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.miss_trigger_text),
                    style = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (theme.isDark) Color.White.copy(alpha = 0.72f) else theme.textSecondary,
                        lineHeight = 16.sp
                    )
                )
            }
        }
    }
}
