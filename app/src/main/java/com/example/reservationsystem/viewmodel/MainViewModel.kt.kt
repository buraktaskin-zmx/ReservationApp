package com.example.reservationsystem.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.reservationsystem.data.*

// Ana ViewModel - Uygulama durumunu yönetir
class MainViewModel : ViewModel() {

    // Kullanıcı durumu
    var currentUser by mutableStateOf<User?>(null)
        private set

    var isLoggedIn by mutableStateOf(false)
        private set

    // Sefer listesi
    var trips by mutableStateOf<List<Trip>>(emptyList())
        private set

    // Filtrelenmiş seferler
    var filteredTrips by mutableStateOf<List<Trip>>(emptyList())
        private set

    // Seçili sefer
    var selectedTrip by mutableStateOf<Trip?>(null)
        private set

    // Koltuklar
    var seats by mutableStateOf<List<Seat>>(emptyList())
        private set

    // Seçili koltuklar
    var selectedSeats by mutableStateOf<List<Int>>(emptyList())
        private set

    // Rezervasyonlar
    var userReservations by mutableStateOf<List<Pair<Reservation, Trip>>>(emptyList())
        private set

    // Hata mesajı
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Başarı mesajı
    var successMessage by mutableStateOf<String?>(null)
        private set

    // Filtre değerleri
    var filterFrom by mutableStateOf("")
    var filterTo by mutableStateOf("")
    var filterType by mutableStateOf<TripType?>(null)

    init {
        loadTrips()
    }

    // Seferleri yükle
    fun loadTrips() {
        trips = ReservationRepository.getAllTrips()
        filteredTrips = trips
    }

    // Giriş yap
    fun login(email: String, password: String): Boolean {
        val user = ReservationRepository.login(email, password)
        return if (user != null) {
            currentUser = user
            isLoggedIn = true
            errorMessage = null
            true
        } else {
            errorMessage = "Email veya şifre hatalı!"
            false
        }
    }

    // Kayıt ol
    fun register(email: String, password: String, name: String): Boolean {
        return if (ReservationRepository.register(email, password, name)) {
            currentUser = ReservationRepository.getCurrentUser()
            isLoggedIn = true
            errorMessage = null
            true
        } else {
            errorMessage = "Bu email zaten kullanılıyor!"
            false
        }
    }

    // Çıkış yap
    fun logout() {
        ReservationRepository.logout()
        currentUser = null
        isLoggedIn = false
        selectedSeats = emptyList()
    }

    // Seferleri filtrele
    fun searchTrips() {
        filteredTrips = ReservationRepository.searchTrips(
            from = filterFrom.ifBlank { null },
            to = filterTo.ifBlank { null },
            type = filterType
        )
    }

    // Filtreleri temizle
    fun clearFilters() {
        filterFrom = ""
        filterTo = ""
        filterType = null
        filteredTrips = trips
    }

    // Sefer seç ve koltukları yükle
    fun selectTrip(tripId: String) {
        selectedTrip = ReservationRepository.getTripById(tripId)
        selectedSeats = emptyList()
        loadSeatsForTrip(tripId)
    }

    // Koltukları yükle
    private fun loadSeatsForTrip(tripId: String) {
        seats = ReservationRepository.getSeatsForTrip(tripId)
    }

    // Koltuk seç/seçimi kaldır
    fun toggleSeatSelection(seatNumber: Int) {
        val seat = seats.find { it.number == seatNumber } ?: return

        // Sadece boş koltuklar seçilebilir
        if (seat.status == SeatStatus.RESERVED) return

        selectedSeats = if (seatNumber in selectedSeats) {
            selectedSeats - seatNumber
        } else {
            selectedSeats + seatNumber
        }
    }

    // Rezervasyon oluştur
    fun createReservation(): Boolean {
        val tripId = selectedTrip?.id ?: return false

        if (selectedSeats.isEmpty()) {
            errorMessage = "Lütfen en az bir koltuk seçin!"
            return false
        }

        return if (ReservationRepository.createReservation(tripId, selectedSeats)) {
            successMessage = "Rezervasyon başarıyla oluşturuldu!"
            selectedSeats = emptyList()
            loadSeatsForTrip(tripId)
            true
        } else {
            errorMessage = "Rezervasyon oluşturulamadı!"
            false
        }
    }

    // Kullanıcı rezervasyonlarını yükle
    fun loadUserReservations() {
        userReservations = ReservationRepository.getUserReservations()
    }

    // Rezervasyon iptal et
    fun cancelReservation(reservationId: String): Boolean {
        return if (ReservationRepository.cancelReservation(reservationId)) {
            successMessage = "Rezervasyon iptal edildi!"
            loadUserReservations()
            true
        } else {
            errorMessage = "Rezervasyon iptal edilemedi!"
            false
        }
    }

    // Admin: Sefer ekle
    fun addTrip(
        type: TripType,
        from: String,
        to: String,
        date: String,
        time: String,
        price: Double,
        totalSeats: Int,
        companyName: String
    ): Boolean {
        return if (ReservationRepository.addTrip(type, from, to, date, time, price, totalSeats, companyName)) {
            successMessage = "Sefer başarıyla eklendi!"
            loadTrips()
            true
        } else {
            errorMessage = "Sefer eklenemedi!"
            false
        }
    }

    // Admin: Sefer sil
    fun deleteTrip(tripId: String): Boolean {
        return if (ReservationRepository.deleteTrip(tripId)) {
            successMessage = "Sefer silindi!"
            loadTrips()
            true
        } else {
            errorMessage = "Sefer silinemedi!"
            false
        }
    }

    // Mesajları temizle
    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    // Toplam fiyatı hesapla
    fun calculateTotalPrice(): Double {
        val trip = selectedTrip ?: return 0.0
        return trip.price * selectedSeats.size
    }

    // Şehir listesi
    fun getCities(): List<String> = ReservationRepository.getCities()
}