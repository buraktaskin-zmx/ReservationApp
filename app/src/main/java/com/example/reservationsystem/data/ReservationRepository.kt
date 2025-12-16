package com.example.reservationsystem.data

import java.util.UUID

// Repository - Veri deposu ve iş mantığı
object ReservationRepository {

    // Kullanıcı listesi - hazır kullanıcılar
    private val users = mutableListOf(
        User(
            id = "user1",
            email = "user@test.com",
            password = "123456",
            name = "Ahmet Yılmaz",
            isAdmin = false
        ),
        User(
            id = "user2",
            email = "ayse@test.com",
            password = "123456",
            name = "Ayşe Demir",
            isAdmin = false
        ),
        User(
            id = "admin1",
            email = "admin@test.com",
            password = "admin123",
            name = "Admin User",
            isAdmin = true
        )
    )

    // Sefer listesi - hazır seferler
    private val trips = mutableListOf(
        Trip(
            id = "trip1",
            type = TripType.BUS,
            from = "İstanbul",
            to = "Ankara",
            date = "2025-01-15",
            time = "08:00",
            price = 450.0,
            totalSeats = 40,
            companyName = "Metro Turizm"
        ),
        Trip(
            id = "trip2",
            type = TripType.BUS,
            from = "İstanbul",
            to = "İzmir",
            date = "2025-01-15",
            time = "10:30",
            price = 400.0,
            totalSeats = 40,
            companyName = "Pamukkale Turizm"
        ),
        Trip(
            id = "trip3",
            type = TripType.PLANE,
            from = "İstanbul",
            to = "Antalya",
            date = "2025-01-16",
            time = "14:00",
            price = 1200.0,
            totalSeats = 150,
            companyName = "THY"
        ),
        Trip(
            id = "trip4",
            type = TripType.PLANE,
            from = "Ankara",
            to = "İzmir",
            date = "2025-01-17",
            time = "09:30",
            price = 950.0,
            totalSeats = 120,
            companyName = "Pegasus"
        ),
        Trip(
            id = "trip5",
            type = TripType.BUS,
            from = "Ankara",
            to = "Antalya",
            date = "2025-01-18",
            time = "22:00",
            price = 550.0,
            totalSeats = 45,
            companyName = "Kamil Koç"
        )
    )

    // Koltuk listesi
    private val seats = mutableListOf<Seat>()

    // Rezervasyon listesi
    private val reservations = mutableListOf<Reservation>()

    // Aktif kullanıcı
    private var currentUser: User? = null

    init {
        // Her sefer için koltukları oluştur
        initializeSeats()
        // Örnek rezervasyonlar ekle
        addSampleReservations()
    }

    private fun initializeSeats() {
        trips.forEach { trip ->
            for (i in 1..trip.totalSeats) {
                seats.add(
                    Seat(
                        id = "${trip.id}_seat_$i",
                        number = i,
                        tripId = trip.id
                    )
                )
            }
        }
    }

    private fun addSampleReservations() {
        // Bazı koltukları rezerve et
        val sampleSeats = seats.filter { it.tripId == "trip1" && it.number in listOf(1, 2, 5, 10, 15) }
        sampleSeats.forEach { seat ->
            seat.status = SeatStatus.RESERVED
            seat.reservedBy = "user2"
        }

        reservations.add(
            Reservation(
                id = "res1",
                tripId = "trip1",
                userId = "user2",
                seatNumbers = listOf(1, 2, 5, 10, 15),
                totalPrice = 450.0 * 5
            )
        )
    }

    // Kullanıcı giriş işlemi
    fun login(email: String, password: String): User? {
        val user = users.find { it.email == email && it.password == password }
        if (user != null) {
            currentUser = user
        }
        return user
    }

    // Kullanıcı kayıt işlemi
    fun register(email: String, password: String, name: String): Boolean {
        // Email kontrolü
        if (users.any { it.email == email }) {
            return false
        }

        val newUser = User(
            id = UUID.randomUUID().toString(),
            email = email,
            password = password,
            name = name,
            isAdmin = false
        )
        users.add(newUser)
        currentUser = newUser
        return true
    }

