package com.faisalnaseer.dev.webrtc.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.faisalnaseer.dev.webrtc.screens.HomeScreen
import com.faisalnaseer.dev.webrtc.screens.PermissionScreen
import com.faisalnaseer.dev.webrtc.screens.VideoCallScreen
import timber.log.Timber


@Composable
fun WebRTCAppNavigation() {
    CompositionLocalProvider(
        LocalNavController provides rememberNavController()
    ) {
        SetupNavigation()
    }

}

@Composable
fun SetupNavigation() {
    val navController = LocalNavController.current
    val context = LocalContext.current

    val isCameraPermissionGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    NavHost(
        navController = navController,
        startDestination = if (isCameraPermissionGranted) "Home" else "Permission"
    ) {
        composable("Home") {
            HomeScreen(navigateToCallScreen = { roomId ->
                navController.navigate("videoCallScreen/${roomId}")
            })
        }
        composable("Permission") {
            PermissionScreen(
                navigateToHomeScreen = {
                    navController.navigate("Home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                })
        }
        composable("videoCallScreen/{roomIdString}") { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomIdString", "")
            if (roomId.isNullOrEmpty()) {
                Timber.e("Room ID Not Available!!!")
                return@composable
            }
            VideoCallScreen(
                roomId,
                onNavigateBack = {
                    navController.popBackStack()
                })
        }
    }

}

val LocalNavController =
    compositionLocalOf<NavHostController> { error("No LocalNavController Provided!") }