package com.example.nguyentrunghieu.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nguyentrunghieu.viewmodel.AppViewModel

/**
 * Định nghĩa tất cả các "route" (đường dẫn) đến các màn hình.
 * Dùng 'sealed class' giúp chúng ta quản lý các route một cách an toàn.
 */
sealed class Screen(val route: String) {
    // 1. Màn hình danh sách Lớp
    object Lop : Screen("lop_screen")

    // 2. Màn hình danh sách Sinh viên
    //    Nó cần một tham số là "maLop" để biết cần hiển thị sinh viên của lớp nào.
    object SinhVien : Screen("sinhvien_screen/{maLop}") {
        // Hàm trợ giúp để tạo route động (ví dụ: "sinhvien_screen/10A1")
        fun createRoute(maLop: String) = "sinhvien_screen/$maLop"
    }
}

/**
 * Đây là Composable chính quản lý việc điều hướng (NavHost).
 * Nó giống như một "FragmentContainerView" trong thế giới XML.
 * Nó sẽ quyết định màn hình Composable nào được hiển thị
 * dựa trên route hiện tại trong 'navController'.
 */
@Composable
fun AppNavHost(
    navController: NavHostController, // Bộ điều khiển điều hướng, được truyền từ MainScreen
    viewModel: AppViewModel           // ViewModel, được truyền xuống các màn hình con
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Lop.route // Màn hình bắt đầu khi mở app
    ) {
        // --- Định nghĩa Màn hình 1: Danh sách Lớp ---
        composable(route = Screen.Lop.route) {
            LopScreen(
                viewModel = viewModel,
                onLopClick = { lop ->
                    // Khi người dùng nhấn vào một lớp,
                    // gọi hàm 'navigate' để chuyển màn hình
                    navController.navigate(Screen.SinhVien.createRoute(lop.maLop))
                }
            )
        }

        // --- Định nghĩa Màn hình 2: Danh sách Sinh viên ---
        composable(
            route = Screen.SinhVien.route, // Route có chứa tham số {maLop}
            arguments = listOf(navArgument("maLop") { // Khai báo tham số
                type = NavType.StringType
            })
        ) { backStackEntry ->
            // Lấy tham số "maLop" từ route
            val maLop = backStackEntry.arguments?.getString("maLop")

            // Chỉ hiển thị màn hình nếu maLop không bị null
            if (maLop != null) {
                SinhVienScreen(
                    viewModel = viewModel,
                    maLop = maLop,
                    onBack = {
                        // Khi nhấn nút back trên TopAppBar (của SinhVienScreen)
                        navController.popBackStack()
                    }
                )
            } else {
                // Xử lý trường hợp lỗi (ví dụ: quay lại)
                navController.popBackStack()
            }
        }

        // (Bạn có thể thêm các màn hình khác ở đây, ví dụ: AddEditStudentScreen...)
    }
}