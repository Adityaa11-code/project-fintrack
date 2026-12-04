package com.example.fintrack.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.fintrack.Transaction
import com.example.fintrack.ui.theme.FinTrackColors
import com.example.fintrack.ui.theme.FinTrackType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class MainTab {
    BERANDA,
    ANALITIK,
    AKTIVITAS,
    PENGATURAN
}

data class CategoryVisual(
    val name: String,
    val icon: ImageVector,
    val foreground: Color,
    val background: Color
)

data class DonutSlice(
    val label: String,
    val value: Double,
    val color: Color
)

fun formatRupiah(amount: Double, includeSign: Boolean = false, isIncome: Boolean = true): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    val formatted = "Rp${formatter.format(abs(amount))}"
    return if (!includeSign) {
        formatted
    } else if (isIncome) {
        "+$formatted"
    } else {
        "-$formatted"
    }
}

fun formatRelativeDate(date: Date): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { time = date }
    val timeFormat = SimpleDateFormat("HH:mm", Locale("in", "ID"))
    val dateFormat = SimpleDateFormat("dd MMM", Locale("in", "ID"))

    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)

    return when {
        sameYear && dayDiff == 0 -> "Hari ini, ${timeFormat.format(date)}"
        sameYear && dayDiff == 1 -> "Kemarin, ${timeFormat.format(date)}"
        else -> "${dateFormat.format(date)}, ${timeFormat.format(date)}"
    }
}

fun getGreetingPrefix(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour in 4..10 -> "Selamat pagi"
        hour in 11..14 -> "Selamat siang"
        hour in 15..17 -> "Selamat sore"
        else -> "Selamat malam"
    }
}

fun getInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "FT"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

fun resolveCategoryVisual(category: String?, type: String): CategoryVisual {
    if (type == "Pemasukan") {
        return CategoryVisual(
            name = category?.ifBlank { "Pemasukan" } ?: "Pemasukan",
            icon = Icons.Filled.Work,
            foreground = FinTrackColors.Income,
            background = FinTrackColors.IncomeContainer
        )
    }

    val normalized = category?.lowercase(Locale.ROOT)?.trim().orEmpty()
    return when {
        normalized.contains("makan") || normalized.contains("minum") || normalized.contains("food") -> CategoryVisual(
            name = category ?: "Makanan",
            icon = Icons.Filled.Restaurant,
            foreground = FinTrackColors.CatFood,
            background = FinTrackColors.CatFoodBg
        )
        normalized.contains("transport") || normalized.contains("bensin") || normalized.contains("ojek") -> CategoryVisual(
            name = category ?: "Transportasi",
            icon = Icons.Filled.DirectionsCar,
            foreground = FinTrackColors.CatTransport,
            background = FinTrackColors.CatTransportBg
        )
        normalized.contains("belanja") || normalized.contains("shop") -> CategoryVisual(
            name = category ?: "Belanja",
            icon = Icons.Filled.ShoppingCart,
            foreground = FinTrackColors.CatShopping,
            background = FinTrackColors.CatShoppingBg
        )
        normalized.contains("tagihan") || normalized.contains("utilitas") || normalized.contains("bill") || normalized.contains("listrik") -> CategoryVisual(
            name = category ?: "Tagihan",
            icon = Icons.Filled.ReceiptLong,
            foreground = FinTrackColors.CatBills,
            background = FinTrackColors.CatBillsBg
        )
        normalized.contains("kesehatan") || normalized.contains("sehat") || normalized.contains("obat") -> CategoryVisual(
            name = category ?: "Kesehatan",
            icon = Icons.Filled.Favorite,
            foreground = FinTrackColors.Income,
            background = FinTrackColors.IncomeContainer
        )
        normalized.contains("hiburan") || normalized.contains("game") -> CategoryVisual(
            name = category ?: "Hiburan",
            icon = Icons.Filled.SportsEsports,
            foreground = FinTrackColors.CatBills,
            background = FinTrackColors.CatBillsBg
        )
        normalized.contains("edukasi") || normalized.contains("pendidikan") || normalized.contains("buku") -> CategoryVisual(
            name = category ?: "Edukasi",
            icon = Icons.Filled.School,
            foreground = FinTrackColors.CatShopping,
            background = FinTrackColors.CatShoppingBg
        )
        normalized.contains("travel") || normalized.contains("libur") || normalized.contains("wisata") -> CategoryVisual(
            name = category ?: "Travel",
            icon = Icons.Filled.Flight,
            foreground = FinTrackColors.CatFood,
            background = FinTrackColors.CatFoodBg
        )
        normalized.contains("rumah") || normalized.contains("kos") || normalized.contains("sewa") -> CategoryVisual(
            name = category ?: "Rumah",
            icon = Icons.Filled.Home,
            foreground = FinTrackColors.CatTransport,
            background = FinTrackColors.CatTransportBg
        )
        normalized.contains("hadiah") || normalized.contains("kado") -> CategoryVisual(
            name = category ?: "Hadiah",
            icon = Icons.Filled.CardGiftcard,
            foreground = FinTrackColors.CatShopping,
            background = FinTrackColors.CatShoppingBg
        )
        else -> CategoryVisual(
            name = category?.ifBlank { "Lainnya" } ?: "Lainnya",
            icon = Icons.Filled.AccountBalanceWallet,
            foreground = FinTrackColors.Primary,
            background = FinTrackColors.PrimaryContainer
        )
    }
}

