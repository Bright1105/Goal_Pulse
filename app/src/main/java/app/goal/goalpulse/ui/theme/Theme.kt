package app.goal.goalpulse.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// 1. Dark Theme: Deep black background with light text
private val DarkColorScheme = darkColorScheme(
    primary = ElectricGreen,
    error = AlertRed,
    background = NearBlack,       // FIX: Dark background for Dark Mode
    surface = SurfaceDark,
    onPrimary = NearBlack,        // Black text on top of the green button
    onBackground = OnSurfaceLight, // FIX: Light gray text on black background
    onSurface = OnSurfaceLight
)

// 2. Light Theme: Light gray background with dark text
private val LightColorScheme = lightColorScheme(
    primary = ElectricGreen,
    error = AlertRed,
    background = LightGrayBackground,
    surface = White,
    onPrimary = NearBlack,
    onBackground = DarkText,       // FIX: Dark text on light background
    onSurface = DarkText
)

data class AppDimensions(
    val none: Dp = 0.dp,
    val paddingExtraSmall: Dp = 4.dp,
    val paddingSmall: Dp = 8.dp,
    val paddingMedium: Dp = 16.dp, // Default standard
    val paddingLarge: Dp = 24.dp,
    val paddingExtraLarge: Dp = 32.dp,

    val cardRadius: Dp = 14.dp, // Your design system specific
    val iconSizeSmall: Dp = 16.dp,
    val iconSizeMedium: Dp = 24.dp,
    val iconSizeLarge: Dp = 32.dp,

    val topBarHeight: Dp = 64.dp,
    val bottomBarHeight: Dp = 80.dp
)

val LocalAppDimensions = staticCompositionLocalOf { AppDimensions() }


val MaterialTheme.dimens: AppDimensions
    @Composable
    get() = LocalAppDimensions.current
@Composable
fun GoalPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalAppDimensions provides AppDimensions()) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = Shapes,
            typography = Typography,
            content = content
        )
    }
}