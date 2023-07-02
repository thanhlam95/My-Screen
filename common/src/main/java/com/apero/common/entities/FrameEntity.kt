package com.apero.common.entities

data class FrameEntity(
    var originX: Float = 0f, //left
    var originY: Float = 0f, //top
    var width: Float = 0f,
    var height: Float = 0f,
    var rotate: Float = 0f,
    var opacity: Float = 0f,
    var scale: Float = 0f,
    var translationX: Float = 0f,
    var translationY: Float = 0f,
)