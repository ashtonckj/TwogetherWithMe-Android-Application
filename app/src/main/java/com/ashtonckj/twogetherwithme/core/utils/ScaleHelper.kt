package com.ashtonckj.twogetherwithme.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val BASE_WIDTH = 411f //360f
private const val BASE_HEIGHT = 891f //640f
private const val MIN_SCALE = 0.8f
private const val MAX_SCALE = 1.3f

@Composable
fun getSp(baseSize: Float): TextUnit {
    val config = LocalConfiguration.current
    val widthScale = config.screenWidthDp / BASE_WIDTH
    val constrainedScale = widthScale.coerceIn(MIN_SCALE, MAX_SCALE)
    val textScale = constrainedScale * 0.95f
    return (baseSize * textScale).sp
}

@Composable
fun getDp(baseSize: Float): Dp {
    val config = LocalConfiguration.current
    val widthScale = config.screenWidthDp / BASE_WIDTH
    val heightScale = config.screenHeightDp / BASE_HEIGHT
    val scale = minOf(widthScale, heightScale)
    val constrainedScale = scale.coerceIn(MIN_SCALE, MAX_SCALE)
    return (baseSize * constrainedScale).dp
}