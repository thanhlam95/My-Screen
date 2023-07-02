package com.apero.common.model.tool

data class EffectResponse(
    val categories: MutableList<ContentCategory>,
    val effects: MutableList<EffectContentModel>
)