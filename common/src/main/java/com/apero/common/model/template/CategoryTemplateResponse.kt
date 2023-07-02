package com.apero.common.model.template

data class CategoryTemplateResponse(
    var id: Int,
    var name: String,
    var templateIds: List<String>,
    var templates: ArrayList<ItemTemplateResponse>?
)