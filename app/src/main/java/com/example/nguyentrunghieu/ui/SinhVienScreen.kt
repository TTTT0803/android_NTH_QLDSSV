package com.example.nguyentrunghieu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nguyentrunghieu.data.SinhVien
import com.example.nguyentrunghieu.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SinhVienScreen(
    viewModel: AppViewModel,
    maLop: String, // Mã lớp được truyền từ Navigation
    onBack: () -> Unit // Hàm callback để quay lại màn hình Lớp
) {
    // 1. Lấy danh sách Sinh viên chỉ của lớp này
    val svList by viewModel.laySinhVienTuLop(maLop).collectAsStateWithLifecycle(emptyList())

    // 2. Các biến trạng thái (state) cho Dialog
    var showAddDialog by remember { mutableStateOf(false) }
    var studentToEdit by remember { mutableStateOf<SinhVien?>(null) } // null = Thêm, ngược lại = Sửa

    // 3. Layout Scaffold
    Scaffold(
        topBar = {
            // Thanh tiêu đề riêng của màn hình này
            TopAppBar(
                title = { Text("DS Sinh viên (Lớp $maLop)") },
                // Nút quay lại (sử dụng hàm onBack từ Navigation)
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                studentToEdit = null // Chế độ Thêm mới
                showAddDialog = true // Mở dialog
            }) {
                Icon(Icons.Default.Add, contentDescription = "Thêm Sinh viên")
            }
        }
    ) { paddingValues ->

        // 4. Danh sách Sinh viên
        LazyColumn(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            items(svList) { sv ->
                SinhVienItem(
                    sv = sv,
                    onEditClick = {
                        studentToEdit = sv // Chuyển sang chế độ Sửa
                        showAddDialog = true
                    },
                    onDeleteClick = { viewModel.xoaSinhVien(sv) }
                )
                Divider()
            }
        }

        // 5. Hiển thị Dialog Thêm/Sửa Sinh viên
        if (showAddDialog) {
            AddEditSinhVienDialog(
                sinhVien = studentToEdit,
                maLop = maLop, // Truyền mã lớp vào Dialog
                onDismiss = { showAddDialog = false },
                onSave = { maSV, hoTen, tuoi ->
                    // Tạo đối tượng SinhVien mới
                    val sv = SinhVien(maSV, hoTen, tuoi, maLop)

                    if (studentToEdit == null) {
                        viewModel.themSinhVien(sv) // Thêm mới
                    } else {
                        viewModel.suaSinhVien(sv) // Cập nhật (Sửa)
                    }
                    showAddDialog = false
                }
            )
        }
    }
}

/**
 * Composable cho một mục (item) Sinh viên trong danh sách.
 */
@Composable
fun SinhVienItem(
    sv: SinhVien,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cột hiển thị thông tin
        Column(modifier = Modifier.weight(1f)) {
            Text(text = sv.hoTen, style = MaterialTheme.typography.titleMedium)
            Text(text = "Mã SV: ${sv.maSV} - Tuổi: ${sv.tuoi}", style = MaterialTheme.typography.bodySmall)
        }
        // Nút Sửa
        IconButton(onClick = onEditClick) {
            Icon(Icons.Default.Edit, contentDescription = "Sửa")
        }
        // Nút Xóa
        IconButton(onClick = onDeleteClick) {
            Icon(Icons.Default.Delete, contentDescription = "Xóa")
        }
    }
}

/**
 * Composable cho Dialog (hộp thoại) Thêm hoặc Sửa Sinh viên.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSinhVienDialog(
    sinhVien: SinhVien?, // null = Thêm, không null = Sửa
    maLop: String,     // Cần biết Mã Lớp để tạo sinh viên mới
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit // Trả về (maSV, hoTen, tuoi)
) {
    var maSV by remember { mutableStateOf(sinhVien?.maSV ?: "") }
    var hoTen by remember { mutableStateOf(sinhVien?.hoTen ?: "") }
    var tuoi by remember { mutableStateOf(sinhVien?.tuoi?.toString() ?: "") } // Lưu tuổi dạng String

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (sinhVien == null) "Thêm Sinh viên" else "Sửa Sinh viên") },
        text = {
            Column {
                // Ô nhập Mã SV
                TextField(
                    value = maSV,
                    onValueChange = { maSV = it },
                    label = { Text("Mã Sinh viên") },
                    readOnly = (sinhVien != null), // Không cho sửa Mã SV khi Sửa
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Ô nhập Họ tên
                TextField(
                    value = hoTen,
                    onValueChange = { hoTen = it },
                    label = { Text("Họ tên") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Ô nhập Tuổi
                TextField(
                    value = tuoi,
                    onValueChange = { tuoi = it },
                    label = { Text("Tuổi") },
                    // Chỉ cho phép nhập số
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tuoiInt = tuoi.toIntOrNull() // Chuyển tuổi từ String sang Int
                    if (tuoiInt != null) {
                        onSave(maSV, hoTen, tuoiInt) // Gọi hàm lưu
                    }
                },
                // Chỉ cho phép lưu khi các ô không rỗng và tuổi là một số
                enabled = maSV.isNotBlank() && hoTen.isNotBlank() && tuoi.toIntOrNull() != null
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Hủy") }
        }
    )
}