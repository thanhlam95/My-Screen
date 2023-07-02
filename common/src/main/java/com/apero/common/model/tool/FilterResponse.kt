package com.apero.common.model.tool

data class FilterResponse(
    val categories: MutableList<ContentCategory>,
    val filters: MutableList<FilterContentModel>
)