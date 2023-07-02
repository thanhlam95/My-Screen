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
data class EffectEntity(
    @PrimaryKey var id: String,
    var name: String = "",
    var start: Double = 0.0,
    var duration: Double = 0.0,
    var icon: String = "",
    var layerIndex: Int = 0,
    var programKey: Long = 0,
    var projectId: String = "",
    var effectType: Int,
    var gifFileSource: String
)