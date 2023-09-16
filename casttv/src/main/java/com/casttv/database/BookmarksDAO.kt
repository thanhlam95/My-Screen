package com.casttv.database

import androidx.room.*
import com.casttv.modle.BookmarksModel

@Dao
interface BookmarksDAO {
    @Query("SELECT * FROM Table_Bookmarks ORDER BY id DESC")
    fun getBookmarksData(): MutableList<BookmarksModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBookmarksModel(bookmarksModel: BookmarksModel)

    @Update
    fun updateBookmarksModel(bookmarksModel: BookmarksModel)

    @Delete
    fun deleteBookmarksModel(bookmarksModel: BookmarksModel)
}