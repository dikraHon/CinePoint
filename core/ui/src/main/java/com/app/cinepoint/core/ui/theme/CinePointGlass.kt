package com.app.cinepoint.core.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.hazeSource

val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

object CinePointGlass {
    // Rich ruby-obsidian tints: less transparent, deep dark crimson with zero grey washout
    val cardTint = Color(0x5C140407)
    val barTint = Color(0x80110306)
    val fallbackCardColor = Color(0xCC180609)
    val fallbackBarColor = Color(0xDE110306)

    // Smooth continuous diagonal gradient (no harsh horizontal seam)
    val cardBackground = Brush.linearGradient(
        0.0f to Color(0x99260A0F),
        0.5f to Color(0x78140508),
        1.0f to Color(0x9E0B0204),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    val cardBorder = Brush.linearGradient(
        0.0f to Color.White.copy(alpha = 0.42f),
        0.25f to CrimsonPrimary.copy(alpha = 0.34f),
        0.6f to Color.White.copy(alpha = 0.10f),
        1.0f to CrimsonPrimary.copy(alpha = 0.32f),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    val cardPressedBorder = Brush.linearGradient(
        0.0f to Color.White.copy(alpha = 0.65f),
        0.4f to CrimsonPrimary.copy(alpha = 0.80f),
        1.0f to Color.White.copy(alpha = 0.22f),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    // Subtle crimson-dark smoked sheen for bars
    val barSheen = Brush.verticalGradient(
        colors = listOf(
            CrimsonPrimary.copy(alpha = 0.05f),
            Color.Transparent,
            Color(0x40080203),
        ),
    )

    val barHighlightLine = Brush.horizontalGradient(
        0.0f to Color.Transparent,
        0.18f to CrimsonPrimary.copy(alpha = 0.30f),
        0.5f to Color.White.copy(alpha = 0.30f),
        0.82f to CrimsonPrimary.copy(alpha = 0.30f),
        1.0f to Color.Transparent,
    )

    val topBarShadowScrim = Brush.verticalGradient(
        colors = listOf(
            Color(0x73060102),
            Color.Transparent,
        ),
    )

    val bottomBarShadowScrim = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color(0x80060102),
        ),
    )

    val posterBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.45f),
            CrimsonPrimary.copy(alpha = 0.22f),
            Color.Black.copy(alpha = 0.40f),
        ),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    val barGlassStyle: GlassStyle = GlassStyle.regular.then {
        tint(barTint)
        contrast(0.18f)
        whitePoint(-0.08f)
        chromaMultiplier(1.50f)
        ambientResponse(0.01f)
        specularIntensity(0.24f)
        edgeShadow(Color(0x40000000))
        edgeOutline(Color.Transparent, 0.dp)
        rimHighlight(0f, 0.dp, 0f)
    }
}

fun isHazeGlassSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun Modifier.safeHazeSource(
    state: HazeState,
    zIndex: Float = 0f,
): Modifier {
    return if (isHazeGlassSupported()) {
        this.hazeSource(state = state, zIndex = zIndex)
    } else {
        this
    }
}

@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.safeHazeGlass(
    state: HazeState? = LocalHazeState.current,
    baseStyle: GlassStyle = GlassStyle.clear,
    shape: RoundedCornerShape? = null,
    tintColor: Color = CinePointGlass.cardTint,
    interactionSource: InteractionSource? = null,
    fallbackColor: Color = CinePointGlass.fallbackCardColor,
    removeBuiltInEdges: Boolean = false,
): Modifier {
    return if (state != null && isHazeGlassSupported()) {
        val style = remember(baseStyle, shape, tintColor, removeBuiltInEdges) {
            baseStyle.then {
                shape?.let { shape(it) }
                tint(tintColor)
                if (removeBuiltInEdges) {
                    edgeOutline(Color.Transparent, 0.dp)
                    rimHighlight(0f, 0.dp, 0f)
                }
            }
        }
        this.hazeGlass(
            input = HazeInput.Sources(state),
            style = style,
            interactionSource = interactionSource,
        )
    } else {
        if (shape != null) {
            this.background(color = fallbackColor, shape = shape)
        } else {
            this.background(color = fallbackColor)
        }
    }
}

@Composable
fun Modifier.glassBarStyle(
    hazeState: HazeState? = LocalHazeState.current,
): Modifier {
    return this
        .safeHazeGlass(
            state = hazeState,
            baseStyle = CinePointGlass.barGlassStyle,
            tintColor = CinePointGlass.barTint,
            fallbackColor = CinePointGlass.fallbackBarColor,
            removeBuiltInEdges = true,
        )
        .background(brush = CinePointGlass.barSheen)
}

@Composable
fun Modifier.glassCardStyle(
    shape: RoundedCornerShape = RoundedCornerShape(18.dp),
    borderWidth: Dp = 1.25.dp,
    isPressed: Boolean = false,
    interactionSource: InteractionSource? = null,
    hazeState: HazeState? = LocalHazeState.current,
): Modifier {
    val cardBaseStyle = remember(isPressed) {
        GlassStyle.clear.then {
            contrast(0.22f)
            whitePoint(-0.06f)
            chromaMultiplier(1.40f)
            ambientResponse(0.02f)
            specularIntensity(if (isPressed) 0.65f else 0.45f)
            edgeShadow(Color(0x59000000))
        }
    }
    val borderBrush = if (isPressed) {
        CinePointGlass.cardPressedBorder
    } else {
        CinePointGlass.cardBorder
    }

    return this
        .safeHazeGlass(
            state = hazeState,
            baseStyle = cardBaseStyle,
            shape = shape,
            tintColor = CinePointGlass.cardTint,
            interactionSource = interactionSource,
            fallbackColor = CinePointGlass.fallbackCardColor,
            removeBuiltInEdges = true,
        )
        .background(brush = CinePointGlass.cardBackground, shape = shape)
        .border(
            width = borderWidth,
            brush = borderBrush,
            shape = shape,
        )
}
