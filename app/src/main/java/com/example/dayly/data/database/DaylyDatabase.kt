package com.example.dayly.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Pastikan version = 3 karena struktur tabel berubah
@Database(entities = [User::class, Presensi::class, Kinerja::class], version = 3, exportSchema = false)
abstract class DaylyDatabase : RoomDatabase() {

    abstract fun daylyDao(): DaylyDao

    companion object {
        @Volatile
        private var INSTANCE: DaylyDatabase? = null

        fun getDatabase(context: Context): DaylyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DaylyDatabase::class.java,
                    "dayly_database"
                )
                    .fallbackToDestructiveMigration() // Hapus DB lama jika struktur berubah
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}