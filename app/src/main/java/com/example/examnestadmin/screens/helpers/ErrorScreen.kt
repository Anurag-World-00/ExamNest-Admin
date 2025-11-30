package com.example.examnestadmin.screens.helpers

import android.app.Activity
import androidx.activity.compose.LocalActivity
import com.example.examnestadmin.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.examnestadmin.common.mapFirestoreErrorToUserMessage

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun ErrorScreen(onClick: () -> Unit, errorMessage: String) {
    val config = LocalConfiguration.current
    val screenHeight = config.screenHeightDp.dp
    val screenWidth = config.screenWidthDp.dp

    val activity = LocalActivity.current

    val windowSize = calculateWindowSizeClass(activity as Activity)

    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.Compact

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1EDE8)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painterResource(R.drawable.nointernet), contentDescription = null,

            modifier = Modifier
                .fillMaxWidth()
                .height(screenHeight * 0.45f)

        )

        Spacer(Modifier.height(10.dp))
        Text(
            mapFirestoreErrorToUserMessage(errorMessage),
            fontSize = if (isCompact) 20.sp else 22.sp
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                onClick()
            },
            modifier = Modifier
                .width(screenWidth * 0.35f)
                .height(if (isCompact) screenHeight * 0.07f else screenHeight * 0.15f),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black
            )

        ) {
            Text("Retry", color = Color.White)
        }

    }

}