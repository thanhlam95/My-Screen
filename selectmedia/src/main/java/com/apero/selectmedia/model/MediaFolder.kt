package com.apero.selectmedia.model

data class MediaFolder(
    val id: String,
    val name: String,
    val medias: MutableList<StorageMedia>
)