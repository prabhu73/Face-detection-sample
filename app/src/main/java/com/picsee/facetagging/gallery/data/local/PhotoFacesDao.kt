package com.picsee.facetagging.gallery.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoFacesDao {

    @Query("SELECT * FROM photo_face ORDER BY uri DESC")
    fun getPhotos(): Flow<List<PhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoEntity)

    @Query("SELECT * FROM photo_face WHERE uri = :uri")
    suspend fun getPhotoByUri(uri: String): PhotoEntity?

    @Query("SELECT uri FROM photo_face")
    suspend fun getAllPhotoUris(): List<String>
}