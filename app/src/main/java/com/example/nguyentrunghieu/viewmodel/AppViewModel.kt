package com.example.nguyentrunghieu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nguyentrunghieu.data.AppDao
import com.example.nguyentrunghieu.data.Lop
import com.example.nguyentrunghieu.data.SinhVien
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// Lớp ViewModel chính, nhận DAO làm tham số
class AppViewModel(private val dao: AppDao) : ViewModel() {

    // Lấy tất cả các lớp dưới dạng Flow (tự động cập nhật)
    val tatCaLop: Flow<List<Lop>> = dao.layTatCaLop()

    /**
     * Lấy danh sách sinh viên của một lớp cụ thể.
     * Trả về Flow để tự động cập nhật khi có thay đổi.
     */
    fun laySinhVienTuLop(maLop: String): Flow<List<SinhVien>> {
        return dao.laySinhVienTuLop(maLop)
    }

    // --- Các hàm CRUD cho Lớp (Chạy trên Coroutine) ---
    fun themLop(lop: Lop) = viewModelScope.launch {
        dao.themLop(lop)
    }

    fun suaLop(lop: Lop) = viewModelScope.launch {
        dao.suaLop(lop)
    }

    fun xoaLop(lop: Lop) = viewModelScope.launch {
        dao.xoaLop(lop)
    }

    // --- Các hàm CRUD cho Sinh Viên (Chạy trên Coroutine) ---
    fun themSinhVien(sv: SinhVien) = viewModelScope.launch {
        dao.themSinhVien(sv)
    }

    fun suaSinhVien(sv: SinhVien) = viewModelScope.launch {
        dao.suaSinhVien(sv)
    }

    fun xoaSinhVien(sv: SinhVien) = viewModelScope.launch {
        dao.xoaSinhVien(sv)
    }
}

/**
 * Lớp "Nhà máy" (Factory) này rất quan trọng.
 * Nó cho Android biết cách tạo ra AppViewModel,
 * vì AppViewModel của chúng ta cần một tham số (AppDao)
 * mà Android không tự biết cách cung cấp.
 */
class AppViewModelFactory(private val dao: AppDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Kiểm tra xem lớp được yêu cầu có phải là AppViewModel không
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(dao) as T // Tạo và trả về AppViewModel
        }
        // Nếu không đúng, báo lỗi
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}