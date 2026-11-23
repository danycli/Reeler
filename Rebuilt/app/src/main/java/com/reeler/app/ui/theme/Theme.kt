package com.reeler.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * App-wide palettes. Purple (the logo colour) is the default.
 */
enum class AppTheme(
    val key: String,
    val label: String,
    val accent: Int,
    val surface: Int,
    val background: Int,
    val muted: Int,
) {
    PURPLE(
        key = "purple",
        label = "Purple",
        accent = 0xFFB69CFF.toInt(),
        surface = 0xFF1C1726.toInt(),
        background = 0xFF120F1A.toInt(),
        muted = 0xFFA79BC2.toInt(),
    ),
    EMERALD(
        key = "emerald",
        label = "Emerald",
        accent = 0xFF6EE7A8.toInt(),
        surface = 0xFF151C18.toInt(),
        background = 0xFF0B0F0D.toInt(),
        muted = 0xFF8FA396.toInt(),
    ),
    MIDNIGHT(
        key = "midnight",
        label = "Midnight",
        accent = 0xFF6FB6FF.toInt(),
        surface = 0xFF121B26.toInt(),
        background = 0xFF0A1018.toInt(),
        muted = 0xFF8FA3B8.toInt(),
    ),
    SUNSET(
        key = "sunset",
        label = "Sunset",
        accent = 0xFFFFA06B.toInt(),
        surface = 0xFF241814.toInt(),
        background = 0xFF170F0D.toInt(),
        muted = 0xFFBFA292.toInt(),
    );

    companion object {
        fun from(key: String?): AppTheme = entries.firstOrNull { it.key == key } ?: PURPLE
    }
}

private fun colorSchemeFor(theme: AppTheme) = when (theme) {
    AppTheme.PURPLE -> darkColorScheme(
        primary = Color(0xFFB69CFF),
        onPrimary = Color(0xFF1B0F33),
        primaryContainer = Color(0xFF33265C),
        onPrimaryContainer = Color(0xFFE7DEFF),
        secondary = Color(0xFF9C8BD6),
        background = Color(0xFF120F1A),
        onBackground = Color(0xFFEDE9F7),
        surface = Color(0xFF1C1726),
        onSurface = Color(0xFFEDE9F7),
        surfaceVariant = Color(0xFF292236),
        onSurfaceVariant = Color(0xFFA79BC2),
        outline = Color(0xFF4A3F63),
    )
    AppTheme.EMERALD -> darkColorScheme(
        primary = Color(0xFF6EE7A8),
        onPrimary = Color(0xFF062014),
        primaryContainer = Color(0xFF1E3A2B),
        onPrimaryContainer = Color(0xFFB7F3D2),
        secondary = Color(0xFF9BE7C4),
        background = Color(0xFF0B0F0D),
        onBackground = Color(0xFFE8F3EC),
        surface = Color(0xFF151C18),
        onSurface = Color(0xFFE8F3EC),
        surfaceVariant = Color(0xFF1F2A24),
        onSurfaceVariant = Color(0xFF8FA396),
        outline = Color(0xFF3A4A41),
    )
    AppTheme.MIDNIGHT -> darkColorScheme(
        primary = Color(0xFF6FB6FF),
        onPrimary = Color(0xFF04121F),
        primaryContainer = Color(0xFF1B3048),
        onPrimaryContainer = Color(0xFFD3E7FF),
        secondary = Color(0xFF8FC7FF),
        background = Color(0xFF0A1018),
        onBackground = Color(0xFFE6EFF9),
        surface = Color(0xFF121B26),
        onSurface = Color(0xFFE6EFF9),
        surfaceVariant = Color(0xFF1B2735),
        onSurfaceVariant = Color(0xFF8FA3B8),
        outline = Color(0xFF37475A),
    )
    AppTheme.SUNSET -> darkColorScheme(
        primary = Color(0xFFFFA06B),
        onPrimary = Color(0xFF1F0D00),
        primaryContainer = Color(0xFF43261A),
        onPrimaryContainer = Color(0xFFFFDCCB),
        secondary = Color(0xFFFFC08F),
        background = Color(0xFF170F0D),
        onBackground = Color(0xFFF6E9E2),
        surface = Color(0xFF241814),
        onSurface = Color(0xFFF6E9E2),
        surfaceVariant = Color(0xFF32231C),
        onSurfaceVariant = Color(0xFFBFA292),
        outline = Color(0xFF5A4335),
    )
}

/**
 * Depth and rule tokens that Material 3 does not name. Kept as composable getters so every screen
 * derives them from the active palette instead of hard-coding alphas.
 */
object ReelerTokens {

    /** 1 dp rules inside cards and between rows. */
    val hairline: Color @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
    val hairlineStrong: Color @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.13f)

    /** Secondary copy: captions, kickers, sub-lines. */
    val muted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

    /** Quiet fills for chips, icon buttons and segmented tracks. */
    val subtleFill: Color @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)

    /** Accent wash that fades into the card surface behind the hero metric. */
    @Composable
    fun heroWash(accent: Color): Brush = Brush.verticalGradient(
        0f to accent.copy(alpha = 0.17f),
        0.6f to MaterialTheme.colorScheme.surface,
        1f to MaterialTheme.colorScheme.surface,
    )
}

@Composable
fun ReelerTheme(theme: AppTheme = AppTheme.PURPLE, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorSchemeFor(theme),
        typography = ReelerTypography,
        content = content,
    )
}
