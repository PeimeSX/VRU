package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.GameConfig

data class ConsoleAccents(
    val leftNeon: Color = SwitchNeonRed,
    val rightNeon: Color = SwitchNeonBlue,
    val frameA: Color = DarkOutline,
    val frameB: Color = DarkMuted,
    val surfaceHigh: Color = DarkSurfaceHigh,
    val mutedText: Color = DarkMuted,
    val isLight: Boolean = false
)

val LocalConsoleAccents = staticCompositionLocalOf { ConsoleAccents() }

private val ConsoleShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MyApplicationTheme(
    themeId: String = "theme_dark",
    skinId: String = "skin_neon",
    frameId: String = "frame_basic",
    content: @Composable () -> Unit
) {
    val (skinLeft, skinRight) = GameConfig.buttonSkinColors(skinId)
    val (frameA, frameB) = GameConfig.frameColors(frameId)

    val (colorScheme, accents) = when (themeId) {
        "theme_light" -> lightColorScheme(
            primary = skinLeft,
            secondary = skinRight,
            tertiary = SwitchGold,
            background = LightBg,
            surface = LightSurface,
            surfaceVariant = LightSurfaceHigh,
            outline = LightOutline,
            onPrimary = Color.White,
            onSecondary = Color(0xFF06202B),
            onBackground = LightOnSurface,
            onSurface = LightOnSurface,
            onSurfaceVariant = LightMuted
        ) to ConsoleAccents(
            leftNeon = skinLeft,
            rightNeon = skinRight,
            frameA = frameA,
            frameB = frameB,
            surfaceHigh = LightSurfaceHigh,
            mutedText = LightMuted,
            isLight = true
        )

        "theme_slate" -> darkColorScheme(
            primary = skinLeft,
            secondary = skinRight,
            tertiary = SwitchGold,
            background = SlateBg,
            surface = SlateSurface,
            surfaceVariant = SlateSurfaceHigh,
            outline = SlateOutline,
            onPrimary = Color.White,
            onSecondary = Color(0xFF071B24),
            onBackground = SlateOnSurface,
            onSurface = SlateOnSurface,
            onSurfaceVariant = SlateMuted
        ) to ConsoleAccents(
            leftNeon = skinLeft,
            rightNeon = skinRight,
            frameA = frameA,
            frameB = frameB,
            surfaceHigh = SlateSurfaceHigh,
            mutedText = SlateMuted,
            isLight = false
        )

        else -> darkColorScheme(
            primary = skinLeft,
            secondary = skinRight,
            tertiary = SwitchGold,
            background = DarkBg,
            surface = DarkSurface,
            surfaceVariant = DarkSurfaceHigh,
            outline = DarkOutline,
            onPrimary = Color.White,
            onSecondary = Color(0xFF071B24),
            onBackground = DarkOnSurface,
            onSurface = DarkOnSurface,
            onSurfaceVariant = DarkMuted
        ) to ConsoleAccents(
            leftNeon = skinLeft,
            rightNeon = skinRight,
            frameA = frameA,
            frameB = frameB,
            surfaceHigh = DarkSurfaceHigh,
            mutedText = DarkMuted,
            isLight = false
        )
    }

    CompositionLocalProvider(LocalConsoleAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ConsoleShapes,
            content = content
        )
    }
}
