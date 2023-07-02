package com.apero.common.model.tool

data class TransitionContentModel(
    val categoryID: Long, val categoryName: String, val id: Long, val title: String, val gif: String
) {
    override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other.javaClass != this.javaClass) return false
        return (other as TransitionContentModel).id == this.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}