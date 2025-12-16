package com.example.reservationsystem.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.reservationsystem.data.TripType
import com.example.reservationsystem.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTripScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onTripAdded: () -> Unit
) {
    var tripType by remember { mutableStateOf(TripType.BUS) }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var totalSeats by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }

    var localError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val successMessage = viewModel.successMessage
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage)
            viewModel.clearMessages()
            onTripAdded()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yeni Sefer Ekle") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sefer tipi seçimi
            Text(
                text = "Sefer Tipi",
                style = MaterialTheme.typography.labelLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = tripType == TripType.BUS,
                    onClick = { tripType = TripType.BUS },
                    label = { Text("Otobüs") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.DirectionsBus,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = tripType == TripType.PLANE,
                    onClick = { tripType = TripType.PLANE },
                    label = { Text("Uçak") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Flight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider()

            // Şirket adı
            OutlinedTextField(
                value = companyName,
                onValueChange = {
                    companyName = it
                    localError = null
                },
                label = { Text("Şirket Adı") },
                leadingIcon = {
                    Icon(Icons.Default.Business, contentDescription = null)
                },
                placeholder = { Text("Örn: Metro Turizm, THY") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Nereden - Nereye
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = from,
                    onValueChange = {
                        from = it
                        localError = null
                    },
                    label = { Text("Nereden") },
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                    },
                    placeholder = { Text("Şehir") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = to,
                    onValueChange = {
                        to = it
                        localError = null
                    },
                    label = { Text("Nereye") },
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                    },
                    placeholder = { Text("Şehir") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Tarih - Saat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = date,
                    onValueChange = {
                        date = it
                        localError = null
                    },
                    label = { Text("Tarih") },
                    leadingIcon = {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = {
                        time = it
                        localError = null
                    },
                    label = { Text("Saat") },
                    leadingIcon = {
                        Icon(Icons.Default.AccessTime, contentDescription = null)
                    },
                    placeholder = { Text("HH:MM") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Fiyat - Koltuk sayısı
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = price,
                    onValueChange = {
                        price = it.filter { char -> char.isDigit() || char == '.' }
                        localError = null
                    },
                    label = { Text("Fiyat (TL)") },
                    leadingIcon = {
                        Icon(Icons.Default.AttachMoney, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = totalSeats,
                    onValueChange = {
                        totalSeats = it.filter { char -> char.isDigit() }
                        localError = null
                    },
                    label = { Text("Koltuk Sayısı") },
                    leadingIcon = {
                        Icon(Icons.Default.EventSeat, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Hata mesajı
            if (localError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = localError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Kaydet butonu
            Button(
                onClick = {
                    when {
                        companyName.isBlank() -> localError = "Şirket adı boş olamaz!"
                        from.isBlank() -> localError = "Kalkış yeri boş olamaz!"
                        to.isBlank() -> localError = "Varış yeri boş olamaz!"
                        date.isBlank() -> localError = "Tarih boş olamaz!"
                        time.isBlank() -> localError = "Saat boş olamaz!"
                        price.isBlank() -> localError = "Fiyat boş olamaz!"
                        totalSeats.isBlank() -> localError = "Koltuk sayısı boş olamaz!"
                        price.toDoubleOrNull() == null -> localError = "Geçerli bir fiyat girin!"
                        totalSeats.toIntOrNull() == null -> localError = "Geçerli bir koltuk sayısı girin!"
                        (totalSeats.toIntOrNull() ?: 0) < 1 -> localError = "Koltuk sayısı en az 1 olmalı!"
                        (totalSeats.toIntOrNull() ?: 0) > 200 -> localError = "Koltuk sayısı en fazla 200 olabilir!"
                        else -> {
                            isLoading = true
                            viewModel.addTrip(
                                type = tripType,
                                from = from.trim(),
                                to = to.trim(),
                                date = date.trim(),
                                time = time.trim(),
                                price = price.toDouble(),
                                totalSeats = totalSeats.toInt(),
                                companyName = companyName.trim()
                            )
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sefer Ekle")
                }
            }

            // Örnek değerler butonu
            OutlinedButton(
                onClick = {
                    companyName = if (tripType == TripType.BUS) "Metro Turizm" else "THY"
                    from = "İstanbul"
                    to = "Ankara"
                    date = "2025-02-01"
                    time = "09:00"
                    price = if (tripType == TripType.BUS) "500" else "1500"
                    totalSeats = if (tripType == TripType.BUS) "45" else "150"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Örnek Değerlerle Doldur")
            }

            // Bilgi kartı
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "İpucu",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Tarih formatı: YYYY-MM-DD (örn: 2025-01-15)\nSaat formatı: HH:MM (örn: 14:30)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}