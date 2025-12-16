package com.example.reservationsystem.navigation

// Navigation routes - Navigasyon rotaları
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object SeatSelection : Screen("seat_selection/{tripId}") {
        fun createRoute(tripId: String) = "seat_selection/$tripId"
    }
    object MyReservations : Screen("my_reservations")
    object AdminPanel : Screen("admin_panel")
    object AddTrip : Screen("add_trip")
}