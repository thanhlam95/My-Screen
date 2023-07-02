package com.apero.common.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ProjectEntity(
    @PrimaryKey
    var id: String,
    var name: String = "",
    var create: Long, //format date : "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    var updated: Long,
    var thumbnailData: String = "",
    var videoPreview: String = "",
    @Embedded var timelineEntity: TimelineEntity
)