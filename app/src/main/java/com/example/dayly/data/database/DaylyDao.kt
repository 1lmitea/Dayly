package com.example.dayly.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface DaylyDao {
    // --- USER ---
    @Insert
    suspend fun insertUser(user: User)

    // REVISI LOGIN: Cek apakah inputUser cocok dengan email ATAU username
    @Query("SELECT * FROM user_table WHERE (email = :inputUser OR username = :inputUser) AND password = :password")
    suspend fun getUser(inputUser: String, password: String): User?

    // Cek User by Email (untuk validasi saat register agar tidak duplikat, opsional tapi bagus)
    @Query("SELECT * FROM user_table WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    // Cek User by Username (untuk validasi register)
    @Query("SELECT * FROM user_table WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    // Update Profil
    @Query("UPDATE user_table SET nama = :namaBaru, password = :passwordBaru, nik = :nikBaru, jabatan = :jabatanBaru WHERE email = :emailKunci")
    suspend fun updateUserProfile(emailKunci: String, namaBaru: String, passwordBaru: String, nikBaru: String, jabatanBaru: String)

    // --- PRESENSI ---
    @Insert
    suspend fun insertPresensi(presensi: Presensi)

    @Query("SELECT * FROM presensi_table WHERE userEmail = :email ORDER BY id DESC")
    suspend fun getPresensiByUser(email: String): List<Presensi>

    @Delete
    suspend fun deletePresensi(presensi: Presensi)

    // --- KINERJA ---
    @Insert
    suspend fun insertKinerja(kinerja: Kinerja)

    @Query("SELECT * FROM kinerja_table WHERE userEmail = :email ORDER BY id DESC")
    suspend fun getKinerjaByUser(email: String): List<Kinerja>

    @Delete
    suspend fun deleteKinerja(kinerja: Kinerja)

    // TAMBAHAN BARU: UPDATE DATA
    @androidx.room.Update
    suspend fun updateKinerja(kinerja: Kinerja)
}