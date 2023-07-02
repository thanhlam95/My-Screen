package com.apero.common.model.audio

data class RemoteAudioModel(
    val categoryName: String,
    val categoryId: Long,
    val id: Long,
    val title: String,
    val artist: String,
    val audioSource: String,
    val thumbnail: String,
    val duration: Long
)