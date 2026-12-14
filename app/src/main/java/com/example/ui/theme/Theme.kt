package com.jbuilds.bingemode.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape

private val BingeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    largeIncreased = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp)
)

val LocalElementBorders = androidx.compose.runtime.compositionLocalOf { false }

@Composable
fun Modifier.elementBorder(
    shape: androidx.compose.ui.graphics.Shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp)
): Modifier {
    val enabled = LocalElementBorders.current
    return if (enabled) {
        this.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
            shape = shape
        )
    } else {
        this
    }
}

@Composable
internal fun Modifier.screenBackground(
    middleColor: Color = MaterialTheme.colorScheme.surfaceContainer
): Modifier {
    val colors = MaterialTheme.colorScheme
    if (colors.background == Color.Black) return background(Color.Black)

    return background(
        brush = Brush.verticalGradient(
            colors = listOf(colors.background, middleColor, colors.primary.copy(alpha = 0.1f))
        )
    )
}

// --- 1. ORIGINAL KRAFT CINEMA THEME ---
private val DarkCinemaColorScheme = darkColorScheme(
    primary = Gold80,
    secondary = GoldGrey80,
    tertiary = AccentGold80,
    background = CharcoalDark,
    surface = CharcoalContainer,
    surfaceVariant = CharcoalVariant,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    error = Color(0xFFCF6679),
    primaryContainer = Color(0xFF554510),
    onPrimaryContainer = Color(0xFFEEE1C9),
    secondaryContainer = Color(0xFF4C463A),
    onSecondaryContainer = Color(0xFFE6E2DA),
    tertiaryContainer = Color(0xFF574421),
    onTertiaryContainer = Color(0xFFFADEB8),
    surfaceDim = Color(0xFF161310),
    surfaceBright = Color(0xFF3B3937),
    surfaceContainerLowest = Color(0xFF110E0B),
    surfaceContainerLow = Color(0xFF1F1B17),
    surfaceContainer = Color(0xFF241F1B),
    surfaceContainerHigh = Color(0xFF2D2926),
    surfaceContainerHighest = Color(0xFF373432)
)

private val LightCinemaColorScheme = lightColorScheme(
    primary = Color(0xFFBF3713),
    secondary = Color(0xFF6D4C41),
    tertiary = Color(0xFFFF8F00),
    background = Color(0xFFFAF2ED),
    surface = Color.White,
    surfaceVariant = Color(0xFFF1E6DF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color(0xFF201A18),
    onSurface = Color(0xFF201A18),
    onSurfaceVariant = Color(0xFF53433E),
    outline = Color(0xFF85736E),
    primaryContainer = Color(0xFFF4DDDB),
    onPrimaryContainer = Color(0xFF842508),
    secondaryContainer = Color(0xFFE5E2E1),
    onSecondaryContainer = Color(0xFF5D4036),
    tertiaryContainer = Color(0xFFFFDBCB),
    onTertiaryContainer = Color(0xFF6D3A00),
    errorContainer = Color(0xFFEFDFDF),
    onErrorContainer = Color(0xFF8E1111),
    surfaceDim = Color(0xFFE2D8D1),
    surfaceBright = Color(0xFFFBF9F7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F3EF),
    surfaceContainer = Color(0xFFF4ECE7),
    surfaceContainerHigh = Color(0xFFF1E6DF),
    surfaceContainerHighest = Color(0xFFEBE0DA)
)

// --- 2. CYBERPUNK NEON ---
private val DarkCyberpunkColorScheme = darkColorScheme(
    primary = Color(0xFFFF007F), // Vivid Cyber Pink
    secondary = Color(0xFF00F0FF), // Vivid Cyber Cyan
    tertiary = Color(0xFFBF5AF2), // Purple Ray
    background = Color(0xFF0B0714), // Midnight space
    surface = Color(0xFF141021),
    surfaceVariant = Color(0xFF211933),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFFECE6F4),
    onSurface = Color(0xFFECE6F4),
    onSurfaceVariant = Color(0xFFD2CADC),
    outline = Color(0xFF988F9F),
    error = Color(0xFFFF2D55),
    primaryContainer = Color(0xFF8F0044),
    onPrimaryContainer = Color(0xFFFFD9E2),
    secondaryContainer = Color(0xFF004F54),
    onSecondaryContainer = Color(0xFF82F3FF),
    tertiaryContainer = Color(0xFF652C82),
    onTertiaryContainer = Color(0xFFEDDCFB),
    surfaceDim = Color(0xFF161024),
    surfaceBright = Color(0xFF3B3746),
    surfaceContainerLowest = Color(0xFF100B1C),
    surfaceContainerLow = Color(0xFF1F1730),
    surfaceContainer = Color(0xFF231B34),
    surfaceContainerHigh = Color(0xFF2C273B),
    surfaceContainerHighest = Color(0xFF373242)
)

