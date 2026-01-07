package com.example.dayly.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,       // Nama Lengkap
    val username: String,
    val email: String,
    val password: String,
    val nik: String,
    val jabatan: String
)