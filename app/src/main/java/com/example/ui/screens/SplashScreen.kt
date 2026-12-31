package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PythonTwoSnakesLogo
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgMain
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted
import kotlinx.coroutines.delay

/**
 * Animated ~3.2s splash screen on a flat solid #102638 background.
 * Sequence:
 * 1. Python two-snakes logo pops in
 * 2. PyQuest letters reveal one by one
 * 3. Tagline "Learn. Debug. Level Up." fades in
 * 4. Three blinking dots animate
 * 5. Smooth transition to Home/Onboarding (no loading progress bar)
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0f) }
    val word = "PyQuest"
    val letterAlphas = remember { List(word.length) { Animatable(0f) } }
    val taglineAlpha = remember { Animatable(0f) }
    val dotsVisibleAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "dotsPulse")
    val dot1 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(480, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "d1",
    )
    val dot2 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(480, delayMillis = 160, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "d2",
    )
    val dot3 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(480, delayMillis = 320, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "d3",
    )

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        )
        delay(80)
        letterAlphas.forEach { anim ->
            anim.animateTo(1f, tween(95))
            delay(50)
        }
        taglineAlpha.animateTo(1f, tween(450))
        dotsVisibleAlpha.animateTo(1f, tween(250))
        delay(1150)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PyBgMain),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PythonTwoSnakesLogo(
                modifier = Modifier
                    .size(132.dp)
                    .scale(logoScale.value),
            )
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                word.forEachIndexed { i, ch ->
                    Text(
                        text = ch.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (i < 2) PyAmber else PyTextMain,
                        ),
                        modifier = Modifier.alpha(letterAlphas[i].value),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Learn. Debug. Level Up.",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = PyTextMuted,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                ),
                modifier = Modifier.alpha(taglineAlpha.value),
            )
            Spacer(Modifier.height(34.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.alpha(dotsVisibleAlpha.value),
            ) {
                Box(Modifier.size(10.dp).alpha(dot1).clip(CircleShape).background(PyAmber))
                Box(Modifier.size(10.dp).alpha(dot2).clip(CircleShape).background(PyAmber))
                Box(Modifier.size(10.dp).alpha(dot3).clip(CircleShape).background(PyAmber))
            }
        }
    }
}
