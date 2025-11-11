package com.example.flo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "User")
data class User(
    var email: String,
    var password: String,
    var name: String
) {
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
}