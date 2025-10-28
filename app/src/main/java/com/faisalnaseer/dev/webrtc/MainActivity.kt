package com.faisalnaseer.dev.webrtc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.faisalnaseer.dev.webrtc.navigation.WebRTCAppNavigation
import com.faisalnaseer.dev.webrtc.theme.WebRTCDemoAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WebRTCDemoAppTheme {
                WebRTCAppNavigation()
            }
        }
    }
}