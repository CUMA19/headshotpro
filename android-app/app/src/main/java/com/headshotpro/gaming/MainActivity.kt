package com.headshotpro.gaming

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.headshotpro.gaming.ui.HeadshotProApp
import com.headshotpro.gaming.ui.theme.HeadshotProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val detectedDevice = "${Build.MANUFACTURER} ${Build.MODEL}"
        setContent {
            HeadshotProTheme {
                HeadshotProApp(detectedDeviceName = detectedDevice)
            }
        }
    }
}
