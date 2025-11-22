package com.example.flo.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "AlbumTable")
data class Album(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    val title: String,
    val singer: String,
    val coverImg: Int,
    var isLike: Boolean = false
) : Serializable