package com.example.nguyentrunghieu.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lop_table")
data class Lop(
    @PrimaryKey val maLop: String,
    val tenLop: String
)