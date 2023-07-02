package com.apero.common.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
class ImageEntity(
    @PrimaryKey
    val id: String,
    var image: String = "",
    var timeStart: Double = 0.0,
    var duration: Double = 0.0,
    var frameId: String = "",
    var type: Int = 0,
    var pathOrigin: String = "",
    var projectId: String = ""
)