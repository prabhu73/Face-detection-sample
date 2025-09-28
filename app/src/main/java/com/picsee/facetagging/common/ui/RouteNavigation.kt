package com.picsee.facetagging.common.ui

sealed class NavigationScreen(val route: String) {
    data object Splash : NavigationScreen("splash_screen")
    data object Permission: NavigationScreen("permission_screen")
    data object GalleryPhotos: NavigationScreen("gallery_screen")
}