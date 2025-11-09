package com.example.flo

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.flo.model.Album
import com.example.flo.model.SongDao

@Database(entities = [Song::class, Album::class], version = 2)
abstract class SongDatabase : RoomDatabase() {

    abstract fun songDao(): SongDao
    abstract fun albumDao(): AlbumDao

    companion object {
        private var INSTANCE: SongDatabase? = null

        fun getInstance(context: Context): SongDatabase {
            if (INSTANCE == null) {
                synchronized(SongDatabase::class) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        SongDatabase::class.java,
                        "song-database"
                    ).allowMainThreadQueries()
                        .fallbackToDestructiveMigration()
                        .build()
                }
            }
            return INSTANCE!!
        }
    }
}