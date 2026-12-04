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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fintrack.ui.components.formatRupiah
import com.example.fintrack.ui.components.getInitials
import com.example.fintrack.ui.theme.FinTrackColors
import com.example.fintrack.ui.theme.FinTrackType

@Composable
fun PengaturanScreen(
    username: String,
    email: String,
    monthlyBudget: Double,
    weeklySummaryEnabled: Boolean,
    onUpdateBudget: (Double) -> Unit,
    onToggleWeeklySummary: (Boolean) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FinTrackColors.SurfaceDim),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "PREFERENSI",
                    style = FinTrackType.LabelSm,
                    color = FinTrackColors.OnSurfaceVariant
                )
                Text(
                    text = "Pengaturan",
                    style = FinTrackType.HeadlineLg,
                    color = FinTrackColors.OnSurface
                )
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }

        // Profile Identity Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(FinTrackColors.Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getInitials(username),
                        style = FinTrackType.TitleLg,
                        color = FinTrackColors.OnPrimary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = username,
                        style = FinTrackType.HeadlineMd,
                        color = FinTrackColors.OnSurface
                    )
                    Text(
                        text = email.ifBlank { "Akun personal" },
                        style = FinTrackType.BodyMd,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }

        // Preferences List
        item {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .padding(horizontal = 20.dp)
            ) {
                PreferenceRow(
                    title = "Mata uang",
                    subtitle = "Rupiah Indonesia (IDR)",
                    onClick = {}
                )
                HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)

                PreferenceRow(
                    title = "Anggaran bulanan",
                    subtitle = formatRupiah(monthlyBudget),
                    onClick = { showBudgetDialog = true }
                )
                HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)

                PreferenceRow(
                    title = "Penyimpanan struk",
                    subtitle = "Cloud Firestore & Perangkat",
                    onClick = { showStorageDialog = true }
                )
                HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Notifikasi",
                            style = FinTrackType.TitleMd,
                            color = FinTrackColors.OnSurface
                        )
                        Text(
                            text = if (weeklySummaryEnabled) "Ringkasan mingguan aktif" else "Nonaktif",
                            style = FinTrackType.BodySm,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                    }
                    Switch(
                        checked = weeklySummaryEnabled,
                        onCheckedChange = onToggleWeeklySummary,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = FinTrackColors.OnPrimary,
                            checkedTrackColor = FinTrackColors.Primary
                        )
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }

        // Logout Row
        item {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .clickable { showLogoutDialog = true }
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Keluar dari akun",
                        style = FinTrackType.TitleMd,
                        color = FinTrackColors.Error
                    )
                    Text(
                        text = "Sesi Firebase akan diakhiri dengan aman",
                        style = FinTrackType.BodySm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Keluar",
                    tint = FinTrackColors.Error,
                    modifier = Modifier.size(20.dp)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }
    }

    if (showBudgetDialog) {
        var budgetText by remember { mutableStateOf(monthlyBudget.toLong().toString()) }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = FinTrackColors.Surface,
            title = {
                Text(
                    text = "Atur anggaran bulanan",
                    style = FinTrackType.HeadlineMd,
                    color = FinTrackColors.OnSurface
                )
            },
            text = {
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { raw -> budgetText = raw.filter { it.isDigit() }.take(12) },
                    singleLine = true,
                    prefix = { Text("Rp ", style = FinTrackType.BodyMd) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FinTrackColors.Primary,
                        unfocusedBorderColor = FinTrackColors.OutlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val value = budgetText.toDoubleOrNull()
                        if (value != null && value > 0) {
                            onUpdateBudget(value)
                        }
                        showBudgetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinTrackColors.Primary)
                ) {
                    Text("Simpan", color = FinTrackColors.OnPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("Batal", color = FinTrackColors.OnSurfaceVariant)
                }
            }
        )
    }

    if (showStorageDialog) {
        AlertDialog(
            onDismissRequest = { showStorageDialog = false },
            containerColor = FinTrackColors.Surface,
            title = {
                Text(
                    text = "Penyimpanan struk",
                    style = FinTrackType.HeadlineMd,
                    color = FinTrackColors.OnSurface
                )
            },
            text = {
                Text(
                    text = "Foto struk dikompresi otomatis dan disimpan aman di koleksi transactions pada Cloud Firestore akun FinTrack kamu.",
                    style = FinTrackType.BodyMd,
                    color = FinTrackColors.OnSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showStorageDialog = false }) {
                    Text("Mengerti", color = FinTrackColors.Primary)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = FinTrackColors.Surface,
            title = {
                Text(
                    text = "Keluar dari FinTrack?",
                    style = FinTrackType.HeadlineMd,
                    color = FinTrackColors.OnSurface
                )
            },
            text = {
                Text(
                    text = "Data transaksi kamu tetap tersimpan aman di Firebase dan akan muncul lagi saat masuk kembali.",
                    style = FinTrackType.BodyMd,
                    color = FinTrackColors.OnSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FinTrackColors.Error)
                ) {
                    Text("Keluar", color = FinTrackColors.OnError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = FinTrackColors.OnSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun PreferenceRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = FinTrackType.TitleMd,
                color = FinTrackColors.OnSurface
            )
            Text(
                text = subtitle,
                style = FinTrackType.BodySm.copy(fontFeatureSettings = "tnum"),
                color = FinTrackColors.OnSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = FinTrackColors.OnSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
