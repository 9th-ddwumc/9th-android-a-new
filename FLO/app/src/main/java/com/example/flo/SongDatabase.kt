package com.example.flo

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.flo.model.Album
import com.example.flo.model.User
import com.example.flo.model.SongDao
import com.example.flo.model.UserDao

@Database(entities = [Song::class, Album::class, User::class], version = 3)
abstract class SongDatabase : RoomDatabase() {

    abstract fun songDao(): SongDao
    abstract fun albumDao(): AlbumDao
    abstract fun userDao(): UserDao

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