private val LightCyberpunkColorScheme = lightColorScheme(
    primary = Color(0xFFB90057),
    secondary = Color(0xFF00838F),
    tertiary = Color(0xFF8E24AA),
    background = Color(0xFFFCEDF3),
    surface = Color.White,
    surfaceVariant = Color(0xFFF3DCE4),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF2A151C),
    onSurface = Color(0xFF2A151C),
    onSurfaceVariant = Color(0xFF534146),
    outline = Color(0xFF857176),
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = Color(0xFF8F0044),
    secondaryContainer = Color(0xFFDBE4E6),
    onSecondaryContainer = Color(0xFF004F56),
    tertiaryContainer = Color(0xFFE8DFEC),
    onTertiaryContainer = Color(0xFF731B8A),
    errorContainer = Color(0xFFEFDFDF),
    onErrorContainer = Color(0xFF8E1111),
    surfaceDim = Color(0xFFEBD4DC),
    surfaceBright = Color(0xFFFDF8FA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF1F4),
    surfaceContainer = Color(0xFFF8EAEF),
    surfaceContainerHigh = Color(0xFFF5E4EA),
    surfaceContainerHighest = Color(0xFFF3DDE5)
)

// --- 3. SUNSET AMBER ---
private val DarkSunsetColorScheme = darkColorScheme(
    primary = Color(0xFFFF7043), // Terracotta sunset
    secondary = Color(0xFFFFCA28), // Golden sand
    tertiary = Color(0xFFFF3D00),
    background = Color(0xFF140D0C), // Dusty canyon night
    surface = Color(0xFF1F1513),
    surfaceVariant = Color(0xFF33221E),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFFF4ECE9),
    onSurface = Color(0xFFF4ECE9),
    onSurfaceVariant = Color(0xFFDAC6C0),
    outline = Color(0xFF9E8D89),
    error = Color(0xFFE53935),
    primaryContainer = Color(0xFF78311A),
    onPrimaryContainer = Color(0xFFFFDAD5),
    secondaryContainer = Color(0xFF584407),
    onSecondaryContainer = Color(0xFFFFDEA2),
    tertiaryContainer = Color(0xFF8A1C00),
    onTertiaryContainer = Color(0xFFFFDAD8),
    surfaceDim = Color(0xFF1C110E),
    surfaceBright = Color(0xFF423734),
    surfaceContainerLowest = Color(0xFF150C0A),
    surfaceContainerLow = Color(0xFF261815),
    surfaceContainer = Color(0xFF2B1C18),
    surfaceContainerHigh = Color(0xFF362623),
    surfaceContainerHighest = Color(0xFF3E322F)
)

private val LightSunsetColorScheme = lightColorScheme(
    primary = Color(0xFFAD350D),
    secondary = Color(0xFFFFA000),
    tertiary = Color(0xFFB53813),
    background = Color(0xFFFFF7F4),
    surface = Color.White,
    surfaceVariant = Color(0xFFF9EAE5),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = Color(0xFF24140F),
    onSurface = Color(0xFF24140F),
    onSurfaceVariant = Color(0xFF50413C),
    outline = Color(0xFF82706B),
    primaryContainer = Color(0xFFF8DCDA),
    onPrimaryContainer = Color(0xFF832609),
    secondaryContainer = Color(0xFFFFDCC5),
    onSecondaryContainer = Color(0xFF673D00),
    tertiaryContainer = Color(0xFFF4DDDB),
    onTertiaryContainer = Color(0xFF842508),
    errorContainer = Color(0xFFEFDFDF),
    onErrorContainer = Color(0xFF8E1111),
    surfaceDim = Color(0xFFE5D7D3),
    surfaceBright = Color(0xFFFDF8F7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF2EF),
    surfaceContainer = Color(0xFFF9EBE6),
    surfaceContainerHigh = Color(0xFFF4E5E0),
    surfaceContainerHighest = Color(0xFFEEE0DB)
)

