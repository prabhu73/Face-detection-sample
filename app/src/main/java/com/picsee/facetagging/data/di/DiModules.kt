package com.picsee.facetagging.data.di

import android.content.Context
import androidx.room.Room
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.picsee.facetagging.gallery.data.local.PhotoFacesDao
import com.picsee.facetagging.gallery.data.local.PhotoFacesDb
import com.picsee.facetagging.gallery.domain.repository.PhotoFacesRepository
import com.picsee.facetagging.gallery.domain.repository.PhotoFacesRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDb(@ApplicationContext context: Context): PhotoFacesDb {
        return Room.databaseBuilder(
                context,
            PhotoFacesDb::class.java,
            "photo_face_tagging"
            )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun providePhotoDao(photoFacesDb: PhotoFacesDb) = photoFacesDb.photoFacesDao()

    @Provides
    @Singleton
    fun provideFaceDetectorOptions(): FaceDetectorOptions {
        return FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .build()
    }

    @Provides
    @Singleton
    fun provideFaceDetector(options: FaceDetectorOptions): FaceDetector {
        return FaceDetection.getClient(options)
    }

    @Provides
    @Singleton
    fun providePhotoRepository(
        @ApplicationContext context: Context,
        photoDao: PhotoFacesDao,
        faceDetector: FaceDetector
    ): PhotoFacesRepository {
        return PhotoFacesRepositoryImpl(context, photoDao, faceDetector)
    }
}