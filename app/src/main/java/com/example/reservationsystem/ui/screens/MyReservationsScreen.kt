package com.example.reservationsystem.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.reservationsystem.data.Reservation
import com.example.reservationsystem.data.Trip
import com.example.reservationsystem.data.TripType
import com.example.reservationsystem.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyReservationsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var showCancelDialog by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadUserReservations()
    }

    val reservations = viewModel.userReservations
    val successMessage = viewModel.successMessage

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rezervasyonlarım") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (reservations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Henüz rezervasyonunuz yok",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sefer seçerek rezervasyon yapabilirsiniz",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reservations, key = { it.first.id }) { (reservation, trip) ->
                    ReservationCard(
                        reservation = reservation,
                        trip = trip,
                        onCancel = { showCancelDialog = reservation.id },
                        onShare = {
                            // Implicit Intent - Rezervasyon bilgilerini paylaş
                            val shareText = buildString {
                                append("🎟️ Rezervasyon Bilgisi\n")
                                append("━━━━━━━━━━━━━\n")
                                append("${if (trip.type == TripType.BUS) "🚌 Otobüs" else "✈️ Uçak"}\n")
                                append("🏢 ${trip.companyName}\n")
                                append("📍 ${trip.from} → ${trip.to}\n")
                                append("📅 ${trip.date} - ${trip.time}\n")
                                append("💺 Koltuklar: ${reservation.seatNumbers.sorted().joinToString(", ")}\n")
                                append("💰 Toplam: ${reservation.totalPrice.toInt()} TL\n")
                                append("━━━━━━━━━━━━━\n")
                                append("Rezervasyon uygulamasından paylaşıldı.")
                            }

                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Rezervasyonu Paylaş")
                            context.startActivity(shareIntent)
                        }
                    )
                }
            }
        }
    }

    // İptal onay dialogu
    showCancelDialog?.let { reservationId ->
        AlertDialog(
            onDismissRequest = { showCancelDialog = null },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Rezervasyonu İptal Et") },
            text = { Text("Bu rezervasyonu iptal etmek istediğinizden emin misiniz? Bu işlem geri alınamaz.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelReservation(reservationId)
                        showCancelDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("İptal Et")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}

@Composable
fun ReservationCard(
    reservation: Reservation,
    trip: Trip,
    onCancel: () -> Unit,
    onShare: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr"))
    val createdDate = dateFormat.format(Date(reservation.createdAt))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Üst kısım
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (trip.type == TripType.BUS)
                            Icons.Default.DirectionsBus else Icons.Default.Flight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = trip.companyName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${trip.from} → ${trip.to}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Paylaş butonu
                IconButton(onClick = onShare) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Paylaş",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // Detaylar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    DetailRow(
                        icon = Icons.Default.CalendarMonth,
                        text = "${trip.date} - ${trip.time}"
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailRow(
                        icon = Icons.Default.EventSeat,
                        text = "Koltuk: ${reservation.seatNumbers.sorted().joinToString(", ")}"
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailRow(
                        icon = Icons.Default.AccessTime,
                        text = "Oluşturulma: $createdDate"
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${reservation.totalPrice.toInt()} TL",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${reservation.seatNumbers.size} koltuk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // İptal butonu
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.Cancel, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Rezervasyonu İptal Et")
            }
        }
    }
}

@Composable
fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}