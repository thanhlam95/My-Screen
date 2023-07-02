package com.apero.common.entities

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
data class AudioEntity(
    @PrimaryKey var id: String,
    var pathOrigin: String = "",
    var name: String = "",
    var timeLineStart: Long = 0,
    var timeLineDuration: Long = 0,
    var originDuration: Long = 0,
    var leftTrim: Long = 0,
    var rightTrim: Long = 0,
    var layerIndex: Int = 0,
    var volume: Float = 0f,
    var projectId: String = "",
    var needTemplateSource: Boolean = false,
)