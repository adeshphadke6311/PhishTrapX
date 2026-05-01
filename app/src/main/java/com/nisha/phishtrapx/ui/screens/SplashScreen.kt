package com.nisha.phishtrapx.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nisha.phishtrapx.ui.navigation.Screen
import com.nisha.phishtrapx.ui.theme.NeonCyan
import com.nisha.phishtrapx.ui.theme.DeepBlack
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.scale

@Composable
fun SplashScreen(navController: NavController) {

    // Animation scale state
    val scale = remember { Animatable(0.1f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1200,
                easing = OvershootInterpolatorEasing(3f)
            )
        )
        delay(2500)   // wait then navigate
        navController.navigate(Screen.Login.route) {
            popUpTo(Screen.Login.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = "PHISHTRAP-X",
            fontSize = 46.sp,
            fontWeight = FontWeight.ExtraBold,
            color = NeonCyan,
            modifier = Modifier.scale(scale.value)
        )
    }
}

fun OvershootInterpolatorEasing(tension: Float) = Easing { fraction ->
    val overshoot = tension
    val value = (fraction - 1.0f)
    value * value * ((overshoot + 1) * value + overshoot) + 1.0f
}