    // Çıkış işlemi
    fun logout() {
        currentUser = null
    }

    // Aktif kullanıcıyı getir
    fun getCurrentUser(): User? = currentUser

    // Tüm seferleri getir
    fun getAllTrips(): List<Trip> = trips.toList()

    // Seferleri filtrele
    fun searchTrips(from: String?, to: String?, type: TripType?): List<Trip> {
        return trips.filter { trip ->
            (from.isNullOrBlank() || trip.from.contains(from, ignoreCase = true)) &&
                    (to.isNullOrBlank() || trip.to.contains(to, ignoreCase = true)) &&
                    (type == null || trip.type == type)
        }
    }

    // Sefer detayını getir
    fun getTripById(tripId: String): Trip? = trips.find { it.id == tripId }

    // Seferin koltuklarını getir
    fun getSeatsForTrip(tripId: String): List<Seat> {
        return seats.filter { it.tripId == tripId }.sortedBy { it.number }
    }

    // Rezervasyon oluştur
    fun createReservation(tripId: String, seatNumbers: List<Int>): Boolean {
        val user = currentUser ?: return false
        val trip = getTripById(tripId) ?: return false

        // Koltukları güncelle
        val tripSeats = seats.filter { it.tripId == tripId && it.number in seatNumbers }

        // Koltukların boş olduğunu kontrol et
        if (tripSeats.any { it.status != SeatStatus.AVAILABLE }) {
            return false
        }

        tripSeats.forEach { seat ->
            seat.status = SeatStatus.RESERVED
            seat.reservedBy = user.id
        }

        // Rezervasyon ekle
        val reservation = Reservation(
            id = UUID.randomUUID().toString(),
            tripId = tripId,
            userId = user.id,
            seatNumbers = seatNumbers,
            totalPrice = trip.price * seatNumbers.size
        )
        reservations.add(reservation)

        return true
    }

    // Kullanıcının rezervasyonlarını getir
    fun getUserReservations(): List<Pair<Reservation, Trip>> {
        val user = currentUser ?: return emptyList()
        return reservations
            .filter { it.userId == user.id }
            .mapNotNull { reservation ->
                val trip = getTripById(reservation.tripId)
                if (trip != null) Pair(reservation, trip) else null
            }
    }

    // Rezervasyon iptal et
    fun cancelReservation(reservationId: String): Boolean {
        val reservation = reservations.find { it.id == reservationId } ?: return false

        // Koltukları serbest bırak
        val tripSeats = seats.filter {
            it.tripId == reservation.tripId && it.number in reservation.seatNumbers
        }
        tripSeats.forEach { seat ->
            seat.status = SeatStatus.AVAILABLE
            seat.reservedBy = null
        }

        reservations.remove(reservation)
        return true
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
        if (currentUser?.isAdmin != true) return false

        val newTrip = Trip(
            id = UUID.randomUUID().toString(),
            type = type,
            from = from,
            to = to,
            date = date,
            time = time,
            price = price,
            totalSeats = totalSeats,
            companyName = companyName
        )
        trips.add(newTrip)

        // Yeni seferin koltuklarını oluştur
        for (i in 1..totalSeats) {
            seats.add(
                Seat(
                    id = "${newTrip.id}_seat_$i",
                    number = i,
                    tripId = newTrip.id
                )
            )
        }

        return true
    }

    // Admin: Sefer sil
    fun deleteTrip(tripId: String): Boolean {
        if (currentUser?.isAdmin != true) return false

        // İlgili rezervasyonları sil
        reservations.removeAll { it.tripId == tripId }

        // İlgili koltukları sil
        seats.removeAll { it.tripId == tripId }

        // Seferi sil
        return trips.removeAll { it.id == tripId }
    }

    // Şehir listesi (otomatik tamamlama için)
    fun getCities(): List<String> = listOf(
        "İstanbul", "Ankara", "İzmir", "Antalya", "Bursa",
        "Adana", "Konya", "Trabzon", "Gaziantep", "Mersin"
    )
}