package com.picsee.facetagging.gallery.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picsee.facetagging.gallery.domain.repository.GetPhotoUseCase
import com.picsee.facetagging.gallery.domain.repository.ScanGalleryPhotos
import com.picsee.facetagging.gallery.domain.repository.UpdatePhotoUseCase
import com.picsee.facetagging.gallery.domain.models.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PhotoFacesUiState {
    data object Loading : PhotoFacesUiState
    data class Success(val photos: List<Photo>) : PhotoFacesUiState
    data object Empty : PhotoFacesUiState
}

@HiltViewModel
class PhotoFacesViewModel @Inject constructor(
    getPhotosUseCase: GetPhotoUseCase,
    private val scanGalleryPhotos: ScanGalleryPhotos,
    private val updatePhotoUseCase: UpdatePhotoUseCase
) : ViewModel() {

    private val _isScanning = MutableStateFlow(false)

    // This is the primary fix for the synchronization issue.
    // We combine the photos flow with the scanning state to create a single, reliable UI state.
    // The UI will now react automatically as photos are added to the database.
    val uiState: StateFlow<PhotoFacesUiState> = combine(
        getPhotosUseCase(), _isScanning
    ) { photos, scanning ->
        when {
            // If we have photos, always show them.
            photos.isNotEmpty() -> PhotoFacesUiState.Success(photos)
            // If there are no photos but we are scanning, show the loading state.
            scanning -> PhotoFacesUiState.Loading
            // If there are no photos and we are not scanning, show the empty state.
            else -> PhotoFacesUiState.Empty
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PhotoFacesUiState.Loading // Start in loading state
    )

    fun onPermissionGranted() {
        viewModelScope.launch {
            if (_isScanning.value) return@launch
            _isScanning.value = true
            scanGalleryPhotos()
            _isScanning.value = false
        }
    }

    fun onTagSubmitted(photoUri: String, faceId: Int, tagName: String) {
        viewModelScope.launch {
            updatePhotoUseCase(photoUri, faceId, tagName)
        }
    }
}