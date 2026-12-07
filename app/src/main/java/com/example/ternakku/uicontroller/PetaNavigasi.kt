package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.EditHewanScreen
import com.example.ternakku.view.EntryHewanScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen

@Composable
fun TernakkuApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

// Kembali satu layar, tapi tidak pernah mengosongkan tumpukan layar
private fun NavHostController.kembaliAman() {
    if (previousBackStackEntry != null) popBackStack()
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        // ---------- LOGIN ----------
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSukses = {
                    navController.navigate(DestinasiHome.route) {
                        // Hapus Login dari tumpukan, supaya tombol Back tidak kembali ke Login
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onKeRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        // ---------- REGISTER ----------
        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSukses = { navController.kembaliAman() },
                onKeLogin = { navController.kembaliAman() }
            )
        }

        // ---------- HOME ----------
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                onDetailClick = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        // Bersihkan semua layar, lalu buka Login
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        // ---------- TAMBAH ----------
        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = { navController.kembaliAman() }
            )
        }

        // ---------- DETAIL ----------
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailHewanScreen(
                navigateToEditItem = { id ->
                    navController.navigate("${DestinasiEdit.route}/$id")
                },
                navigateBack = { navController.kembaliAman() }
            )
        }

        // ---------- EDIT ----------
        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditHewanScreen(
                navigateBack = { navController.kembaliAman() },
                onNavigateUp = { navController.kembaliAman() }
            )
        }
    }
}