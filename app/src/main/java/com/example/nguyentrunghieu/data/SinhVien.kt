package com.example.nguyentrunghieu.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "sinhvien_table",
    // Tạo khóa ngoại để liên kết với bảng 'lop_table'
    foreignKeys = [
        ForeignKey(
            entity = Lop::class,
            parentColumns = ["maLop"],
            childColumns = ["maLopHoc"],
            onDelete = ForeignKey.CASCADE // Nếu xóa 1 lớp, tất cả SV trong lớp đó cũng bị xóa
        )
    ]
)
data class SinhVien(
    @PrimaryKey val maSV: String,
    val hoTen: String,
    val tuoi: Int,
    val maLopHoc: String // Cột này liên kết với 'maLop' của bảng Lop
)