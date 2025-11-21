package com.example.flo

import android.content.Context

class SongSharedPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("song_prefs", Context.MODE_PRIVATE)

    fun saveSongId(songId: Int) {
        prefs.edit().putInt("song_id", songId).apply()
    }

    fun getSavedSongId(): Int {
        return prefs.getInt("song_id", 0)
    }
}