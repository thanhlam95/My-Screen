package com.casttv.database

import androidx.room.*
import com.casttv.modle.FolderPlaylistModel

@Dao
interface FolderPlaylistDAO {
    @Query("SELECT * FROM Table_Folder_PlayList ORDER BY id DESC")
    fun getFolderPlaylist(): MutableList<FolderPlaylistModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertFolderPlaylist(folderPlaylistModel: FolderPlaylistModel)

    @Query("UPDATE Table_Folder_PlayList SET NAME_PLAYLIST = :title WHERE id = :id")
    fun renamePlaylist(title: String, id: Int): Int

    @Delete
    fun deleteItemPlaylist(model: FolderPlaylistModel)

}