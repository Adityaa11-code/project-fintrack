package com.example.fintrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fintrack.Transaction
import com.example.fintrack.ui.components.TransactionRowItem
import com.example.fintrack.ui.theme.FinTrackColors
import com.example.fintrack.ui.theme.FinTrackType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun isSameDay(d1: Date, d2: Date): Boolean {
    val c1 = Calendar.getInstance().apply { time = d1 }
    val c2 = Calendar.getInstance().apply { time = d2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
            c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}

private fun dateToUtcMillis(date: Date): Long {
    val localCal = Calendar.getInstance().apply { time = date }
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH),
            12, 0, 0
        )
    }
    return utcCal.timeInMillis
}

private fun utcMillisToLocalDate(utcMillis: Long): Date {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcMillis
    }
    val localCal = Calendar.getInstance().apply {
        clear()
        set(
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH),
            utcCal.get(Calendar.DAY_OF_MONTH),
            12, 0, 0
        )
    }
    return localCal.time
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaksiScreen(
    transactions: List<Transaction>,
    onTransactionClick: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    var selectedFilter by remember { mutableStateOf("Semua") }
    var customSelectedDate by remember { mutableStateOf<Date?>(null) }

    val txList = transactions.toList()

    val filteredTransactions = remember(txList, selectedFilter, customSelectedDate, searchQuery) {
        val fmt = SimpleDateFormat("MMMM yyyy", Locale("in", "ID"))
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        txList.filter { tx ->
            val dateMatch = when {
                customSelectedDate != null -> isSameDay(tx.date, customSelectedDate!!)
                selectedFilter == "Semua" -> true
                else -> fmt.format(tx.date) == selectedFilter
            }
            val queryMatch = q.isEmpty() ||
                tx.title.lowercase(Locale.ROOT).contains(q) ||
                tx.category.lowercase(Locale.ROOT).contains(q) ||
                tx.note.lowercase(Locale.ROOT).contains(q) ||
                (tx.location?.lowercase(Locale.ROOT)?.contains(q) == true)
            dateMatch && queryMatch
        }
    }

    val displayButtonText = remember(selectedFilter, customSelectedDate) {
        when {
            customSelectedDate != null -> {
                SimpleDateFormat("d MMM", Locale("in", "ID")).format(customSelectedDate!!)
            }
            selectedFilter == "Semua" -> "Semua"
            else -> selectedFilter.substringBefore(" ")
        }
    }

    if (showDatePickerDialog) {
        val initialMillis = remember(customSelectedDate) {
            dateToUtcMillis(customSelectedDate ?: Date())
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            customSelectedDate = null
                            selectedFilter = "Semua"
                            showDatePickerDialog = false
                        }
                    ) {
                        Text("Semua", style = FinTrackType.TitleMd, color = FinTrackColors.OnSurfaceVariant)
                    }
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val pickedDate = utcMillisToLocalDate(millis)
                                customSelectedDate = pickedDate
                                selectedFilter = SimpleDateFormat("MMMM yyyy", Locale("in", "ID")).format(pickedDate)
                            }
                            showDatePickerDialog = false
                        }
                    ) {
                        Text("Pilih", style = FinTrackType.TitleMd, color = FinTrackColors.Primary)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("Batal", style = FinTrackType.TitleMd, color = FinTrackColors.OnSurfaceVariant)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FinTrackColors.SurfaceDim)
    ) {
        // Header + Search
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(FinTrackColors.Surface)
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "RIWAYAT",
                        style = FinTrackType.LabelSm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Text(
                        text = "Transaksi",
                        style = FinTrackType.HeadlineLg,
                        color = FinTrackColors.OnSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = FinTrackColors.Surface,
                    border = BorderStroke(1.dp, FinTrackColors.OutlineVariant),
                    modifier = Modifier.clickable { showDatePickerDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = FinTrackColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = displayButtonText,
                            style = FinTrackType.LabelLg,
                            color = FinTrackColors.OnSurface
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Cari transaksi",
                        style = FinTrackType.BodyMd,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = FinTrackColors.OnSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus pencarian",
                                tint = FinTrackColors.OnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FinTrackColors.Primary,
                    unfocusedBorderColor = FinTrackColors.OutlineVariant,
                    focusedContainerColor = FinTrackColors.Surface,
                    unfocusedContainerColor = FinTrackColors.Surface
                ),
                textStyle = FinTrackType.BodyMd,
                modifier = Modifier.fillMaxWidth()
            )
        }
        HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)

        // Transaction List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(FinTrackColors.Surface),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            customSelectedDate != null -> "Transaksi tanggal ${SimpleDateFormat("d MMMM yyyy", Locale("in", "ID")).format(customSelectedDate!!)}"
                            selectedFilter == "Semua" -> "Semua transaksi"
                            else -> "Transaksi $selectedFilter"
                        },
                        style = FinTrackType.TitleMd,
                        color = FinTrackColors.OnSurface
                    )
                    Text(
                        text = "${filteredTransactions.size} entri",
                        style = FinTrackType.BodySm.copy(fontFeatureSettings = "tnum"),
                        color = FinTrackColors.OnSurfaceVariant
                    )
                }
            }

            if (filteredTransactions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Tidak ada transaksi yang cocok dengan \"$searchQuery\"."
                            } else {
                                "Belum ada transaksi tercatat pada periode ini."
                            },
                            style = FinTrackType.BodyMd,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(
                    filteredTransactions,
                    key = { idx, item -> item.id.ifBlank { "tx_$idx" } }
                ) { index, tx ->
                    TransactionRowItem(
                        transaction = tx,
                        onClick = onTransactionClick
                    )
                    if (index < filteredTransactions.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
                    }
                }
            }
        }
    }
}
