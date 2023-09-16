package com.casttv.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.casttv.modle.RecentModel

@Dao
interface RecentDAO {
    @Query("SELECT * FROM Table_Recent WHERE DATE_RECENT =:date ORDER BY id DESC")
    fun getRecentData(date : String): MutableList<RecentModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertRecentModel(recentModel: RecentModel)

    @Query("DELETE FROM Table_Recent WHERE ID =:id")
    fun deleteRecentModel(id : Int)

    @Query("DELETE FROM Table_Recent")
    fun deleteAllRecentModel()
}