package com.example.cloudyapp.presentation.view.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.cloudyapp.R
import com.example.cloudyapp.ui.theme.CloudyAppTheme
import com.example.cloudyapp.ui.theme.DarkYellow
import com.example.cloudyapp.ui.theme.Poppins
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(modifier: Modifier = Modifier,onNavigateToHome: () -> Unit = {}) {

    LaunchedEffect (Unit){
        delay(3000)
        onNavigateToHome()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF262B74),
                        Color(0xFF2C4F62)
                    )
                )
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        val composition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.tornado)
        )

        val progress by animateLottieCompositionAsState(
            composition = composition,
            iterations = LottieConstants.IterateForever
        )

        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(250.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.cloudy),
            fontSize = 55.sp,
            fontFamily = Poppins,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Text(
            text = stringResource(R.string.foreCasts),
            fontSize = 55.sp,
            fontFamily = Poppins,
            fontWeight = FontWeight.ExtraLight,
            color = DarkYellow
        )
    }
}


@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    CloudyAppTheme {
        SplashScreen()
    }
}