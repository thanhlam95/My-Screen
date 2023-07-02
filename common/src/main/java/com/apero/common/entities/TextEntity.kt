package com.apero.common.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [ForeignKey(
        entity = ProjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.CASCADE,
    )]
)
class TextEntity(
    @PrimaryKey var id: String,
    var content: String = "",
    var timeStart: Double = 0.0,
    var duration: Double = 0.0,
    var textColor: String = "",
    var textFont: String = "",
    var layerIndex: Int = 0,
    var textAlign: Int = 0,
    var projectId: String = "",
    @Embedded var frameEntity: FrameEntity = FrameEntity(),
)