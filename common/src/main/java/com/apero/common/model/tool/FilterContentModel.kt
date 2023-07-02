package com.apero.common.model.tool

data class FilterContentModel(
    val categoryID: Long,
    val categoryName: String,
    val id: Long,
    val title: String,
    val thumbnail: String,
    val type: Long,
    val fileSource: String,
    val index: Int
) {
    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other.javaClass != this.javaClass) return false
        return (other as FilterContentModel).id == this.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}