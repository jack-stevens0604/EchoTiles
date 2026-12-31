package com.sidhant.echotiles.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sidhant.echotiles.R

val FredokaFontFamily = FontFamily(
    Font(R.font.fredoka, FontWeight.Normal),
    Font(R.font.fredoka, FontWeight.Medium),
    Font(R.font.fredoka, FontWeight.SemiBold),
    Font(R.font.fredoka, FontWeight.Bold),
    Font(R.font.fredoka, FontWeight.ExtraBold),
    Font(R.font.fredoka, FontWeight.Black)
)

val EchoTypography = Typography(
    displayLarge = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Black, fontSize = 36.sp),
    headlineMedium = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp),
    bodyLarge = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelLarge = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp),
    labelSmall = TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
)

enum class AppThemeId(val storageName: String) {
    CLEAN("clean"),
    DARK("dark"),
    AMOLED("amoled"),
    FOREST("forest"),
    OCEAN("ocean"),
    SUNSET("sunset")
}

data class EchoThemeData(
    val id: AppThemeId,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val appBarBg: Color,
    val appBarFg: Color,
    val playBg: Color,
    val playBorder: Color,
    val playShadow: Color,
    val songsBg: Color,
    val songsBorder: Color,
    val songsShadow: Color,
    val settingsBg: Color,
    val settingsBorder: Color,
    val settingsShadow: Color,
    val tileColor: Color,
    val tileBorder: Color,
    val tileHitColor: Color,
    val tileTailColor: Color,
    val cardBg: Color,
    val dialogBg: Color,
    val switchActiveColor: Color
) {
    val isDark: Boolean get() = background.luminance() < 0.3f

    fun toColorScheme(): ColorScheme {
        val errorRed = Color(0xFFEF4444)
        return if (isDark) {
            darkColorScheme(
                primary = playBg,
                onPrimary = Color.White,
                secondary = songsBg,
                onSecondary = Color.White,
                background = background,
                onBackground = textPrimary,
                surface = surface,
                onSurface = textPrimary,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = textSecondary,
                error = errorRed,
                onError = Color.White,
                outline = border
            )
        } else {
            lightColorScheme(
                primary = playBg,
                onPrimary = Color.White,
                secondary = songsBg,
                onSecondary = Color.White,
                background = background,
                onBackground = textPrimary,
                surface = surface,
                onSurface = textPrimary,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = textSecondary,
                error = errorRed,
                onError = Color.White,
                outline = border
            )
        }
    }
}

