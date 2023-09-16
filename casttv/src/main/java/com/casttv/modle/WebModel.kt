package com.casttv.modle

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize


@Parcelize
data class WebModel(
    var id: String,
    var image: String,
    var name: String,
    var link: String,
    var size: String,
    var type: String
) : Parcelable

@Parcelize
@Entity(tableName = "Table_Web_History")
data class WebHistoryModel(
    @PrimaryKey(autoGenerate = true) var id: Int,
    @ColumnInfo(name = "IMAGE") var image: String,
    @ColumnInfo(name = "NAME") var name: String,
    @ColumnInfo(name = "LINK") var link: String,
    @ColumnInfo(name = "DATE") var date: String,
) : Parcelable


@Parcelize
@Entity(tableName = "Table_Bookmarks")
data class BookmarksModel(
    @PrimaryKey(autoGenerate = true) var id: Int,
    @ColumnInfo(name = "IMAGE") var image: String,
    @ColumnInfo(name = "NAME") var name: String,
    @ColumnInfo(name = "LINK") var link: String,
    @ColumnInfo(name = "DATE") var date: String,
) : Parcelable

@Parcelize
data class VideoWebModel(
    var size: String,
    var type: String,
    var link: String,
    var name: String,
    var page: String? = null,
    var website: String? = null,
    var image: String? = null,
    var format: String? = null,
    var chunked: Boolean = false,
    var checked: Boolean = false,
    var expanded: Boolean = false,
    var audio: Boolean = false
) : Parcelable

