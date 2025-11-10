package com.example.umc_9th.flo_clone

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "SongTable")
data class Song (
    var title: String = "",
    var singer: String = "",
    var second: Int = 0,
    var playTime: Int = 0,
    var isPlaying: Boolean = false,
    var music: String = "",
    var coverImg: Int? = null,
    var isLike: Boolean = false,
    var lyrics1: String = "",
    var lyrics2: String = ""
){
    @PrimaryKey(autoGenerate = true) var id: Int = 0
}
