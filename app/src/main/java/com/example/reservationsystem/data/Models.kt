package com.example.reservationsystem.data

// User data class - Kullanıcı bilgileri
data class User(
    val id: String,
    val email: String,
    val password: String,
    val name: String,
    val isAdmin: Boolean = false
)

// Trip type enum - Sefer tipi
enum class TripType {
    BUS,    // Otobüs
    PLANE   // Uçak
}

// Trip data class - Sefer bilgileri
data class Trip(
    val id: String,
    val type: TripType,
    val from: String,           // Kalkış yeri
    val to: String,             // Varış yeri
    val date: String,           // Tarih
    val time: String,           // Saat
    val price: Double,          // Fiyat
    val totalSeats: Int,        // Toplam koltuk sayısı
    val companyName: String     // Şirket adı
)

// Seat status enum - Koltuk durumu
enum class SeatStatus {
    AVAILABLE,      // Boş
    RESERVED,       // Rezerve edilmiş
    SELECTED        // Seçilmiş (aktif kullanıcı tarafından)
}

// Seat data class - Koltuk bilgileri
data class Seat(
    val id: String,
    val number: Int,
    val tripId: String,
    var status: SeatStatus = SeatStatus.AVAILABLE,
    var reservedBy: String? = null  // Kullanıcı ID
)

// Reservation data class - Rezervasyon bilgileri
data class Reservation(
    val id: String,
    val tripId: String,
    val userId: String,
    val seatNumbers: List<Int>,
    val totalPrice: Double,
    val createdAt: Long = System.currentTimeMillis()
)