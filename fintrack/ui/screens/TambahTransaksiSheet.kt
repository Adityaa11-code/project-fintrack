package com.example.fintrack.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fintrack.ui.components.ReceiptImagePreview
import com.example.fintrack.ui.components.SegmentedToggle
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TambahTransaksiSheet(
    proofBitmap: Bitmap?,
    selectedLocation: String?,
    isSaving: Boolean,
    onPickFromCamera: () -> Unit,
    onPickFromGallery: () -> Unit,
    onClearProof: () -> Unit,
    onPickLocationFromMap: () -> Unit,
    onUseCurrentLocation: () -> Unit,
    onClearLocation: () -> Unit,
    onSaveTransaction: (
        title: String,
        amount: Double,
        type: String,
        category: String,
        note: String,
        transactionDate: Date
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isExpense by remember { mutableStateOf(true) }
    var amountDigits by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(Date()) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val categories = remember {
        mutableStateListOf(
            "Makanan",
            "Transport",
            "Belanja",
            "Tagihan",
            "Kesehatan",
            "Hiburan",
            "Edukasi",
            "Travel",
            "Rumah",
            "Hadiah"
        )
    }
    var selectedCategory by remember { mutableStateOf("Makanan") }
    var showNewCategoryRow by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }
    var showProofPickerDialog by remember { mutableStateOf(false) }

    val dateLabel = remember(selectedDate) {
        val todayCal = Calendar.getInstance()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val selCal = Calendar.getInstance().apply { time = selectedDate }

        val fmt = SimpleDateFormat("d MMMM yyyy", Locale("in", "ID"))
        when {
            selCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                    selCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR) -> {
                "Hari ini (${fmt.format(selectedDate)})"
            }
            selCal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
                    selCal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR) -> {
                "Kemarin (${fmt.format(selectedDate)})"
            }
            else -> {
                SimpleDateFormat("EEEE, d MMMM yyyy", Locale("in", "ID")).format(selectedDate)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FinTrackColors.Surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ENTRI BARU",
                        style = FinTrackType.LabelSm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Text(
                        text = "Tambah transaksi",
                        style = FinTrackType.HeadlineLg,
                        color = FinTrackColors.OnSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(1.dp, FinTrackColors.OutlineVariant, CircleShape)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Tutup",
                        tint = FinTrackColors.OnSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Segmented Toggle: Pengeluaran / Pemasukan
            SegmentedToggle(
                leftLabel = "Pengeluaran",
                rightLabel = "Pemasukan",
                isLeftSelected = isExpense,
                onSelectLeft = { isExpense = true },
                onSelectRight = { isExpense = false }
            )

            // Big Centered Amount Input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Jumlah",
                    style = FinTrackType.LabelLg,
                    color = FinTrackColors.OnSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Rp",
                        style = FinTrackType.HeadlineMd,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    BasicTextField(
                        value = amountDigits,
                        onValueChange = { raw ->
                            amountDigits = raw.filter { it.isDigit() }.take(12)
                            validationError = null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = FinTrackType.DisplayLgMobile.copy(
                            color = FinTrackColors.OnSurface,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(FinTrackColors.Primary),
                        decorationBox = { inner ->
                            Box(
                                modifier = Modifier.width(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (amountDigits.isEmpty()) {
                                    Text(
                                        text = "0",
                                        style = FinTrackType.DisplayLgMobile,
                                        color = FinTrackColors.Outline
                                    )
                                }
                                inner()
                            }
                        }
                    )
                }
            }

            // Description Field
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isExpense) "Apa yang kamu beli?" else "Sumber pemasukan",
                    style = FinTrackType.LabelLg,
                    color = FinTrackColors.OnSurfaceVariant
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (isExpense) "cth. Belanja mingguan" else "cth. Gaji bulanan",
                            style = FinTrackType.BodyMd,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FinTrackColors.Primary,
                        unfocusedBorderColor = FinTrackColors.OutlineVariant
                    ),
                    textStyle = FinTrackType.BodyMd,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Tanggal Transaksi Section (Hari Ini, Kemarin, Pilih Tanggal)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tanggal Transaksi",
                    style = FinTrackType.LabelLg,
                    color = FinTrackColors.OnSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FinTrackColors.Surface,
                    border = BorderStroke(1.dp, FinTrackColors.OutlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePickerDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = FinTrackColors.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = dateLabel,
                                style = FinTrackType.BodyMd.copy(fontWeight = FontWeight.Medium),
                                color = FinTrackColors.OnSurface
                            )
                        }
                        Text(
                            text = "Ubah",
                            style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                            color = FinTrackColors.Primary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isToday = isSameDay(selectedDate, Date())
                    val yesterdayDate = remember {
                        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.time
                    }
                    val isYesterday = isSameDay(selectedDate, yesterdayDate)

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isToday) FinTrackColors.PrimaryContainer else FinTrackColors.Surface,
                        border = BorderStroke(1.dp, if (isToday) FinTrackColors.Primary else FinTrackColors.OutlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedDate = Date() }
                    ) {
                        Text(
                            text = "Hari Ini",
                            style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isToday) FinTrackColors.OnPrimaryContainer else FinTrackColors.OnSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isYesterday) FinTrackColors.PrimaryContainer else FinTrackColors.Surface,
                        border = BorderStroke(1.dp, if (isYesterday) FinTrackColors.Primary else FinTrackColors.OutlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedDate = yesterdayDate }
                    ) {
                        Text(
                            text = "Kemarin",
                            style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isYesterday) FinTrackColors.OnPrimaryContainer else FinTrackColors.OnSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isToday && !isYesterday) FinTrackColors.PrimaryContainer else FinTrackColors.Surface,
                        border = BorderStroke(1.dp, if (!isToday && !isYesterday) FinTrackColors.Primary else FinTrackColors.OutlineVariant),
                        modifier = Modifier
                            .weight(1.2f)
                            .clickable { showDatePickerDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = if (!isToday && !isYesterday) FinTrackColors.Primary else FinTrackColors.OnSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Kalender",
                                style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                                color = if (!isToday && !isYesterday) FinTrackColors.OnPrimaryContainer else FinTrackColors.OnSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Category Grid (Expense Only)
            if (isExpense) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Pilih kategori",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurfaceVariant
                    )

                    val gridItems = categories + listOf("__NEW__")
                    gridItems.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { catName ->
                                if (catName == "__NEW__") {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showNewCategoryRow = !showNewCategoryRow }
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    1.dp,
                                                    FinTrackColors.Outline,
                                                    RoundedCornerShape(12.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = "Kategori baru",
                                                tint = FinTrackColors.OnSurface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = "Baru",
                                            style = FinTrackType.BodySm,
                                            color = FinTrackColors.OnSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                } else {
                                    val isSelected = selectedCategory == catName
                                    val visual = resolveCategoryVisual(catName, "Pengeluaran")
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) FinTrackColors.PrimaryContainer else FinTrackColors.Surface
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) FinTrackColors.Primary else FinTrackColors.Surface,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedCategory = catName }
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(visual.background),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = visual.icon,
                                                contentDescription = catName,
                                                tint = visual.foreground,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = catName,
                                            style = FinTrackType.BodySm,
                                            color = if (isSelected) FinTrackColors.OnSurface else FinTrackColors.OnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    if (showNewCategoryRow) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newCategoryInput,
                                onValueChange = { newCategoryInput = it },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = "Nama kategori baru",
                                        style = FinTrackType.BodyMd,
                                        color = FinTrackColors.OnSurfaceVariant
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = FinTrackColors.Primary,
                                    unfocusedBorderColor = FinTrackColors.Primary
                                ),
                                textStyle = FinTrackType.BodyMd,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val trimmed = newCategoryInput.trim()
                                    if (trimmed.isNotEmpty()) {
                                        if (!categories.contains(trimmed)) {
                                            categories.add(trimmed)
                                        }
                                        selectedCategory = trimmed
                                        newCategoryInput = ""
                                        showNewCategoryRow = false
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FinTrackColors.Primary,
                                    contentColor = FinTrackColors.OnPrimary
                                ),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Tambah", style = FinTrackType.LabelLg)
                            }
                        }
                    }
                }
            }

            // Notes Field
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Catatan",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Text(
                        text = "Opsional",
                        style = FinTrackType.BodySm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    minLines = 2,
                    maxLines = 3,
                    placeholder = {
                        Text(
                            text = "Tambahkan catatan singkat...",
                            style = FinTrackType.BodyMd,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FinTrackColors.Primary,
                        unfocusedBorderColor = FinTrackColors.OutlineVariant
                    ),
                    textStyle = FinTrackType.BodyMd,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Location Picker Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lokasi",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Text(
                        text = "Opsional",
                        style = FinTrackType.BodySm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                }

                if (!selectedLocation.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FinTrackColors.PrimaryContainer,
                        border = BorderStroke(1.dp, FinTrackColors.OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = FinTrackColors.Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = selectedLocation,
                                    style = FinTrackType.BodySm,
                                    color = FinTrackColors.OnPrimaryContainer,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Hapus lokasi",
                                tint = FinTrackColors.OnSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { onClearLocation() }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPickLocationFromMap,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, FinTrackColors.OutlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = null,
                            tint = FinTrackColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pilih di Peta",
                            style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                            color = FinTrackColors.OnSurface
                        )
                    }
                    OutlinedButton(
                        onClick = onUseCurrentLocation,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, FinTrackColors.OutlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = FinTrackColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Lokasi Saat Ini",
                            style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                            color = FinTrackColors.OnSurface
                        )
                    }
                }
            }

            // Receipt Upload Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Struk",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Text(
                        text = "Opsional",
                        style = FinTrackType.BodySm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                }

                if (proofBitmap != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReceiptImagePreview(bitmap = proofBitmap)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { showProofPickerDialog = true }) {
                                Text("Ganti foto", color = FinTrackColors.Primary)
                            }
                            TextButton(onClick = onClearProof) {
                                Text("Hapus foto", color = FinTrackColors.Error)
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = FinTrackColors.Surface,
                        border = BorderStroke(1.dp, FinTrackColors.Outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showProofPickerDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(FinTrackColors.IncomeContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoCamera,
                                        contentDescription = null,
                                        tint = FinTrackColors.Income,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Tambah foto struk",
                                        style = FinTrackType.TitleMd,
                                        color = FinTrackColors.OnSurface
                                    )
                                    Text(
                                        text = "Kamera atau Galeri",
                                        style = FinTrackType.BodySm,
                                        color = FinTrackColors.OnSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = FinTrackColors.OnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError!!,
                    style = FinTrackType.BodySm,
                    color = FinTrackColors.Error
                )
            }

            // Primary Save CTA
            Button(
                onClick = {
                    val amountVal = amountDigits.toDoubleOrNull() ?: 0.0
                    val trimmedTitle = title.trim()
                    if (amountVal <= 0.0) {
                        validationError = "Masukkan nominal transaksi lebih dari 0"
                        return@Button
                    }
                    if (trimmedTitle.isEmpty()) {
                        validationError = "Judul atau keterangan transaksi wajib diisi"
                        return@Button
                    }
                    val typeStr = if (isExpense) "Pengeluaran" else "Pemasukan"
                    val catStr = if (isExpense) selectedCategory else "Pemasukan"
                    onSaveTransaction(trimmedTitle, amountVal, typeStr, catStr, note.trim(), selectedDate)
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FinTrackColors.Primary,
                    contentColor = FinTrackColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = FinTrackColors.OnPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = if (isExpense) "Simpan pengeluaran" else "Simpan pemasukan",
                        style = FinTrackType.LabelLg
                    )
                }
            }
        }
    }

    if (showDatePickerDialog) {
        val initialMillis = remember(selectedDate) {
            dateToUtcMillis(selectedDate)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = utcMillisToLocalDate(millis)
                        }
                        showDatePickerDialog = false
                    }
                ) {
                    Text("Pilih", style = FinTrackType.TitleMd, color = FinTrackColors.Primary)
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

    if (showProofPickerDialog) {
        AlertDialog(
            onDismissRequest = { showProofPickerDialog = false },
            containerColor = FinTrackColors.Surface,
            title = {
                Text(
                    text = "Pilih sumber foto struk",
                    style = FinTrackType.HeadlineMd,
                    color = FinTrackColors.OnSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            showProofPickerDialog = false
                            onPickFromCamera()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, FinTrackColors.OutlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = null,
                            tint = FinTrackColors.Primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ambil Foto (Kamera)", color = FinTrackColors.OnSurface)
                    }
                    OutlinedButton(
                        onClick = {
                            showProofPickerDialog = false
                            onPickFromGallery()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, FinTrackColors.OutlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = null,
                            tint = FinTrackColors.Primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pilih dari Galeri", color = FinTrackColors.OnSurface)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProofPickerDialog = false }) {
                    Text("Batal", color = FinTrackColors.OnSurfaceVariant)
                }
            }
        )
    }
}
