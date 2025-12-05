package com.example.laboratorio16.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.laboratorio16.ui.screens.AddEditProductScreen
import com.example.laboratorio16.ui.screens.LoginScreen
import com.example.laboratorio16.ui.screens.ProductListScreen
import com.example.laboratorio16.ui.screens.RegisterScreen
import com.example.laboratorio16.ui.viewmodel.AuthViewModel
import com.example.laboratorio16.ui.viewmodel.ProductoViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val productoViewModel: ProductoViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToProductList = {
                    navController.navigate("productList") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable("register") {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onNavigateToProductList = {
                    navController.navigate("productList") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable("productList") {
            ProductListScreen(
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToAddEdit = { productoId ->
                    if (productoId != null) {
                        navController.navigate("addEditProduct/$productoId")
                    } else {
                        navController.navigate("addEditProduct/new")
                    }
                },
                authViewModel = authViewModel,
                productoViewModel = productoViewModel
            )
        }

        composable(
            route = "addEditProduct/{productoId}",
            arguments = listOf(navArgument("productoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productoId = backStackEntry.arguments?.getString("productoId")
            val finalId = if (productoId == "new") null else productoId

            AddEditProductScreen(
                productoId = finalId,
                onNavigateBack = { navController.popBackStack() },
                productoViewModel = productoViewModel
            )
        }
    }
}