package com.casttv.database

import androidx.room.*
import com.casttv.modle.WebHistoryModel

@Dao
interface WebHistoryDAO {
    @Query("SELECT DISTINCT * FROM Table_Web_History ORDER BY id DESC")
    fun getHistoryData(): MutableList<WebHistoryModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHistoryModel(webHistoryModel: WebHistoryModel)

    @Delete
    fun deleteHistoryModel(webHistoryModel: WebHistoryModel)

    @Query("DELETE FROM Table_Web_History")
    fun deleteTableHistoryModel()

    @Query("SELECT * FROM Table_Web_History ORDER BY id DESC LIMIT :limit")
    fun getLastTwoData(limit: Int): MutableList<WebHistoryModel>

    @Query("SELECT COUNT(*) FROM Table_Web_History")
    fun getAllData(): Int

}