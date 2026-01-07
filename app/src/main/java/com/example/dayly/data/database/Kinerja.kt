package com.example.dayly.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kinerja_table")
data class Kinerja(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userEmail: String,
    val tanggal: String,
    val kegiatan: String,
    val dokumen: String, // Menyimpan nama file/path
    val progres: String  // Menyimpan persentase (misal "50%")
)