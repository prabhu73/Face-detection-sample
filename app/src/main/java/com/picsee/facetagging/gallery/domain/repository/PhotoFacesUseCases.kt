package com.picsee.facetagging.gallery.domain.repository

import com.picsee.facetagging.gallery.domain.models.Photo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPhotoUseCase @Inject constructor(private val repository: PhotoFacesRepository) {
    operator fun invoke(): Flow<List<Photo>> {
        return repository.getPhotos()
    }
}

class UpdatePhotoUseCase @Inject constructor(private val repository: PhotoFacesRepository) {
    suspend operator fun invoke(photoUri: String, faceIndex: Int, tag: String) {
        repository.updatePhotoTag(photoUri, faceIndex, tag)
    }
}

class ScanGalleryPhotos @Inject constructor(private val repository: PhotoFacesRepository) {
    suspend operator fun invoke() {
        repository.scanAndProcessImages()
    }
}