// --- 4. FOREST SAGE ---
private val DarkForestColorScheme = darkColorScheme(
    primary = Color(0xFF81C784), // Mossy Silver Sage
    secondary = Color(0xFFAED581), // Light lime shoot
    tertiary = Color(0xFF4DB6AC),
    background = Color(0xFF0A0D0B), // Deep canopy shadow
    surface = Color(0xFF131714),
    surfaceVariant = Color(0xFF212822),
    onPrimary = Color(0xFF0C250E),
    onSecondary = Color(0xFF0C250E),
    onTertiary = Color.Black,
    onBackground = Color(0xFFE2E4DF),
    onSurface = Color(0xFFE2E4DF),
    onSurfaceVariant = Color(0xFFC0C9BF),
    outline = Color(0xFF8C9388),
    error = Color(0xFFE57373),
    primaryContainer = Color(0xFF304E31),
    onPrimaryContainer = Color(0xFFD3E8D4),
    secondaryContainer = Color(0xFF3C4C2A),
    onSecondaryContainer = Color(0xFFD6E8C5),
    tertiaryContainer = Color(0xFF1D4E4A),
    onTertiaryContainer = Color(0xFFD2E7E4),
    surfaceDim = Color(0xFF101411),
    surfaceBright = Color(0xFF363A36),
    surfaceContainerLowest = Color(0xFF0B0F0C),
    surfaceContainerLow = Color(0xFF171D18),
    surfaceContainer = Color(0xFF1B211C),
    surfaceContainerHigh = Color(0xFF252C26),
    surfaceContainerHighest = Color(0xFF313632)
)

private val LightForestColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),
    secondary = Color(0xFF416D24),
    tertiary = Color(0xFF00796B),
    background = Color(0xFFF0F5F1),
    surface = Color.White,
    surfaceVariant = Color(0xFFDFEDE0),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF101912),
    onSurface = Color(0xFF101912),
    onSurfaceVariant = Color(0xFF404E42),
    outline = Color(0xFF707E71),
    primaryContainer = Color(0xFFDEE4DE),
    onPrimaryContainer = Color(0xFF1B511E),
    secondaryContainer = Color(0xFFDEE4DB),
    onSecondaryContainer = Color(0xFF2E4F17),
    tertiaryContainer = Color(0xFFDDE4E2),
    onTertiaryContainer = Color(0xFF005047),
    errorContainer = Color(0xFFEFDFDF),
    onErrorContainer = Color(0xFF8E1111),
    surfaceDim = Color(0xFFD0DDD1),
    surfaceBright = Color(0xFFF7FAF7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF5EF),
    surfaceContainer = Color(0xFFE6F1E7),
    surfaceContainerHigh = Color(0xFFDEECDF),
    surfaceContainerHighest = Color(0xFFD8E6D9)
)

