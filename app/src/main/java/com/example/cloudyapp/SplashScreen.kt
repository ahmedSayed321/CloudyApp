package com.example.cloudyapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.cloudyapp.ui.theme.CloudyAppTheme

@Composable
fun SplashScreen(name: String, modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier.fillMaxHeight().fillMaxWidth()
    ){

    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    CloudyAppTheme {
        SplashScreen("Android")
    }
}