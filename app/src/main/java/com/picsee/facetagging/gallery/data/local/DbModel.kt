package com.picsee.facetagging.gallery.data.local

import android.graphics.Rect
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.picsee.facetagging.gallery.domain.models.Face
import com.picsee.facetagging.gallery.domain.models.Photo

@Entity(tableName = "photo_face")
data class PhotoEntity(
    @PrimaryKey val uri: String,
    val facesJson: String
)

data class FaceEntity(
    val id: Int,
    val box: Rect,
    val tagName: String? = null
)

// --- Mappers ---

fun PhotoEntity.toDomain(): Photo {
    val faceEntityType = object : TypeToken<FaceEntity>() {}.type
    val faceEntity: FaceEntity = Gson().fromJson(facesJson, faceEntityType)
    return Photo(
        uri = this.uri,
        face = faceEntity.toDomain()
    )
}

fun FaceEntity.toDomain(): Face {
    return Face(
        id = this.id,
        box = this.box,
        tagName = this.tagName
    )
}

fun Photo.toEntity(): PhotoEntity {
    return PhotoEntity(
        uri = this.uri,
        facesJson = Gson().toJson(this.face.toEntity())
    )
}

fun Face.toEntity(): FaceEntity {
    return FaceEntity(
        id = this.id,
        box = this.box,
        tagName = this.tagName
    )
}

// --- Type Converters for Room ---

class Converters {
    @TypeConverter
    fun fromString(value: String): List<FaceEntity> {
        val listType = object : TypeToken<List<FaceEntity>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromList(list: List<FaceEntity>): String {
        return Gson().toJson(list)
    }
}