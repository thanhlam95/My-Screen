package com.apero.common.model.tool

data class TransitionResponse(
    val categories: MutableList<ContentCategory>,
    val transitions: MutableList<TransitionContentModel>
)