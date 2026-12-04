package {{PACKAGE}}.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

private fun Color.lighten(fraction: Float) = lerp(this, Color.White, fraction)

private val LightColors: ColorScheme = lightColorScheme(
    primary = BrandColors.Primary,
    onPrimary = Color.White,
    primaryContainer = BrandColors.Primary.lighten(0.8f),
    secondary = BrandColors.Secondary,
    onSecondary = Color.White,
    secondaryContainer = BrandColors.Secondary.lighten(0.8f),
    tertiary = BrandColors.Tertiary,
    onTertiary = Color.White,
    tertiaryContainer = BrandColors.Tertiary.lighten(0.8f),
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = BrandColors.Primary.lighten(0.45f),
    onPrimary = Color.Black,
    secondary = BrandColors.Secondary.lighten(0.45f),
    onSecondary = Color.Black,
    tertiary = BrandColors.Tertiary.lighten(0.45f),
    onTertiary = Color.Black,
)

/**
 * App theme. Uses Material You dynamic color on Android 12+ when [dynamicColor] is true,
 * otherwise the brand color scheme generated from `branding/brand.json`.
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors

        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
