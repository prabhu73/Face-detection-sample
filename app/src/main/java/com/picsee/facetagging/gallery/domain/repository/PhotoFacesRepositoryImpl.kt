package com.picsee.facetagging.gallery.domain.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetector
import com.picsee.facetagging.gallery.domain.models.Face
import com.picsee.facetagging.gallery.domain.models.Photo
import com.picsee.facetagging.gallery.data.local.PhotoFacesDao
import com.picsee.facetagging.gallery.data.local.toDomain
import com.picsee.facetagging.gallery.data.local.toEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoFacesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val photoDao: PhotoFacesDao,
    private val faceDetector: FaceDetector
) : PhotoFacesRepository {

    override fun getPhotos(): Flow<List<Photo>> {
        return photoDao.getPhotos().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun scanAndProcessImages() {
        withContext(Dispatchers.IO) {
            val processedUris = photoDao.getAllPhotoUris().toSet()
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }

            val projection = arrayOf(MediaStore.Images.Media._ID)
            val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val contentUri: Uri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    val uriString = contentUri.toString()

                    if (uriString !in processedUris) {
                        try {
                            val faces = detectFaces(contentUri)[0]
                            photoDao.insertPhoto(Photo(uriString, faces).toEntity())
                        } catch (e: Exception) {
                            println("Failed to process image $uriString: ${e.message}")
                        }
                    }
                }
            }
        }
    }

    override suspend fun updatePhotoTag(photoUri: String, faceIndex: Int, tag: String) {
        withContext(Dispatchers.IO) {
            val photoEntity = photoDao.getPhotoByUri(photoUri) ?: return@withContext
            val photo = photoEntity.toDomain()

            val updatedFace = photo.face
            val updatedPhoto = photo.copy(face = updatedFace)
            photoDao.insertPhoto(updatedPhoto.toEntity())
        }
    }

    private suspend fun detectFaces(uri: Uri): List<Face> {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val faces = faceDetector.process(image).await()
            faces.mapIndexed { index, mlKitFace ->
                Face(
                    id = index,
                    box = mlKitFace.boundingBox,
                    tagName = null
                )
            }
        } catch (e: Exception) {
            println("Face detection failed for uri $uri: ${e.message}")
            emptyList()
        }
    }
}