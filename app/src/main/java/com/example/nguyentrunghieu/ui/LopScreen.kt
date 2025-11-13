package com.example.nguyentrunghieu.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nguyentrunghieu.data.Lop
import com.example.nguyentrunghieu.viewmodel.AppViewModel
@OptIn(ExperimentalMaterial3Api::class) // Cần thiết cho Scaffold và TextField
@Composable
fun LopScreen(
    viewModel: AppViewModel,
    onLopClick: (Lop) -> Unit // Hàm callback để chuyển màn hình khi nhấn vào 1 lớp
) {
    // 1. Lắng nghe (observe) danh sách lớp từ ViewModel
    //    collectAsStateWithLifecycle sẽ tự động cập nhật khi dữ liệu thay đổi
    val lopList by viewModel.tatCaLop.collectAsStateWithLifecycle(initialValue = emptyList())

    // 2. Các biến trạng thái (state) để điều khiển Dialog
    var showAddDialog by remember { mutableStateOf(false) }
    var lopToEdit by remember { mutableStateOf<Lop?>(null) } // null = Thêm mới, ngược lại = Sửa

    // 3. Layout chính dùng Scaffold (cung cấp vị trí cho FAB)
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                lopToEdit = null // Đảm bảo là chế độ Thêm mới
                showAddDialog = true // Mở dialog
            }) {
                Icon(Icons.Default.Add, contentDescription = "Thêm Lớp")
            }
        }
    ) { paddingValues ->

        // 4. Danh sách dùng LazyColumn (hiệu suất cao)
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues) // Áp dụng padding từ Scaffold
                .fillMaxSize()
        ) {
            // Dùng hàm items để lặp qua danh sách lopList
            items(lopList) { lop ->
                LopItem( // Gọi Composable cho mỗi mục
                    lop = lop,
                    onItemClick = { onLopClick(lop) }, // Nhấn để xem Sinh viên
                    onEditClick = {
                        lopToEdit = lop // Đặt lớp cần sửa
                        showAddDialog = true // Mở dialog ở chế độ Sửa
                    },
                    onDeleteClick = { viewModel.xoaLop(lop) } // Gọi hàm xóa từ ViewModel
                )
                Divider() // Thêm đường kẻ phân cách
            }
        }

        // 5. Hiển thị Dialog nếu showAddDialog = true
        if (showAddDialog) {
            AddEditLopDialog(
                lop = lopToEdit, // Truyền lớp cần sửa (hoặc null)
                onDismiss = { showAddDialog = false }, // Khi nhấn ra ngoài hoặc Hủy
                onSave = { maLop, tenLop ->
                    if (lopToEdit == null) {
                        // Thêm mới
                        viewModel.themLop(Lop(maLop, tenLop))
                    } else {
                        // Cập nhật (Sửa)
                        viewModel.suaLop(Lop(maLop, tenLop))
                    }
                    showAddDialog = false // Đóng dialog sau khi lưu
                }
            )
        }
    }
}

/**
 * Composable cho một mục (item) Lớp trong danh sách.
 */
@Composable
fun LopItem(
    lop: Lop,
    onItemClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() } // Cho phép nhấn vào cả hàng
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Tên lớp, chiếm phần lớn không gian
        Text(text = "[${lop.maLop}] ${lop.tenLop}", modifier = Modifier.weight(1f))

        // Nút Sửa
        IconButton(onClick = onEditClick) {
            Icon(Icons.Default.Edit, contentDescription = "Sửa Lớp")
        }

        // Nút Xóa
        IconButton(onClick = onDeleteClick) {
            Icon(Icons.Default.Delete, contentDescription = "Xóa Lớp")
        }
    }
}

/**
 * Composable cho Dialog (hộp thoại) Thêm hoặc Sửa Lớp.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditLopDialog(
    lop: Lop?, // null = Thêm mới, không null = Sửa
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    // Các biến state để lưu trữ input của người dùng
    var maLop by remember { mutableStateOf(lop?.maLop ?: "") }
    var tenLop by remember { mutableStateOf(lop?.tenLop ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lop == null) "Thêm Lớp Mới" else "Sửa Lớp") },
        text = {
            // Nội dung của Dialog
            Column {
                // Ô nhập Mã Lớp
                TextField(
                    value = maLop,
                    onValueChange = { maLop = it },
                    label = { Text("Mã Lớp") },
                    readOnly = (lop != null), // Không cho sửa Mã Lớp khi đang Sửa
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Ô nhập Tên Lớp
                TextField(
                    value = tenLop,
                    onValueChange = { tenLop = it },
                    label = { Text("Tên Lớp") },
                    singleLine = true
                )
            }
        },
        // Nút xác nhận (Lưu)
        confirmButton = {
            Button(
                onClick = { onSave(maLop, tenLop) },
                // Chỉ cho phép Lưu khi cả 2 ô đều không rỗng
                enabled = maLop.isNotBlank() && tenLop.isNotBlank()
            ) {
                Text("Lưu")
            }
        },
        // Nút Hủy
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}