package com.casttv.modle

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Parcelize
data class FolderModel(
    var folderName: String,
    var folderPath: MutableList<TypeModel>,
    var type: String
) : Parcelable


@Parcelize
@Entity(tableName = "Table_Folder_PlayList")
data class FolderPlaylistModel(
    @PrimaryKey(autoGenerate = true)
    var id: Int,
    @ColumnInfo(name = "NAME_PLAYLIST")
    var namePlaylist: String,
    @ColumnInfo(name = "DATE_CREATED")
    var dateCreated: String
) : Parcelable {
    @Ignore constructor(namePlaylist: String, dateCreated: String) : this(
        0,
        namePlaylist = namePlaylist,
        dateCreated = dateCreated
    )
}


@Parcelize
@Entity(tableName = "Table_Type_PlayList")
data class TypeModel(
    @PrimaryKey(autoGenerate = true) var id: Int,
    @ColumnInfo(name = "PATH") var path: String,
    @ColumnInfo(name = "IMAGE") var image: String,
    @ColumnInfo(name = "NAME") var name: String,
    @ColumnInfo(name = "SIZE") var size: String,
    @ColumnInfo(name = "DURATION") var duration: String,
    @ColumnInfo(name = "DATA_TYPE") var dataType: String,
    @ColumnInfo(name = "DATE_CREATED") var dateCreated: String,
    @ColumnInfo(name = "FOLDER_PLAYLIST") var folderPlaylist: String,
    @Ignore var isSelect: Boolean,
    @Ignore var dateModified: Long,
    @Ignore var isDefaultFile: Boolean = false
) : Parcelable {
    @Ignore  constructor(
        id: Int,
        path: String,
        image: String,
        name: String,
        size: String,
        duration: String,
        dataType: String,
        dateCreated: String,
        folderPlaylist: String
    ) : this(id, path, image, name, size, duration, dataType, dateCreated, folderPlaylist, false, 0)

    constructor() : this(0, "", "", "", "", "", "", "", "", false, 0) {}

    constructor(path: String) : this(0, path, "", "", "", "", "", "", "", false, 0) {}

    constructor(path: String,
                name: String,
                size: String,
                duration: String,
                dateModified: Long) :
            this(0, path, "", name, size, duration, "", "", "", false, dateModified) {}
}

