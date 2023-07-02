package com.apero.common.model.audio

data class MusicResponse(
    val categories: MutableList<RemoteAudioCategory>,
    val musics: MutableList<RemoteAudioModel>
)
