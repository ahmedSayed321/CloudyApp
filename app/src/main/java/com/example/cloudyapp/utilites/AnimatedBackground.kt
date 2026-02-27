package com.example.cloudyapp.utilites


import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private data class SettingSection(
    val iconRes: Int,
    val title: String,
    val options: List<String>,
    val selectedIndex: Int
)



@Composable
fun AnimatedBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {

    val infiniteTransition = rememberInfiniteTransition(label = "bgTransition")

    val animatedOffset by infiniteTransition.animateFloat(
        initialValue   = 0f,
        targetValue    = 1000f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(4000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgOffset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2E1371),
                        Color(0xFF1F0A4E),
                        Color(0xFF3D7B8C)
                    ),
                    start = Offset(animatedOffset, 0f),
                    end   = Offset(animatedOffset + 800f, 1200f)
                )
            )
    ) {
        content()
    }
}