object EchoThemes {
    val Clean = EchoThemeData(
        id = AppThemeId.CLEAN,
        background = Color(0xFFF8FAFC),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE2E8F0),
        border = Color(0xFF94A3B8),
        borderStrong = Color(0xFF64748B),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        textMuted = Color(0xFF64748B),
        appBarBg = Color(0xFFF8FAFC),
        appBarFg = Color(0xFF0F172A),
        playBg = Color(0xFF10B981),
        playBorder = Color(0xFF047857),
        playShadow = Color(0xFF047857),
        songsBg = Color(0xFF3897F0),
        songsBorder = Color(0xFF1E6BB8),
        songsShadow = Color(0xFF1E6BB8),
        settingsBg = Color(0xFF8B5CF6),
        settingsBorder = Color(0xFF6D28D9),
        settingsShadow = Color(0xFF6D28D9),
        tileColor = Color(0xFF1E293B),
        tileBorder = Color(0xFF0F172A),
        tileHitColor = Color(0xFF10B981),
        tileTailColor = Color(0xFF334155),
        cardBg = Color(0xFFFFFFFF),
        dialogBg = Color(0xFFFFFFFF),
        switchActiveColor = Color(0xFF10B981)
    )

    val Dark = EchoThemeData(
        id = AppThemeId.DARK,
        background = Color(0xFF0F172A),
        surface = Color(0xFF1E293B),
        surfaceVariant = Color(0xFF334155),
        border = Color(0xFF475569),
        borderStrong = Color(0xFF64748B),
        textPrimary = Color(0xFFF1F5F9),
        textSecondary = Color(0xFFCBD5E1),
        textMuted = Color(0xFF94A3B8),
        appBarBg = Color(0xFF1E293B),
        appBarFg = Color(0xFFF1F5F9),
        playBg = Color(0xFF10B981),
        playBorder = Color(0xFF047857),
        playShadow = Color(0xFF064E3B),
        songsBg = Color(0xFF3B82F6),
        songsBorder = Color(0xFF1D4ED8),
        songsShadow = Color(0xFF1E3A8A),
        settingsBg = Color(0xFF8B5CF6),
        settingsBorder = Color(0xFF6D28D9),
        settingsShadow = Color(0xFF4C1D95),
        tileColor = Color(0xFF38BDF8),
        tileBorder = Color(0xFF0284C7),
        tileHitColor = Color(0xFF34D399),
        tileTailColor = Color(0xFF0369A1),
        cardBg = Color(0xFF1E293B),
        dialogBg = Color(0xFF1E293B),
        switchActiveColor = Color(0xFF10B981)
    )

    val Amoled = EchoThemeData(
        id = AppThemeId.AMOLED,
        background = Color(0xFF000000),
        surface = Color(0xFF0A0A0A),
        surfaceVariant = Color(0xFF171717),
        border = Color(0xFF27272A),
        borderStrong = Color(0xFF3F3F46),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFA1A1AA),
        textMuted = Color(0xFF71717A),
        appBarBg = Color(0xFF000000),
        appBarFg = Color(0xFFFFFFFF),
        playBg = Color(0xFF10B981),
        playBorder = Color(0xFF059669),
        playShadow = Color(0xFF047857),
        songsBg = Color(0xFF3B82F6),
        songsBorder = Color(0xFF2563EB),
        songsShadow = Color(0xFF1D4ED8),
        settingsBg = Color(0xFFA855F7),
        settingsBorder = Color(0xFF9333EA),
        settingsShadow = Color(0xFF7E22CE),
        tileColor = Color(0xFF2563EB),
        tileBorder = Color(0xFF1D4ED8),
        tileHitColor = Color(0xFF10B981),
        tileTailColor = Color(0xFF1E3A8A),
        cardBg = Color(0xFF0A0A0A),
        dialogBg = Color(0xFF0A0A0A),
        switchActiveColor = Color(0xFF10B981)
    )

    val Forest = EchoThemeData(
        id = AppThemeId.FOREST,
        background = Color(0xFF1A2E1A),
        surface = Color(0xFF243324),
        surfaceVariant = Color(0xFF2F4A2F),
        border = Color(0xFF4A6741),
        borderStrong = Color(0xFF5A7A50),
        textPrimary = Color(0xFFE8F5E9),
        textSecondary = Color(0xFFC8E6C9),
        textMuted = Color(0xFF81C784),
        appBarBg = Color(0xFF243324),
        appBarFg = Color(0xFFE8F5E9),
        playBg = Color(0xFF43A047),
        playBorder = Color(0xFF2E7D32),
        playShadow = Color(0xFF1B5E20),
        songsBg = Color(0xFF26A69A),
        songsBorder = Color(0xFF00796B),
        songsShadow = Color(0xFF004D40),
        settingsBg = Color(0xFF8D6E63),
        settingsBorder = Color(0xFF5D4037),
        settingsShadow = Color(0xFF3E2723),
        tileColor = Color(0xFF66BB6A),
        tileBorder = Color(0xFF2E7D32),
        tileHitColor = Color(0xFFA5D6A7),
        tileTailColor = Color(0xFF388E3C),
        cardBg = Color(0xFF243324),
        dialogBg = Color(0xFF243324),
        switchActiveColor = Color(0xFF43A047)
    )

    val Ocean = EchoThemeData(
        id = AppThemeId.OCEAN,
        background = Color(0xFF0D1B2A),
        surface = Color(0xFF1B2D3F),
        surfaceVariant = Color(0xFF243B52),
        border = Color(0xFF2E5F7A),
        borderStrong = Color(0xFF3A7A9C),
        textPrimary = Color(0xFFE0F2FE),
        textSecondary = Color(0xFFBAE6FD),
        textMuted = Color(0xFF7DD3FC),
        appBarBg = Color(0xFF1B2D3F),
        appBarFg = Color(0xFFE0F2FE),
        playBg = Color(0xFF0EA5E9),
        playBorder = Color(0xFF0369A1),
        playShadow = Color(0xFF0C4A6E),
        songsBg = Color(0xFF6366F1),
        songsBorder = Color(0xFF4338CA),
        songsShadow = Color(0xFF312E81),
        settingsBg = Color(0xFF8B5CF6),
        settingsBorder = Color(0xFF6D28D9),
        settingsShadow = Color(0xFF4C1D95),
        tileColor = Color(0xFF38BDF8),
        tileBorder = Color(0xFF0284C7),
        tileHitColor = Color(0xFF38BDF8),
        tileTailColor = Color(0xFF075985),
        cardBg = Color(0xFF1B2D3F),
        dialogBg = Color(0xFF1B2D3F),
        switchActiveColor = Color(0xFF0EA5E9)
    )

    val Sunset = EchoThemeData(
        id = AppThemeId.SUNSET,
        background = Color(0xFF1C0A00),
        surface = Color(0xFF2D1200),
        surfaceVariant = Color(0xFF3D1F00),
        border = Color(0xFF7C3A10),
        borderStrong = Color(0xFF9C4A18),
        textPrimary = Color(0xFFFFF3E0),
        textSecondary = Color(0xFFFFCCBC),
        textMuted = Color(0xFFFFAB91),
        appBarBg = Color(0xFF2D1200),
        appBarFg = Color(0xFFFFF3E0),
        playBg = Color(0xFFFF6B35),
        playBorder = Color(0xFFBF360C),
        playShadow = Color(0xFF870000),
        songsBg = Color(0xFFE91E63),
        songsBorder = Color(0xFF880E4F),
        songsShadow = Color(0xFF560027),
        settingsBg = Color(0xFF9C27B0),
        settingsBorder = Color(0xFF4A148C),
        settingsShadow = Color(0xFF12005E),
        tileColor = Color(0xFFFF7043),
        tileBorder = Color(0xFFBF360C),
        tileHitColor = Color(0xFFFFAB91),
        tileTailColor = Color(0xFFD84315),
        cardBg = Color(0xFF2D1200),
        dialogBg = Color(0xFF2D1200),
        switchActiveColor = Color(0xFFFF6B35)
    )

    val All = listOf(Amoled, Clean, Dark, Forest, Ocean, Sunset)

    fun fromId(id: AppThemeId): EchoThemeData = All.firstOrNull { it.id == id } ?: Amoled

    fun fromName(name: String): EchoThemeData = All.firstOrNull { it.id.storageName == name } ?: Amoled
}

val LocalEchoTheme = staticCompositionLocalOf { EchoThemes.Amoled }

val ErrorRed = Color(0xFFEF4444)
val StarGold = Color(0xFFFFB800)
val GitHubStarYellow = Color(0xFFEAB308)

@Composable
fun EchoTilesTheme(
    themeData: EchoThemeData = EchoThemes.Amoled,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalEchoTheme provides themeData) {
        MaterialTheme(
            colorScheme = themeData.toColorScheme(),
            typography = EchoTypography,
            content = content
        )
    }
}
