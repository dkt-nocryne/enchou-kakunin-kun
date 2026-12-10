package com.bix.bixcalculator.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private val LuxuryColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = LuxuryBackground,
    primaryContainer = LuxuryControl,
    onPrimaryContainer = LuxuryText,
    secondary = LuxuryControl,
    onSecondary = LuxuryText,
    secondaryContainer = LuxuryControl,
    onSecondaryContainer = LuxuryText,
    tertiary = LuxuryGold,
    onTertiary = LuxuryBackground,
    background = LuxuryBackground,
    onBackground = LuxuryText,
    surface = LuxuryBackground,
    onSurface = LuxuryText,
    surfaceVariant = LuxurySurface,
    onSurfaceVariant = LuxuryMuted,
    outline = LuxuryBorder,
    outlineVariant = LuxuryBorder,
    error = Color(0xFFE6A49B)
)

@Composable
fun BIXCalculatorTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.statusBarColor = LuxuryBackground.toArgb()
            window.navigationBarColor = LuxuryBackground.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
                // 時計や通知が並ぶ画面上部のステータスバーを隠す。
                // 上端から下にスワイプすると一時的に表示され、しばらくすると自動で消える。
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(WindowInsetsCompat.Type.statusBars())
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }
    MaterialTheme(
        colorScheme = LuxuryColorScheme,
        typography = Typography,
        content = content
    )
}
