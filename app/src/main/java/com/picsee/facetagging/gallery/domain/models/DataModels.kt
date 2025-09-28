package com.picsee.facetagging.gallery.domain.models

import android.graphics.Rect

// Domain model for a photo
data class Photo(
    val uri: String,
    val face: Face
)

// Domain model for face data
data class Face(
    val id: Int,
    val box: Rect,
    val tagName: String? = null
)