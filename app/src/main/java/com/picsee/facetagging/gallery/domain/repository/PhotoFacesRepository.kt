package com.picsee.facetagging.gallery.domain.repository

import com.picsee.facetagging.gallery.domain.models.Photo
import kotlinx.coroutines.flow.Flow

interface PhotoFacesRepository {
    fun getPhotos(): Flow<List<Photo>>
    suspend fun scanAndProcessImages()
    suspend fun updatePhotoTag(photoUri: String, faceIndex: Int, tag: String)
}