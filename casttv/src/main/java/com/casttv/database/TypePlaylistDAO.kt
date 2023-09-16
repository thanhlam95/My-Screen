package com.casttv.database

import androidx.room.*
import com.casttv.modle.TypeModel

@Dao
interface TypePlaylistDAO {
    @Query("SELECT * FROM Table_Type_PlayList ORDER BY id DESC")
    fun getTypePlaylist(): MutableList<TypeModel>

    @Query("SELECT COUNT(*) FROM Table_Type_PlayList WHERE PATH =:path AND FOLDER_PLAYLIST=:folderName")
    fun getPlaylistByNameFolder(path: String, folderName: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTypePlaylist(typeModel: TypeModel)

    @Query("SELECT * FROM Table_Type_PlayList Where FOLDER_PLAYLIST =:folderName")
    fun getTypePlaylistWithFolder(folderName: String): MutableList<TypeModel>

    @Delete
    fun deleteItem(model: TypeModel)

    @Query("UPDATE Table_Type_PlayList SET FOLDER_PLAYLIST = :titleNew WHERE FOLDER_PLAYLIST = :titleOld")
    fun renameTypePlaylist(titleNew: String, titleOld: String)

}