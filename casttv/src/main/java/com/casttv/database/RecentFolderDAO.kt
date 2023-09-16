package com.casttv.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.casttv.modle.RecentFolderModel

@Dao
interface RecentFolderDAO {
    @Query("SELECT DISTINCT DATE_RECENT FROM Table_Recent_Folder ORDER BY ID DESC")
    fun getRecentFolderData(): MutableList<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertRecentFolderModel(recentFolderModel: RecentFolderModel)

    @Query("DELETE FROM Table_Recent_Folder")
    fun deleteAllRecentFolderModel()

    @Query("DELETE FROM Table_Recent_Folder WHERE DATE_RECENT =:date")
    fun deleteRecentFolderModel(date : String)
}