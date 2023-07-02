package com.apero.common.model.tool

data class EffectContentModel(
    val categoryID: Long,
    val categoryName: String,
    val id: Long,
    val title: String,
    val thumbnail: String,
    var fileSource: String?,
    val type: Int,
    val index: Int
) {
    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other.javaClass != this.javaClass) return false
        return (other as EffectContentModel).id == this.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    companion object {
        const val TYPE_EFFECT_GLSL = 0
        const val TYPE_EFFECT_APNG = 1
        const val TYPE_EFFECT_GIF = 2
    }
}