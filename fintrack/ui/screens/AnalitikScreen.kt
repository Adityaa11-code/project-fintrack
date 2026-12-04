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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fintrack.Transaction
import com.example.fintrack.ui.components.DonutChart
import com.example.fintrack.ui.components.DonutSlice
import com.example.fintrack.ui.components.SegmentedToggle
import com.example.fintrack.ui.components.formatRupiah
import com.example.fintrack.ui.components.resolveCategoryVisual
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
fun AnalitikScreen(
    transactions: List<Transaction>,
    modifier: Modifier = Modifier
) {
    var isExpenseMode by remember { mutableStateOf(true) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    val currentMonthLabel = remember {
        SimpleDateFormat("MMMM yyyy", Locale("in", "ID")).format(Date())
    }

    val txList = transactions.toList()

    var selectedFilter by remember { mutableStateOf(currentMonthLabel) }
    var customSelectedDate by remember { mutableStateOf<Date?>(null) }

    val filteredTransactions = remember(txList, selectedFilter, customSelectedDate) {
        val fmt = SimpleDateFormat("MMMM yyyy", Locale("in", "ID"))
        when {
            customSelectedDate != null -> {
                txList.filter { isSameDay(it.date, customSelectedDate!!) }
            }
            selectedFilter == "Semua" -> {
                txList
            }
            else -> {
                txList.filter { fmt.format(it.date) == selectedFilter }
            }
        }
    }

    val targetType = if (isExpenseMode) "Pengeluaran" else "Pemasukan"
    val typedTransactions = remember(filteredTransactions, targetType) {
        filteredTransactions.filter { it.type.equals(targetType, ignoreCase = true) }
    }
    val totalAmount = remember(typedTransactions) {
        typedTransactions.sumOf { it.amount }
    }

    // 12 buckets chart calculation
    val barRatios = remember(typedTransactions, selectedFilter, customSelectedDate) {
        val buckets = DoubleArray(12)
        when {
            selectedFilter == "Semua" -> {
                typedTransactions.forEach { tx ->
                    val cal = Calendar.getInstance().apply { time = tx.date }
                    val m = cal.get(Calendar.MONTH).coerceIn(0, 11)
                    buckets[m] += tx.amount
                }
            }
            customSelectedDate != null -> {
                typedTransactions.forEach { tx ->
                    val cal = Calendar.getInstance().apply { time = tx.date }
                    val hour = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
                    val bucketIdx = (hour / 2).coerceIn(0, 11)
                    buckets[bucketIdx] += tx.amount
                }
            }
            else -> {
                typedTransactions.forEach { tx ->
                    val cal = Calendar.getInstance().apply { time = tx.date }
                    val day = cal.get(Calendar.DAY_OF_MONTH).coerceIn(1, 31)
                    val bucketIdx = (((day - 1) * 12) / 31).coerceIn(0, 11)
                    buckets[bucketIdx] += tx.amount
                }
            }
        }
        val maxVal = buckets.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
        buckets.map { value ->
            if (value <= 0.0) 0.06f else (value / maxVal).toFloat().coerceIn(0.12f, 1f)
        }
    }

    val categoryList = remember(typedTransactions, totalAmount, targetType) {
        if (typedTransactions.isEmpty() || totalAmount <= 0.0) {
            emptyList()
        } else {
            typedTransactions.groupBy {
                if (targetType == "Pemasukan") {
                    it.category.ifBlank { "Pemasukan" }
                } else {
                    it.category.ifBlank { "Lainnya" }
                }
            }.map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                val visual = resolveCategoryVisual(cat, targetType)
                CategoryBreakdown(
                    name = cat,
                    amount = sum,
                    color = visual.foreground,
                    percentage = ((sum / totalAmount) * 100.0).toInt().coerceAtLeast(1)
                )
            }.sortedByDescending { it.amount }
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FinTrackColors.SurfaceDim),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Header + Segmented Toggle
        item {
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
                            text = "INSIGHTS",
                            style = FinTrackType.LabelSm,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                        Text(
                            text = "Analitik",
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

                SegmentedToggle(
                    leftLabel = "Pengeluaran",
                    rightLabel = "Pemasukan",
                    isLeftSelected = isExpenseMode,
                    onSelectLeft = { isExpenseMode = true },
                    onSelectRight = { isExpenseMode = false }
                )
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }

        // Monthly Flow 12-Bar Chart Card
        item {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (customSelectedDate != null) "ARUS HARIAN" else "ARUS BULANAN",
                            style = FinTrackType.LabelSm,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                        Text(
                            text = if (isExpenseMode) "Aktivitas pengeluaran" else "Aktivitas pemasukan",
                            style = FinTrackType.HeadlineMd,
                            color = FinTrackColors.OnSurface
                        )
                    }
                    Text(
                        text = formatRupiah(totalAmount),
                        style = FinTrackType.HeadlineMd.copy(fontFeatureSettings = "tnum"),
                        color = FinTrackColors.OnSurface
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 12 Bars
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    barRatios.forEach { ratio ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(ratio)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(FinTrackColors.Primary)
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    val labels = if (customSelectedDate != null) {
                        listOf("00", "04", "08", "12", "16", "20")
                    } else {
                        listOf("1", "3", "5", "7", "9", "11")
                    }
                    labels.forEach { label ->
                        Text(
                            text = label,
                            style = FinTrackType.BodySm.copy(fontFeatureSettings = "tnum"),
                            color = FinTrackColors.OnSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    when {
                        customSelectedDate != null -> {
                            Text(
                                text = "00:00",
                                style = FinTrackType.BodySm,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                            Text(
                                text = "24:00",
                                style = FinTrackType.BodySm,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                        }
                        selectedFilter == "Semua" -> {
                            Text(
                                text = "Jan",
                                style = FinTrackType.BodySm,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                            Text(
                                text = "Des",
                                style = FinTrackType.BodySm,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                        }
                        else -> {
                            val shortMonth = selectedFilter.take(3)
                            Text(
                                text = "1 $shortMonth",
                                style = FinTrackType.BodySm,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                            Text(
                                text = "30 $shortMonth",
                                style = FinTrackType.BodySm,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }

        // Breakdown Donut + List
        item {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "RINCIAN",
                        style = FinTrackType.LabelSm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Text(
                        text = if (isExpenseMode) "Pengeluaran per kategori" else "Pemasukan per kategori",
                        style = FinTrackType.HeadlineMd,
                        color = FinTrackColors.OnSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DonutChart(
                        slices = categoryList.map { DonutSlice(it.name, it.amount, it.color) },
                        totalAmount = totalAmount
                    )
                }

                if (categoryList.isEmpty()) {
                    Text(
                        text = "Belum ada data ${targetType.lowercase()} pada periode ini.",
                        style = FinTrackType.BodyMd,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                } else {
                    categoryList.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(item.color)
                                )
                                Column {
                                    Text(
                                        text = item.name,
                                        style = FinTrackType.TitleMd,
                                        color = FinTrackColors.OnSurface
                                    )
                                    Text(
                                        text = "${item.percentage}% dari total",
                                        style = FinTrackType.BodySm.copy(fontFeatureSettings = "tnum"),
                                        color = FinTrackColors.OnSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = formatRupiah(item.amount),
                                style = FinTrackType.TitleMd.copy(fontFeatureSettings = "tnum"),
                                color = FinTrackColors.OnSurface
                            )
                        }
                        if (index < categoryList.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }
    }
}
