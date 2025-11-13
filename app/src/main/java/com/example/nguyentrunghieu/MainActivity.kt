package com.example.nguyentrunghieu // Đảm bảo đúng package gốc của bạn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.nguyentrunghieu.data.AppDatabase
import com.example.nguyentrunghieu.ui.MainScreen
import com.example.nguyentrunghieu.ui.theme.NguyenTrungHieuTheme // (Tên theme của bạn)
import com.example.nguyentrunghieu.viewmodel.AppViewModel
import com.example.nguyentrunghieu.viewmodel.AppViewModelFactory

class MainActivity : ComponentActivity() {

    // 1. Khởi tạo Database (chỉ một lần)
    private val database by lazy { AppDatabase.getDatabase(this) }

    // 2. Khởi tạo ViewModel bằng Factory
    //    Chúng ta dùng 'by viewModels' để ViewModel tự động
    //    sống sót qua các thay đổi cấu hình (như xoay màn hình)
    private val viewModel: AppViewModel by viewModels {
        AppViewModelFactory(database.appDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 3. Thiết lập giao diện bằng Jetpack Compose
        setContent {
            // (NguyenTrungHieuTheme là tên theme mặc định
            //  khi bạn tạo dự án, nó nằm trong package ui.theme)
            NguyenTrungHieuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 4. Gọi màn hình chính và truyền ViewModel vào
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}