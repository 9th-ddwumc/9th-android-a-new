package com.example.umc_9th.flo_clone

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "AlbumTable")
data class Album(
    @PrimaryKey(autoGenerate = false) var id: Int = 0,
    var title: String? = "",
    var singer: String? = "",
    var composer: String? = "",
    var info: String? = "",
    var coverImg: Int? = null
)
