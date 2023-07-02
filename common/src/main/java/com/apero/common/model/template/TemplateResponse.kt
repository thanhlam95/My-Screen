package com.apero.common.model.template

import android.util.Log

data class TemplateResponse(
    val categories: List<CategoryTemplateResponse>,
    val templates: List<ItemTemplateResponse>
) {
    private val TAG: String = "TemplateResponse"

    fun loadCateAndTemplate(): List<CategoryTemplateResponse> {
        val categoryFull = categories
        categoryFull.forEach { cate ->
            cate.templates = arrayListOf()
            cate.templateIds.forEach { templateId ->
                templates.forEach { template ->
                    if (templateId == template.ID) {
                        cate.templates!!.add(template)
                    }
                }
            }
        }
        return categoryFull
    }

    fun searchTemplate(keyword: String): ArrayList<ItemTemplateResponse> {
        val templateSearch: ArrayList<ItemTemplateResponse> = arrayListOf()
        templates.forEach {
            if (it.name.lowercase().contains(keyword.lowercase())) {
                templateSearch.add(it)
            }
        }
        Log.d(TAG, "searchTemplate:$keyword  result:${templateSearch.size}")
        return templateSearch
    }
}