@Composable
fun SegmentedToggle(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FinTrackColors.SurfaceContainer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val leftModifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (isLeftSelected) {
                    Modifier
                        .shadow(1.dp, RoundedCornerShape(8.dp))
                        .background(FinTrackColors.Surface)
                } else {
                    Modifier
                }
            )
            .clickable { onSelectLeft() }
            .padding(vertical = 10.dp)

        Box(modifier = leftModifier, contentAlignment = Alignment.Center) {
            Text(
                text = leftLabel,
                style = FinTrackType.LabelLg,
                color = if (isLeftSelected) FinTrackColors.Primary else FinTrackColors.OnSurface
            )
        }

        val rightModifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (!isLeftSelected) {
                    Modifier
                        .shadow(1.dp, RoundedCornerShape(8.dp))
                        .background(FinTrackColors.Surface)
                } else {
                    Modifier
                }
            )
            .clickable { onSelectRight() }
            .padding(vertical = 10.dp)

        Box(modifier = rightModifier, contentAlignment = Alignment.Center) {
            Text(
                text = rightLabel,
                style = FinTrackType.LabelLg,
                color = if (!isLeftSelected) FinTrackColors.Primary else FinTrackColors.OnSurface
            )
        }
    }
}

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    totalAmount: Double,
    size: Dp = 192.dp,
    strokeWidth: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val total = slices.sumOf { it.value }
            if (total <= 0.0 || slices.isEmpty()) {
                drawArc(
                    color = FinTrackColors.SurfaceContainerHigh,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                )
            } else {
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = ((slice.value / total) * 360.0).toFloat()
                    if (sweep > 0f) {
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Total",
                style = FinTrackType.BodySm,
                color = FinTrackColors.OnSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatRupiah(totalAmount),
                style = FinTrackType.BodyMd.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = FinTrackColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TransactionRowItem(
    transaction: Transaction,
    onClick: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isIncome = transaction.type == "Pemasukan"
    val visual = resolveCategoryVisual(transaction.category, transaction.type)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(transaction) }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(visual.background),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = visual.name,
                    tint = visual.foreground,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = transaction.title,
                        style = FinTrackType.TitleMd,
                        color = FinTrackColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (transaction.proofImage != null) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(FinTrackColors.CatReceiptBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoCamera,
                                contentDescription = "Ada foto struk",
                                tint = FinTrackColors.CatReceiptFg,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    if (!transaction.location.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(FinTrackColors.PrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Ada lokasi",
                                tint = FinTrackColors.Primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                val subtitleCategory = if (isIncome) "Pemasukan" else visual.name
                Text(
                    text = "$subtitleCategory · ${formatRelativeDate(transaction.date)}",
                    style = FinTrackType.BodySm,
                    color = FinTrackColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = formatRupiah(transaction.amount, includeSign = true, isIncome = isIncome),
            style = FinTrackType.TitleMd.copy(fontFeatureSettings = "tnum"),
            color = if (isIncome) FinTrackColors.Income else FinTrackColors.OnSurface
        )
    }
}

@Composable
fun FinTrackBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = FinTrackColors.Surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = FinTrackColors.OutlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = "Beranda",
                    selected = activeTab == MainTab.BERANDA,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = { onSelectTab(MainTab.BERANDA) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Analitik",
                    selected = activeTab == MainTab.ANALITIK,
                    selectedIcon = Icons.Filled.BarChart,
                    unselectedIcon = Icons.Outlined.BarChart,
                    onClick = { onSelectTab(MainTab.ANALITIK) },
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = (-16).dp)
                            .size(52.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(FinTrackColors.Primary)
                            .border(4.dp, FinTrackColors.Surface, CircleShape)
                            .clickable { onAddClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tambah transaksi",
                            tint = FinTrackColors.OnPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                BottomNavItem(
                    label = "Aktivitas",
                    selected = activeTab == MainTab.AKTIVITAS,
                    selectedIcon = Icons.Filled.AccountBalanceWallet,
                    unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                    onClick = { onSelectTab(MainTab.AKTIVITAS) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Pengaturan",
                    selected = activeTab == MainTab.PENGATURAN,
                    selectedIcon = Icons.Filled.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                    onClick = { onSelectTab(MainTab.PENGATURAN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) FinTrackColors.Primary else FinTrackColors.OnSurfaceVariant
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = FinTrackType.LabelSm,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
fun TransactionDetailDialog(
    transaction: Transaction,
    onDismiss: () -> Unit
) {
    val isIncome = transaction.type == "Pemasukan"
    val visual = resolveCategoryVisual(transaction.category, transaction.type)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = FinTrackColors.Surface,
            border = BorderStroke(1.dp, FinTrackColors.OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(visual.background),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = visual.icon,
                                contentDescription = null,
                                tint = visual.foreground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = transaction.title,
                                style = FinTrackType.TitleLg,
                                color = FinTrackColors.OnSurface
                            )
                            Text(
                                text = "${if (isIncome) "Pemasukan" else visual.name} · ${formatRelativeDate(transaction.date)}",
                                style = FinTrackType.BodySm,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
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

                Text(
                    text = formatRupiah(transaction.amount, includeSign = true, isIncome = isIncome),
                    style = FinTrackType.HeadlineLg.copy(fontFeatureSettings = "tnum"),
                    color = if (isIncome) FinTrackColors.Income else FinTrackColors.OnSurface
                )

                if (transaction.note.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(FinTrackColors.SurfaceDim)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Catatan",
                            style = FinTrackType.LabelSm,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                        Text(
                            text = transaction.note,
                            style = FinTrackType.BodyMd,
                            color = FinTrackColors.OnSurface
                        )
                    }
                }

                if (!transaction.location.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(FinTrackColors.PrimaryContainer)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Lokasi",
                            tint = FinTrackColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = transaction.location,
                            style = FinTrackType.BodySm,
                            color = FinTrackColors.OnPrimaryContainer
                        )
                    }
                }

                if (transaction.proofImage != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Foto Bukti / Struk",
                            style = FinTrackType.LabelLg,
                            color = FinTrackColors.OnSurfaceVariant
                        )
                        ReceiptImagePreview(bitmap = transaction.proofImage)
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptImagePreview(bitmap: Bitmap, modifier: Modifier = Modifier) {
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "Foto struk transaksi",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, FinTrackColors.OutlineVariant, RoundedCornerShape(14.dp))
    )
}
