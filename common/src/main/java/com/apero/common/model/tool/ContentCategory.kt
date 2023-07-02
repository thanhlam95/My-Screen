package com.apero.common.model.tool

data class ContentCategory(val categoryID: Long, val categoryName: String) {
    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other.javaClass != this.javaClass) return false
        return (other as ContentCategory).categoryID == this.categoryID
    }

    override fun hashCode(): Int {
        return categoryID.hashCode()
    }
}