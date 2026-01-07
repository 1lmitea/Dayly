package com.example.dayly.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "presensi_table")
data class Presensi(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String,
    val tanggal: String,
    val status: String,    // "Hadir", "Sakit", dll
    val jam: String
)