package com.apero.common

import com.apero.common.entities.*

fun MutableList<EffectEntity>.getItemById(id: String): EffectEntity? {
    return this.find { it.id == id }
}

fun MutableList<FilterEntity>.getItemById(id: String): FilterEntity? {
    return this.find { it.id == id }
}

fun MutableList<AssetEntity>.getItemById(id: String): AssetEntity? {
    return this.find { it.id == id }
}

fun MutableList<AudioEntity>.getItemById(id: String): AudioEntity? {
    return this.find { it.id == id }
}

fun MutableList<TextEntity>.getItemById(id: String): TextEntity? {
    return this.find { it.id == id }
}

