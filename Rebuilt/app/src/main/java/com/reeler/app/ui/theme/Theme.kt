package com.reeler.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * App-wide finishes. Purple is the brand colour and the default. Every finish is a mid-tone body
 * rather than near-black, because highlights and cast shadows only read on a mid-tone.
 *
 * The ARGB ints are shared with the overlay and the widget, which are not Compose surfaces.
 */
enum class AppTheme(
    val key: String,
    val label: String,
    /** The lamp: primary actions, the budget track and live figures. */
    val accent: Int,
    /** Lit top edge of the body, and the darker foot it falls away to. */
    val backgroundTop: Int,
    val background: Int,
    /** Raised slabs: lit top and shaded bottom. */
    val surfaceTop: Int,
    val surface: Int,
    val muted: Int,
    val ink: Int,
) {
    PURPLE(
        key = "purple",
        label = "Royal",
        accent = 0xFFFFD08A.toInt(),
        backgroundTop = 0xFF43277A.toInt(),
        background = 0xFF231244.toInt(),
        surfaceTop = 0xFF553793.toInt(),
        surface = 0xFF3B2370.toInt(),
        muted = 0xFFCBBDE8.toInt(),
        ink = 0xFFF8F4FF.toInt(),
    ),
    EMERALD(
        key = "emerald",
        label = "Emerald",
        accent = 0xFFA6F2B8.toInt(),
        backgroundTop = 0xFF1A5446.toInt(),
        background = 0xFF0B2B24.toInt(),
        surfaceTop = 0xFF25685A.toInt(),
        surface = 0xFF174639.toInt(),
        muted = 0xFFB0D3C6.toInt(),
        ink = 0xFFF1FBF6.toInt(),
    ),
    MIDNIGHT(
        key = "midnight",
        label = "Midnight",
        accent = 0xFF9ED8FF.toInt(),
        backgroundTop = 0xFF1F3F74.toInt(),
        background = 0xFF0D1D3D.toInt(),
        surfaceTop = 0xFF2C5190.toInt(),
        surface = 0xFF1B3664.toInt(),
        muted = 0xFFB4C8E8.toInt(),
        ink = 0xFFF2F7FF.toInt(),
    ),
    SUNSET(
        key = "sunset",
        label = "Sunset",
        accent = 0xFFFFC08C.toInt(),
        backgroundTop = 0xFF74363B.toInt(),
        background = 0xFF3A171F.toInt(),
        surfaceTop = 0xFF8A464A.toInt(),
        surface = 0xFF602C33.toInt(),
        muted = 0xFFEBC8C0.toInt(),
        ink = 0xFFFFF6F2.toInt(),
    );

    companion object {
        /** Limit reached. Used by the overlay and widget too, always beside a label. */
        const val ALERT: Int = 0xFFFF9AA2.toInt()

        fun from(key: String?): AppTheme = entries.firstOrNull { it.key == key } ?: PURPLE
    }
}

private fun colorSchemeFor(theme: AppTheme): ColorScheme {
    val accent = Color(theme.accent)
    val body = Color(theme.background)
    val surface = Color(theme.surface)
    val surfaceTop = Color(theme.surfaceTop)
    val ink = Color(theme.ink)
    return darkColorScheme(
        primary = accent,
        onPrimary = lerp(body, Color.Black, 0.35f),
        primaryContainer = surfaceTop,
        onPrimaryContainer = ink,
        secondary = Color(theme.muted),
        background = body,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceTop,
        onSurfaceVariant = Color(theme.muted),
        outline = Color(theme.muted).copy(alpha = 0.5f),
        error = Color(AppTheme.ALERT),
        onError = lerp(body, Color.Black, 0.35f),
    )
}

private val LocalAppTheme = staticCompositionLocalOf { AppTheme.PURPLE }

/**
 * Light, depth and rule tokens. One light source sits above every screen: top edges catch it,
 * bottom edges fall into shade, and recesses do the opposite.
 */
object ReelerTokens {

    val theme: AppTheme @Composable get() = LocalAppTheme.current

    val hairline: Color @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    /** Secondary copy: captions and supporting lines. */
    val muted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

    /** Cast shadows are tinted with the body colour, never neutral grey. */
    val shadow: Color
        @Composable get() = lerp(MaterialTheme.colorScheme.background, Color.Black, 0.7f)

    /** Floor of a recessed channel or window. */
    val recess: Color
        @Composable get() = lerp(MaterialTheme.colorScheme.background, Color.Black, 0.32f)

    val body: Brush
        @Composable get() = Brush.verticalGradient(
            listOf(Color(theme.backgroundTop), Color(theme.background)),
        )

    val slab: Brush
        @Composable get() = Brush.verticalGradient(
            listOf(Color(theme.surfaceTop), Color(theme.surface)),
        )

    /** Edge light for a raised shape: bright on top, shaded underneath. */
    val raisedEdge: Brush
        @Composable get() = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.34f),
            0.35f to Color.White.copy(alpha = 0.08f),
            1f to Color.Black.copy(alpha = 0.30f),
        )

    /** Edge light for a recess: shaded on top, caught at the bottom lip. */
    val recessedEdge: Brush
        @Composable get() = Brush.verticalGradient(
            0f to Color.Black.copy(alpha = 0.50f),
            0.7f to Color.White.copy(alpha = 0.04f),
            1f to Color.White.copy(alpha = 0.24f),
        )
}

@Composable
fun ReelerTheme(theme: AppTheme = AppTheme.PURPLE, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppTheme provides theme) {
        MaterialTheme(
            colorScheme = colorSchemeFor(theme),
            typography = ReelerTypography,
            content = content,
        )
    }
}
