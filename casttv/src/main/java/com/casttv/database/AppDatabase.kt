package com.casttv.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.casttv.modle.*

@Database(
    entities = [
        FolderPlaylistModel::class,
        TypeModel::class,
        RecentFolderModel::class,
        RecentModel::class,
        WebHistoryModel::class,
        BookmarksModel::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun folderPlaylistDao(): FolderPlaylistDAO
    abstract fun typePlaylistDao(): TypePlaylistDAO
    abstract fun recentFolderDAO(): RecentFolderDAO
    abstract fun recentDAO(): RecentDAO
    abstract fun webHistoryDAO(): WebHistoryDAO
    abstract fun bookmarksDAO(): BookmarksDAO

    companion object {
        private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase? {
            if (INSTANCE == null) {
                synchronized(AppDatabase::class) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "AppDatabase"
                    )
                        .allowMainThreadQueries()
                        .build()
                }
            }
            return INSTANCE
        }
    }
}