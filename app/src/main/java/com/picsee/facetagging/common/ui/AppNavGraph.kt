package com.picsee.facetagging.common.ui

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.picsee.facetagging.gallery.presentation.ui.GalleryScreen
import com.picsee.facetagging.permission.PermissionScreen
import com.picsee.facetagging.splash.SplashScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavigationScreen.Splash.route
    ) {
        composable(NavigationScreen.Splash.route) {
            SplashScreen(onAnimationFinished = { dest ->
                navController.navigate(dest) {
                    popUpTo(NavigationScreen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(NavigationScreen.Permission.route) {
            PermissionScreen(onPermissionGranted = {
                navController.navigate(NavigationScreen.GalleryPhotos.route) {
                    popUpTo(NavigationScreen.Permission.route) { inclusive = true }
                }
            })
        }
        composable(NavigationScreen.GalleryPhotos.route) {
            GalleryScreen(
                viewModel =  hiltViewModel()
            )
        }
    }
}