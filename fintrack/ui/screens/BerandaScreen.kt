package com.example.fintrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fintrack.AiAnalyzer
import com.example.fintrack.Transaction
import com.example.fintrack.ui.components.DonutChart
import com.example.fintrack.ui.components.DonutSlice
import com.example.fintrack.ui.components.TransactionRowItem
import com.example.fintrack.ui.components.formatRupiah
import com.example.fintrack.ui.components.getGreetingPrefix
import com.example.fintrack.ui.components.resolveCategoryVisual
import com.example.fintrack.ui.theme.FinTrackColors
import com.example.fintrack.ui.theme.FinTrackType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CategoryBreakdown(
    val name: String,
    val amount: Double,
    val color: Color,
    val percentage: Int
)

private data class AiChatMessage(
    val text: String,
    val isUser: Boolean
)

@Composable
fun BerandaScreen(
    username: String,
    transactions: List<Transaction>,
    monthlyBudget: Double,
    onSeeAnalyticsClick: () -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAiSheet by remember { mutableStateOf(false) }

    val txList = transactions.toList()

    val nowCalendar = remember { Calendar.getInstance() }
    val currentMonth = nowCalendar.get(Calendar.MONTH)
    val currentYear = nowCalendar.get(Calendar.YEAR)
    val monthHeader = remember {
        SimpleDateFormat("MMMM yyyy", Locale("in", "ID")).format(Date()).uppercase(Locale("in", "ID"))
    }

    val monthlyTransactions = remember(txList) {
        txList.filter {
            val c = Calendar.getInstance().apply { time = it.date }
            c.get(Calendar.MONTH) == currentMonth && c.get(Calendar.YEAR) == currentYear
        }
    }

    val totalIncomeAll = remember(txList) {
        txList.filter { it.type.equals("Pemasukan", ignoreCase = true) }.sumOf { it.amount }
    }
    val totalExpenseAll = remember(txList) {
        txList.filter { it.type.equals("Pengeluaran", ignoreCase = true) }.sumOf { it.amount }
    }
    val currentBalance = totalIncomeAll - totalExpenseAll

    val monthlyIncome = remember(monthlyTransactions) {
        monthlyTransactions.filter { it.type.equals("Pemasukan", ignoreCase = true) }.sumOf { it.amount }
    }
    val monthlyExpense = remember(monthlyTransactions) {
        monthlyTransactions.filter { it.type.equals("Pengeluaran", ignoreCase = true) }.sumOf { it.amount }
    }

    val analyzer = remember(txList) { AiAnalyzer(txList) }
    val aiAdvice = remember(analyzer) { analyzer.getAiAdvice() }
    val monthPrediction = remember(analyzer) { analyzer.predictEndOfMonthExpense() }

    var summaryFilter by remember { mutableStateOf("Semua") }

    val activeExpenseList = remember(txList, monthlyTransactions, summaryFilter) {
        if (summaryFilter == "Bulan ini") {
            monthlyTransactions.filter { it.type.equals("Pengeluaran", ignoreCase = true) }
        } else {
            txList.filter { it.type.equals("Pengeluaran", ignoreCase = true) }
        }
    }

    val spendingBreakdown = remember(activeExpenseList) {
        val total = activeExpenseList.sumOf { it.amount }
        if (activeExpenseList.isEmpty() || total <= 0.0) {
            emptyList()
        } else {
            activeExpenseList.groupBy { it.category.ifBlank { "Lainnya" } }
                .map { (cat, list) ->
                    val sum = list.sumOf { it.amount }
                    val visual = resolveCategoryVisual(cat, "Pengeluaran")
                    CategoryBreakdown(
                        name = cat,
                        amount = sum,
                        color = visual.foreground,
                        percentage = ((sum / total) * 100.0).toInt().coerceAtLeast(1)
                    )
                }
                .sortedByDescending { it.amount }
                .take(5)
        }
    }

    val snapshotTotal = remember(activeExpenseList) {
        activeExpenseList.sumOf { it.amount }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FinTrackColors.SurfaceDim),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Top Section (White Surface)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 20.dp)
            ) {
                // Greeting Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = monthHeader,
                            style = FinTrackType.LabelSm,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                        Text(
                            text = "${getGreetingPrefix()}, $username",
                            style = FinTrackType.HeadlineLg,
                            color = FinTrackColors.OnSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.dp, FinTrackColors.OutlineVariant, CircleShape)
                            .background(FinTrackColors.Surface)
                            .clickable { showAiSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Pengingat & AI Financial Advisor",
                            tint = FinTrackColors.OnSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 9.dp, end = 9.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(FinTrackColors.Expense)
                                .border(1.5.dp, FinTrackColors.Surface, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Hero Balance Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FinTrackColors.Primary)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val ringCenter = Offset(size.width * 0.85f, size.height * 0.32f)
                        listOf(115.dp, 76.dp, 40.dp).forEach { radius ->
                            drawCircle(
                                color = Color.White.copy(alpha = 0.16f),
                                radius = radius.toPx(),
                                center = ringCenter,
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }
                        drawCircle(
                            color = Color(0xFFFFEEE1).copy(alpha = 0.85f),
                            radius = 4.5.dp.toPx(),
                            center = Offset(size.width * 0.62f, size.height * 0.26f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.65f),
                            radius = 2.5.dp.toPx(),
                            center = Offset(size.width * 0.86f, size.height * 0.78f)
                        )
                    }

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Saldo tersedia",
                            style = FinTrackType.BodyMd,
                            color = FinTrackColors.OnPrimary.copy(alpha = 0.82f)
                        )
                        Text(
                            text = (if (currentBalance < 0) "-" else "") + formatRupiah(currentBalance),
                            style = FinTrackType.DisplayLgMobile,
                            color = FinTrackColors.OnPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (monthlyBudget > 0 && monthlyExpense > monthlyBudget) {
                                "Pengeluaran melebihi anggaran bulanan"
                            } else {
                                "Keuanganmu terkendali bulan ini"
                            },
                            style = FinTrackType.BodySm,
                            color = FinTrackColors.OnPrimary.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Income & Expense Summary Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryStatCard(
                        label = "Pemasukan",
                        amount = if (monthlyIncome > 0) monthlyIncome else totalIncomeAll,
                        subtitle = if (monthlyIncome > 0) "Bulan ini" else "Total tercatat",
                        isIncome = true,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = "Pengeluaran",
                        amount = if (monthlyExpense > 0) monthlyExpense else totalExpenseAll,
                        subtitle = if (monthlyExpense > 0) "Bulan ini" else "Total tercatat",
                        isIncome = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }

        // Spending Snapshot Section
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
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "RINGKASAN",
                            style = FinTrackType.LabelSm,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                        Text(
                            text = "Ringkasan pengeluaran",
                            style = FinTrackType.HeadlineMd,
                            color = FinTrackColors.OnSurface
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSeeAnalyticsClick() }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Lihat analitik",
                            style = FinTrackType.LabelLg,
                            color = FinTrackColors.Primary
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = FinTrackColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isSemua = summaryFilter == "Semua"
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSemua) FinTrackColors.PrimaryContainer else FinTrackColors.Surface,
                        border = BorderStroke(1.dp, if (isSemua) FinTrackColors.Primary else FinTrackColors.OutlineVariant),
                        modifier = Modifier.clickable { summaryFilter = "Semua" }
                    ) {
                        Text(
                            text = "Semua Transaksi",
                            style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSemua) FinTrackColors.OnPrimaryContainer else FinTrackColors.OnSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    val isBulanIni = summaryFilter == "Bulan ini"
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isBulanIni) FinTrackColors.PrimaryContainer else FinTrackColors.Surface,
                        border = BorderStroke(1.dp, if (isBulanIni) FinTrackColors.Primary else FinTrackColors.OutlineVariant),
                        modifier = Modifier.clickable { summaryFilter = "Bulan ini" }
                    ) {
                        Text(
                            text = "Bulan Ini",
                            style = FinTrackType.BodySm.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isBulanIni) FinTrackColors.OnPrimaryContainer else FinTrackColors.OnSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DonutChart(
                        slices = spendingBreakdown.map { DonutSlice(it.name, it.amount, it.color) },
                        totalAmount = snapshotTotal
                    )
                }

                if (spendingBreakdown.isEmpty()) {
                    Text(
                        text = "Belum ada pengeluaran tercatat. Tekan tombol + untuk mulai mencatat.",
                        style = FinTrackType.BodyMd,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                } else {
                    val maxCategoryAmount = spendingBreakdown.maxOf { it.amount }.coerceAtLeast(1.0)
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        spendingBreakdown.forEach { item ->
                            val ratio = (item.amount / maxCategoryAmount).toFloat().coerceIn(0.05f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(item.color)
                                        )
                                        Text(
                                            text = item.name,
                                            style = FinTrackType.BodyMd,
                                            color = FinTrackColors.OnSurface
                                        )
                                    }
                                    Text(
                                        text = formatRupiah(item.amount),
                                        style = FinTrackType.TitleMd.copy(fontFeatureSettings = "tnum"),
                                        color = FinTrackColors.OnSurface
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(FinTrackColors.SurfaceContainer)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(item.color)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
        }

        // Recent Transactions Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinTrackColors.Surface)
                    .padding(horizontal = 20.dp)
                    .padding(top = 24.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "AKTIVITAS",
                        style = FinTrackType.LabelSm,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                    Text(
                        text = "Transaksi terbaru",
                        style = FinTrackType.HeadlineMd,
                        color = FinTrackColors.OnSurface
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSeeAllTransactionsClick() }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Lihat semua",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.Primary
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = FinTrackColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        val recent = transactions.take(5)
        if (recent.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FinTrackColors.Surface)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = "Belum ada transaksi. Tambahkan pemasukan atau pengeluaran pertamamu.",
                        style = FinTrackType.BodyMd,
                        color = FinTrackColors.OnSurfaceVariant
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            }
        } else {
            itemsIndexed(recent, key = { idx, item -> item.id.ifBlank { "recent_$idx" } }) { index, tx ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FinTrackColors.Surface)
                        .padding(horizontal = 20.dp)
                ) {
                    TransactionRowItem(
                        transaction = tx,
                        onClick = onTransactionClick
                    )
                    if (index < recent.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
                    }
                }
            }
            item {
                HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            }
        }
    }

    if (showAiSheet) {
        AiAdvisorBottomSheet(
            aiAdvice = aiAdvice,
            monthPrediction = monthPrediction,
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            currentBalance = currentBalance,
            onDismiss = { showAiSheet = false }
        )
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    amount: Double,
    subtitle: String,
    isIncome: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = FinTrackColors.Surface,
        border = BorderStroke(1.dp, FinTrackColors.OutlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isIncome) FinTrackColors.IncomeContainer else FinTrackColors.ExpenseContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIncome) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                        contentDescription = label,
                        tint = if (isIncome) FinTrackColors.Income else FinTrackColors.Expense,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = FinTrackType.BodyMd,
                    color = FinTrackColors.OnSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = formatRupiah(amount),
                    style = FinTrackType.HeadlineMd.copy(fontFeatureSettings = "tnum"),
                    color = FinTrackColors.OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = FinTrackType.BodySm,
                    color = FinTrackColors.OnSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AiAdvisorBottomSheet(
    aiAdvice: String,
    monthPrediction: Double,
    monthlyIncome: Double,
    monthlyExpense: Double,
    currentBalance: Double,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val messages = remember {
        mutableStateListOf(
            AiChatMessage(
                text = "Halo! Ada yang ingin diatur dari pemasukan atau pengeluaranmu bulan ini?",
                isUser = false
            )
        )
    }
    var inputText by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()

    fun buildReply(prompt: String): String {
        val lower = prompt.lowercase(Locale.ROOT)
        return when {
            lower.contains("makan") -> {
                val safeFoodCap = if (monthlyIncome > 0) monthlyIncome * 0.15 else 1800000.0
                "Saran AI: Usahakan pengeluaran makanan tidak melebihi ${formatRupiah(safeFoodCap)}/bulan agar saldo tetap aman di atas ${formatRupiah((currentBalance * 0.7).coerceAtLeast(0.0))}."
            }
            lower.contains("gaji") || lower.contains("alokasi") || lower.contains("pemasukan") -> {
                if (monthlyIncome > 0) {
                    "Dari pemasukan ${formatRupiah(monthlyIncome)} bulan ini, coba alokasikan 50% kebutuhan (${formatRupiah(monthlyIncome * 0.5)}), 30% gaya hidup (${formatRupiah(monthlyIncome * 0.3)}), dan 20% tabungan (${formatRupiah(monthlyIncome * 0.2)})."
                } else {
                    "Catat dulu pemasukan bulan ini supaya AI bisa menghitung pembagian 50/30/20 secara otomatis untukmu."
                }
            }
            lower.contains("prediksi") || lower.contains("akhir bulan") -> {
                if (monthPrediction > 0) {
                    "Berdasarkan pola pengeluaranmu bulan ini, proyeksi total pengeluaran hingga akhir bulan sekitar ${formatRupiah(monthPrediction)}."
                } else {
                    "Minimal butuh 3 hari transaksi pengeluaran di bulan ini untuk menghitung prediksi regresi akhir bulan."
                }
            }
            else -> {
                "Saat ini pengeluaran bulan ini ${formatRupiah(monthlyExpense)} dari pemasukan ${formatRupiah(monthlyIncome)}. $aiAdvice"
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FinTrackColors.PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = FinTrackColors.Primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "PENGINGAT & ASISTEN",
                            style = FinTrackType.LabelSm,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                        Text(
                            text = "AI Financial Advisor",
                            style = FinTrackType.HeadlineMd,
                            color = FinTrackColors.OnSurface
                        )
                    }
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
                        contentDescription = "Tutup AI Advisor",
                        tint = FinTrackColors.OnSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Pengingat AI Card (powered by AiAnalyzer)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = FinTrackColors.PrimaryContainer,
                border = BorderStroke(1.dp, FinTrackColors.OutlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = FinTrackColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Pengingat pengeluaran & pemasukan",
                            style = FinTrackType.TitleMd,
                            color = FinTrackColors.OnSurface
                        )
                        Text(
                            text = aiAdvice + if (monthPrediction > 0) " Estimasi akhir bulan: ${formatRupiah(monthPrediction)}." else "",
                            style = FinTrackType.BodySm,
                            color = FinTrackColors.OnSurface
                        )
                    }
                }
            }

            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 90.dp, max = 200.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(messages) { _, msg ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (msg.isUser) FinTrackColors.Primary else FinTrackColors.SurfaceContainer
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = FinTrackType.BodySm,
                                color = if (msg.isUser) FinTrackColors.OnPrimary else FinTrackColors.OnSurface
                            )
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Atur budget makan", "Alokasi gaji", "Prediksi akhir bulan").forEach { prompt ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(FinTrackColors.SurfaceDim)
                            .border(1.dp, FinTrackColors.OutlineVariant, CircleShape)
                            .clickable {
                                messages.add(AiChatMessage(prompt, isUser = true))
                                messages.add(AiChatMessage(buildReply(prompt), isUser = false))
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = prompt,
                            style = FinTrackType.BodySm,
                            color = FinTrackColors.OnSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Tanya AI atur keuangan...",
                            style = FinTrackType.BodyMd,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FinTrackColors.Primary,
                        unfocusedBorderColor = FinTrackColors.OutlineVariant
                    ),
                    textStyle = FinTrackType.BodyMd,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(FinTrackColors.Primary)
                        .clickable {
                            val trimmed = inputText.trim()
                            if (trimmed.isNotEmpty()) {
                                messages.add(AiChatMessage(trimmed, isUser = true))
                                inputText = ""
                                messages.add(AiChatMessage(buildReply(trimmed), isUser = false))
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Kirim pesan",
                        tint = FinTrackColors.OnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
