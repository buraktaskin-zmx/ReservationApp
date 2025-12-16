package com.example.reservationsystem.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.reservationsystem.ui.screens.*
import com.example.reservationsystem.viewmodel.MainViewModel

@Composable
fun NavigationGraph(
    navController: NavHostController,
    viewModel: MainViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // Login ekranı
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // Register ekranı
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Home ekranı (sefer listesi)
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onTripSelected = { tripId ->
                    navController.navigate(Screen.SeatSelection.createRoute(tripId))
                },
                onNavigateToReservations = {
                    navController.navigate(Screen.MyReservations.route)
                },
                onNavigateToAdmin = {
                    navController.navigate(Screen.AdminPanel.route)
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // Koltuk seçim ekranı
        composable(
            route = Screen.SeatSelection.route,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: ""
            SeatSelectionScreen(
                viewModel = viewModel,
                tripId = tripId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onReservationSuccess = {
                    navController.navigate(Screen.MyReservations.route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        // Rezervasyonlarım ekranı
        composable(Screen.MyReservations.route) {
            MyReservationsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Admin panel ekranı
        composable(Screen.AdminPanel.route) {
            AdminPanelScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddTrip = {
                    navController.navigate(Screen.AddTrip.route)
                }
            )
        }

        // Sefer ekleme ekranı
        composable(Screen.AddTrip.route) {
            AddTripScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onTripAdded = {
                    navController.popBackStack()
                }
            )
        }
    }
}