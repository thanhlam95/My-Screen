package com.apero.common.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
class SizeEntity(
    @PrimaryKey
    val id: String,
    var width: Float = 0f,
    var height: Float = 0f
)