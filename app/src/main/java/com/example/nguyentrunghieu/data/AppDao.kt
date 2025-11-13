package com.example.nguyentrunghieu.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Các hàm cho Lớp ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun themLop(lop: Lop)

    @Update
    suspend fun suaLop(lop: Lop)

    @Delete
    suspend fun xoaLop(lop: Lop)

    @Query("SELECT * FROM lop_table ORDER BY tenLop ASC")
    fun layTatCaLop(): Flow<List<Lop>> // Dùng Flow

    // --- Các hàm cho Sinh Viên ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun themSinhVien(sv: SinhVien)

    @Update
    suspend fun suaSinhVien(sv: SinhVien)

    @Delete
    suspend fun xoaSinhVien(sv: SinhVien)

    // Lấy tất cả sinh viên của một lớp cụ thể
    @Query("SELECT * FROM sinhvien_table WHERE maLopHoc = :maLop ORDER BY hoTen ASC")
    fun laySinhVienTuLop(maLop: String): Flow<List<SinhVien>> // Dùng Flow
}