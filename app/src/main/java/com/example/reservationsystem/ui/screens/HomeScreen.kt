package com.example.reservationsystem.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import com.example.reservationsystem.data.Trip
import com.example.reservationsystem.data.TripType
import com.example.reservationsystem.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onTripSelected: (String) -> Unit,
    onNavigateToReservations: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    var showFilterDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val trips = viewModel.filteredTrips
    val currentUser = viewModel.currentUser

    LaunchedEffect(Unit) {
        viewModel.loadTrips()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Hoş Geldin!")
                        Text(
                            text = currentUser?.name ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    // Filtre butonu
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filtrele")
                    }

                    // Menü
                    var expanded by remember { mutableStateOf(false) }

                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menü")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Rezervasyonlarım") },
                            onClick = {
                                expanded = false
                                onNavigateToReservations()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = null)
                            }
                        )

                        if (currentUser?.isAdmin == true) {
                            DropdownMenuItem(
                                text = { Text("Admin Paneli") },
                                onClick = {
                                    expanded = false
                                    onNavigateToAdmin()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                                }
                            )
                        }

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = { Text("Çıkış Yap") },
                            onClick = {
                                expanded = false
                                onLogout()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Logout, contentDescription = null)
                            }
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Aktif filtreler göstergesi
            if (viewModel.filterFrom.isNotBlank() ||
                viewModel.filterTo.isNotBlank() ||
                viewModel.filterType != null) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.FilterAlt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = buildString {
                                    if (viewModel.filterFrom.isNotBlank()) append("${viewModel.filterFrom} → ")
                                    if (viewModel.filterTo.isNotBlank()) append(viewModel.filterTo)
                                    if (viewModel.filterType != null) {
                                        if (isNotBlank()) append(" | ")
                                        append(if (viewModel.filterType == TripType.BUS) "Otobüs" else "Uçak")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Temizle")
                        }
                    }
                }
            }

            // Sefer listesi
            if (trips.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Sefer bulunamadı",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trips, key = { it.id }) { trip ->
                        TripCard(
                            trip = trip,
                            onClick = { onTripSelected(trip.id) },
                            onShare = {
                                // Implicit Intent - Sefer bilgilerini paylaş
                                val shareText = buildString {
                                    append("🎫 Sefer Bilgisi\n")
                                    append("━━━━━━━━━━━━━\n")
                                    append("${if (trip.type == TripType.BUS) "🚌 Otobüs" else "✈️ Uçak"}\n")
                                    append("📍 ${trip.from} → ${trip.to}\n")
                                    append("📅 ${trip.date} - ${trip.time}\n")
                                    append("💰 ${trip.price} TL\n")
                                    append("🏢 ${trip.companyName}\n")
                                    append("━━━━━━━━━━━━━\n")
                                    append("Rezervasyon uygulamasından paylaşıldı.")
                                }

                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Seferi Paylaş")
                                context.startActivity(shareIntent)
                            }
                        )
                    }
                }
            }
        }
    }

    // Filtre Dialog
    if (showFilterDialog) {
        FilterDialog(
            viewModel = viewModel,
            onDismiss = { showFilterDialog = false },
            onApply = {
                viewModel.searchTrips()
                showFilterDialog = false
            }
        )
    }
}

@Composable
fun TripCard(
    trip: Trip,
    onClick: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Üst kısım - Tip ve şirket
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
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = trip.companyName,
                        style = MaterialTheme.typography.titleMedium
                    )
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

            // Güzergah
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = trip.time,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = trip.from,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Ok işareti
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = trip.to,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(12.dp))

            // Alt kısım - Tarih ve fiyat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = trip.date,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "${trip.price.toInt()} TL",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun FilterDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onApply: () -> Unit
) {
    val cities = viewModel.getCities()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sefer Filtrele") },
        text = {
            Column {
                // Nereden
                OutlinedTextField(
                    value = viewModel.filterFrom,
                    onValueChange = { viewModel.filterFrom = it },
                    label = { Text("Nereden") },
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Nereye
                OutlinedTextField(
                    value = viewModel.filterTo,
                    onValueChange = { viewModel.filterTo = it },
                    label = { Text("Nereye") },
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Sefer tipi
                Text(
                    text = "Sefer Tipi",
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = viewModel.filterType == null,
                        onClick = { viewModel.filterType = null },
                        label = { Text("Tümü") }
                    )
                    FilterChip(
                        selected = viewModel.filterType == TripType.BUS,
                        onClick = { viewModel.filterType = TripType.BUS },
                        label = { Text("Otobüs") },
                        leadingIcon = if (viewModel.filterType == TripType.BUS) {
                            { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(16.dp)) }
                        } else null
                    )
                    FilterChip(
                        selected = viewModel.filterType == TripType.PLANE,
                        onClick = { viewModel.filterType = TripType.PLANE },
                        label = { Text("Uçak") },
                        leadingIcon = if (viewModel.filterType == TripType.PLANE) {
                            { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onApply) {
                Text("Uygula")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}