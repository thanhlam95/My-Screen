package com.apero.common.model

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class IntListConverter {
    @TypeConverter
    fun fromString(json: String): MutableList<Int> {
        return Gson().fromJson(json, object : TypeToken<MutableList<Int>>() {}.type)
    }

    @TypeConverter
    fun fromListInt(listInt: MutableList<Int>): String {
        return Gson().toJson(listInt, object : TypeToken<MutableList<Int>>() {}.type)
    }
}