package com.example.nguyentrunghieu.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nguyentrunghieu.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AppViewModel) {
    // 1. Tạo NavController để quản lý việc chuyển màn hình
    val navController = rememberNavController()

    // 2. Các biến State để điều khiển Navigation Drawer (Menu)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope() // Dùng để mở/đóng drawer

    // 3. Lấy thông tin màn hình hiện tại để biết nên "highlight" mục nào trong menu
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 4. Layout Drawer chính
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            // Nội dung bên trong menu
            ModalDrawerSheet {
                // Mục "Quản lý Lớp"
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "QL Lớp") },
                    label = { Text("Quản lý Lớp") },
                    // Sẽ được "chọn" (highlight) nếu màn hình hiện tại là LopScreen
                    selected = currentRoute == Screen.Lop.route,
                    onClick = {
                        scope.launch { drawerState.close() } // Đóng menu
                        // Chuyển đến LopScreen, popUpTo(0) để xóa hết backstack
                        navController.navigate(Screen.Lop.route) { popUpTo(0) }
                    }
                )

                // Mục "Quản lý Sinh viên" (Ví dụ)
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "QL Sinh Viên") },
                    label = { Text("Quản lý Sinh viên") },
                    selected = currentRoute?.startsWith("sinhvien_screen") ?: false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        // Hiện tại, chúng ta chỉ quay về màn hình Lớp
                        // vì màn hình SV cần biết mã lớp nào
                        navController.navigate(Screen.Lop.route) { popUpTo(0) }
                    }
                )
                // (Bạn có thể thêm các mục menu khác ở đây)
            }
        }
    ) {
        // 5. Nội dung chính của ứng dụng (nằm bên phải menu)
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Quản lý Sinh viên",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    // Nút icon menu (3 gạch)
                    navigationIcon = {
                        IconButton(onClick = {
                            // Khi nhấn, mở menu
                            scope.launch { drawerState.open() }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Mở Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { paddingValues ->
            // 6. Hiển thị nội dung màn hình (LopScreen hoặc SinhVienScreen)
            //    AppNavHost sẽ quyết định màn hình nào được hiển thị
            Surface(modifier = Modifier.padding(paddingValues)) {
                AppNavHost(navController = navController, viewModel = viewModel)
            }
        }
    }
}