// --- 5. SWEET LAVENDER ---
private val DarkLavenderColorScheme = darkColorScheme(
    primary = Color(0xFFB39DDB), // Lavender soft mist
    secondary = Color(0xFF80DEEA), // Dreamy teal
    tertiary = Color(0xFFF48FB1),
    background = Color(0xFF0B0910), // Midnight amethyst
    surface = Color(0xFF14121B),
    surfaceVariant = Color(0xFF252130),
    onPrimary = Color(0xFF1E1235),
    onSecondary = Color(0xFF00363A),
    onTertiary = Color.Black,
    onBackground = Color(0xFFE6E1E9),
    onSurface = Color(0xFFE6E1E9),
    onSurfaceVariant = Color(0xFFC9C4D3),
    outline = Color(0xFF938F9E),
    error = Color(0xFFFF8A80),
    primaryContainer = Color(0xFF4C425F),
    onPrimaryContainer = Color(0xFFE5E0F2),
    secondaryContainer = Color(0xFF284C51),
    onSecondaryContainer = Color(0xFFBCEBF2),
    tertiaryContainer = Color(0xFF663948),
    onTertiaryContainer = Color(0xFFFBDAE3),
    surfaceDim = Color(0xFF15121C),
    surfaceBright = Color(0xFF3A3841),
    surfaceContainerLowest = Color(0xFF0F0D15),
    surfaceContainerLow = Color(0xFF1D1A26),
    surfaceContainer = Color(0xFF211D2B),
    surfaceContainerHigh = Color(0xFF2B2835),
    surfaceContainerHighest = Color(0xFF36333E)
)

private val LightLavenderColorScheme = lightColorScheme(
    primary = Color(0xFF673AB7),
    secondary = Color(0xFF006F7D),
    tertiary = Color(0xFFD81B60),
    background = Color(0xFFF5F3FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFE9E4F3),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF150F22),
    onSurface = Color(0xFF150F22),
    onSurfaceVariant = Color(0xFF4B4356),
    outline = Color(0xFF7B738A),
    primaryContainer = Color(0xFFE4E1EF),
    onPrimaryContainer = Color(0xFF552F99),
    secondaryContainer = Color(0xFFD8E5E8),
    onSecondaryContainer = Color(0xFF004F58),
    tertiaryContainer = Color(0xFFF5DDE1),
    onTertiaryContainer = Color(0xFF8C0E3C),
    errorContainer = Color(0xFFEFDFDF),
    onErrorContainer = Color(0xFF8E1111),
    surfaceDim = Color(0xFFDDD8E6),
    surfaceBright = Color(0xFFFAF9FC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F2F9),
    surfaceContainer = Color(0xFFF0ECF7),
    surfaceContainerHigh = Color(0xFFEBE6F4),
    surfaceContainerHighest = Color(0xFFE5E0EF)
)

@Composable
internal fun bingeColorScheme(
    themeMode: String,
    darkTheme: Boolean,
    isAmoled: Boolean
): ColorScheme {
    val context = LocalContext.current
    var colorScheme = when (themeMode) {
        "adaptive" -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                // Return Cinema fallback if system doesn't support wallpaper dynamic color
                if (darkTheme) DarkCinemaColorScheme else LightCinemaColorScheme
            }
        }
        "cinema" -> {
            if (darkTheme) DarkCinemaColorScheme else LightCinemaColorScheme
        }
        "cyberpunk" -> {
            if (darkTheme) DarkCyberpunkColorScheme else LightCyberpunkColorScheme
        }
        "sunset" -> {
            if (darkTheme) DarkSunsetColorScheme else LightSunsetColorScheme
        }
        "forest" -> {
            if (darkTheme) DarkForestColorScheme else LightForestColorScheme
        }
        "lavender" -> {
            if (darkTheme) DarkLavenderColorScheme else LightLavenderColorScheme
        }
        else -> {
            if (darkTheme) DarkCinemaColorScheme else LightCinemaColorScheme
        }
    }

    if (isAmoled && darkTheme) {
        colorScheme = colorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF121212),
            surfaceDim = Color.Black,
            surfaceBright = Color(0xFF1A1A1A),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF080808),
            surfaceContainer = Color(0xFF101010),
            surfaceContainerHigh = Color(0xFF161616),
            surfaceContainerHighest = Color(0xFF1E1E1E)
        )
    }

    return colorScheme
}

@Composable
fun BingeModeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: String = "adaptive",
    isAmoled: Boolean = false,
    elementBorders: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = bingeColorScheme(themeMode, darkTheme, isAmoled)
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        shapes = BingeShapes,
        typography = Typography,
        content = {
            CompositionLocalProvider(
                LocalElementBorders provides elementBorders,
                LocalContentColor provides colors.onBackground,
                content = content
            )
        }
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    BingeModeTheme(darkTheme = darkTheme, themeMode = "adaptive", content = content)
}
