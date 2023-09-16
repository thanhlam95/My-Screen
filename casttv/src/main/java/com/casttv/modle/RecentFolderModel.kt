package com.casttv.modle

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Parcelize
@Entity(tableName = "Table_Recent_Folder")
data class RecentFolderModel(
    @PrimaryKey(autoGenerate = true) var id: Int,
    @ColumnInfo(name = "DATE_RECENT") var dateRecent: String,
) : Parcelable {
    @Ignore constructor(dateRecent: String) : this(0, dateRecent)
}

@Parcelize
@Entity(tableName = "Table_Recent")
data class RecentModel(
    @PrimaryKey(autoGenerate = true) var id: Int,
    @ColumnInfo(name = "PATH") var path: String,
    @ColumnInfo(name = "IMAGE") var image: String,
    @ColumnInfo(name = "NAME") var name: String,
    @ColumnInfo(name = "SIZE") var size: String,
    @ColumnInfo(name = "DURATION") var duration: String,
    @ColumnInfo(name = "DATA_TYPE") var dataType: String,
    @ColumnInfo(name = "DATE_CREATED") var dateCreated: String,
    @ColumnInfo(name = "DATE_RECENT") var dateRecent: String,
    var isSelect: Boolean
) : Parcelable {
    @Ignore constructor(
        id: Int,
        path: String,
        image: String,
        name: String,
        size: String,
        duration: String,
        dataType: String,
        dateCreated: String,
        dateRecent: String
    ) : this(id, path, image, name, size, duration, dataType, dateCreated, dateRecent, false)

    @Ignore constructor() : this(0, "", "", "", "", "", "", "", "", false)
}

