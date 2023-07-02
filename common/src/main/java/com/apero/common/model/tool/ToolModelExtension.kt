package com.apero.common.model.tool

fun MutableList<TransitionContentModel>.indexOfItem(id: Long): Int {
    return this.indexOf(TransitionContentModel(0, "", id, "", ""))
}
