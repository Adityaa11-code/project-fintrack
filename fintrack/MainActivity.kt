package com.example.fintrack

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.example.fintrack.ui.components.FinTrackBottomBar
import com.example.fintrack.ui.components.MainTab
import com.example.fintrack.ui.components.TransactionDetailDialog
import com.example.fintrack.ui.screens.AnalitikScreen
import com.example.fintrack.ui.screens.BerandaScreen
import com.example.fintrack.ui.screens.DaftarScreen
import com.example.fintrack.ui.screens.LupaPasswordScreen
import com.example.fintrack.ui.screens.MasukScreen
import com.example.fintrack.ui.screens.PengaturanScreen
import com.example.fintrack.ui.screens.TambahTransaksiSheet
import com.example.fintrack.ui.screens.TransaksiScreen
import com.example.fintrack.ui.theme.FinTrackColors
import com.example.fintrack.ui.theme.FinTrackTheme
import java.io.ByteArrayOutputStream
import java.util.Date
import java.util.Locale

data class Transaction(
    val id: String,
    val title: String,
    val amount: Double,
    val date: Date,
    val note: String,
    val type: String, // "Pemasukan" or "Pengeluaran"
    val category: String = "Lain-lain",
    val proofImage: Bitmap? = null,
    val location: String? = null
)

private enum class AuthRoute {
    MASUK,
    DAFTAR,
    LUPA_PASSWORD
}

class MainActivity : ComponentActivity() {

    private val transactions = mutableStateListOf<Transaction>()

    private var isLoggedIn by mutableStateOf(false)
    private var authRoute by mutableStateOf(AuthRoute.MASUK)
    private var authLoading by mutableStateOf(false)
    private var authError by mutableStateOf<String?>(null)

    private var username by mutableStateOf("User")
    private var userEmail by mutableStateOf("")
    private var monthlyBudget by mutableDoubleStateOf(15_000_000.0)
    private var weeklySummaryEnabled by mutableStateOf(true)

    private var activeTab by mutableStateOf(MainTab.BERANDA)
    private var showAddTransactionSheet by mutableStateOf(false)
    private var isSavingTransaction by mutableStateOf(false)
    private var selectedTransactionForDetail by mutableStateOf<Transaction?>(null)

    private var draftProofBitmap by mutableStateOf<Bitmap?>(null)
    private var draftLocationString by mutableStateOf<String?>(null)

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            draftProofBitmap = bitmap
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            showToast("Izin kamera diperlukan untuk memotret struk")
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = decodeUriToBitmap(uri)
            if (bitmap != null) {
                draftProofBitmap = bitmap
            } else {
                showToast("Gagal memuat gambar dari galeri")
            }
        }
    }

    private val mapsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val address = result.data?.getStringExtra("address")
            if (!address.isNullOrBlank()) {
                draftLocationString = address
            }
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCurrentDeviceLocation()
        } else {
            showToast("Izin lokasi ditolak")
        }
    }

    @Suppress("DEPRECATION")
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken != null) {
                    ApiClient.loginWithGoogleIdToken(idToken) { response ->
                        authLoading = false
                        if (response.status == "success" && response.data != null) {
                            completeAuthSession(response.data, "Selamat datang, ${response.data.username}!")
                        } else {
                            authError = response.message ?: "Gagal masuk dengan Google"
                        }
                    }
                } else {
                    authLoading = false
                    authError = "Token Google tidak tersedia. Periksa Web Client ID di Firebase Console."
                }
            } catch (e: ApiException) {
                authLoading = false
                authError = "Google Sign-In gagal (kode ${e.statusCode}). Pastikan SHA-1 & Google Sign-In aktif di Firebase Console."
            }
        } else {
            authLoading = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )

        val prefs = getSharedPreferences("FinTrackPrefs", MODE_PRIVATE)
        monthlyBudget = prefs.getFloat("monthly_budget", 15_000_000f).toDouble()
        weeklySummaryEnabled = prefs.getBoolean("weekly_summary", true)

        loadTransactionsFromLocalCache()

        val currentUser = ApiClient.auth.currentUser
        if (currentUser != null) {
            isLoggedIn = true
            userEmail = currentUser.email.orEmpty()
            username = prefs.getString("username", null)
                ?: currentUser.email?.substringBefore("@")
                ?: "User"
            fetchTransactionsFromApi()
        }

        setContent {
            FinTrackTheme {
                FinTrackAppContent()
            }
        }
    }

    @Composable
    private fun FinTrackAppContent() {
        if (!isLoggedIn) {
            when (authRoute) {
                AuthRoute.MASUK -> {
                    MasukScreen(
                        isLoading = authLoading,
                        errorMessage = authError,
                        onLoginSubmit = { email, password -> performLogin(email, password) },
                        onGoogleClick = { performGoogleSignIn() },
                        onForgotPasswordClick = {
                            authError = null
                            authRoute = AuthRoute.LUPA_PASSWORD
                        },
                        onNavigateToRegister = {
                            authError = null
                            authRoute = AuthRoute.DAFTAR
                        }
                    )
                }

                AuthRoute.DAFTAR -> {
                    DaftarScreen(
                        isLoading = authLoading,
                        errorMessage = authError,
                        onRegisterSubmit = { fullName, email, password ->
                            performRegister(fullName, email, password)
                        },
                        onGoogleClick = { performGoogleSignIn() },
                        onNavigateToLogin = {
                            authError = null
                            authRoute = AuthRoute.MASUK
                        }
                    )
                }

                AuthRoute.LUPA_PASSWORD -> {
                    LupaPasswordScreen(
                        isLoading = authLoading,
                        errorMessage = authError,
                        onSendResetEmail = { email, onSuccess ->
                            performPasswordReset(email, onSuccess)
                        },
                        onBackToLogin = {
                            authError = null
                            authRoute = AuthRoute.MASUK
                        }
                    )
                }
            }
            return
        }

        Scaffold(
            containerColor = FinTrackColors.SurfaceDim,
            bottomBar = {
                FinTrackBottomBar(
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it },
                    onAddClick = {
                        draftProofBitmap = null
                        draftLocationString = null
                        showAddTransactionSheet = true
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                when (activeTab) {
                    MainTab.BERANDA -> {
                        BerandaScreen(
                            username = username,
                            transactions = transactions,
                            monthlyBudget = monthlyBudget,
                            onSeeAnalyticsClick = { activeTab = MainTab.ANALITIK },
                            onSeeAllTransactionsClick = { activeTab = MainTab.AKTIVITAS },
                            onTransactionClick = { selectedTransactionForDetail = it }
                        )
                    }

                    MainTab.ANALITIK -> {
                        AnalitikScreen(transactions = transactions)
                    }

                    MainTab.AKTIVITAS -> {
                        TransaksiScreen(
                            transactions = transactions,
                            onTransactionClick = { selectedTransactionForDetail = it }
                        )
                    }

                    MainTab.PENGATURAN -> {
                        PengaturanScreen(
                            username = username,
                            email = userEmail,
                            monthlyBudget = monthlyBudget,
                            weeklySummaryEnabled = weeklySummaryEnabled,
                            onUpdateBudget = { newBudget ->
                                monthlyBudget = newBudget
                                getSharedPreferences("FinTrackPrefs", MODE_PRIVATE)
                                    .edit()
                                    .putFloat("monthly_budget", newBudget.toFloat())
                                    .apply()
                                showToast("Anggaran bulanan diperbarui")
                            },
                            onToggleWeeklySummary = { enabled ->
                                weeklySummaryEnabled = enabled
                                getSharedPreferences("FinTrackPrefs", MODE_PRIVATE)
                                    .edit()
                                    .putBoolean("weekly_summary", enabled)
                                    .apply()
                            },
                            onLogoutClick = { performLogout() }
                        )
                    }
                }
            }
        }

        if (showAddTransactionSheet) {
            TambahTransaksiSheet(
                proofBitmap = draftProofBitmap,
                selectedLocation = draftLocationString,
                isSaving = isSavingTransaction,
                onPickFromCamera = { launchCameraWithPermission() },
                onPickFromGallery = { galleryLauncher.launch("image/*") },
                onClearProof = { draftProofBitmap = null },
                onPickLocationFromMap = {
                    mapsLauncher.launch(Intent(this, MapsActivity::class.java))
                },
                onUseCurrentLocation = { launchCurrentLocationWithPermission() },
                onClearLocation = { draftLocationString = null },
                onSaveTransaction = { title, amount, type, category, note, date ->
                    saveNewTransaction(title, amount, type, category, note, date)
                },
                onDismiss = {
                    if (!isSavingTransaction) {
                        showAddTransactionSheet = false
                    }
                }
            )
        }

        selectedTransactionForDetail?.let { tx ->
            TransactionDetailDialog(
                transaction = tx,
                onDismiss = { selectedTransactionForDetail = null }
            )
        }
    }

    private fun completeAuthSession(user: User, toastMsg: String) {
        username = user.username
        userEmail = user.email
        isLoggedIn = true
        activeTab = MainTab.BERANDA

        getSharedPreferences("FinTrackPrefs", MODE_PRIVATE)
            .edit()
            .putString("user_uid", user.id)
            .putString("username", user.username)
            .apply()

        showToast(toastMsg)
        fetchTransactionsFromApi()
    }

    @Suppress("DEPRECATION")
    private fun performGoogleSignIn() {
        authLoading = true
        authError = null

        val webClientIdRes = resources.getIdentifier("default_web_client_id", "string", packageName)
        if (webClientIdRes != 0) {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(webClientIdRes))
                .requestEmail()
                .build()
            val client = GoogleSignIn.getClient(this, gso)
            client.signOut().addOnCompleteListener {
                googleSignInLauncher.launch(client.signInIntent)
            }
        } else {
            ApiClient.loginWithGoogleProvider(this) { response ->
                authLoading = false
                if (response.status == "success" && response.data != null) {
                    completeAuthSession(response.data, "Selamat datang, ${response.data.username}!")
                } else {
                    val rawMsg = response.message.orEmpty()
                    authError = if (rawMsg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                        rawMsg.contains("not enabled", ignoreCase = true)
                    ) {
                        "Provider Google belum diaktifkan di Firebase Console. Silakan aktifkan di Authentication → Sign-in method → Google, atau masuk pakai email di bawah."
                    } else {
                        rawMsg.ifBlank { "Gagal masuk dengan Google. Pastikan provider Google aktif di Firebase Console." }
                    }
                }
            }
        }
    }

    private fun performLogin(email: String, password: String) {
        authLoading = true
        authError = null
        ApiClient.login(email, password) { response ->
            authLoading = false
            if (response.status == "success" && response.data != null) {
                completeAuthSession(response.data, "Selamat datang, ${response.data.username}!")
            } else {
                authError = response.message ?: "Email atau password salah"
            }
        }
    }

    private fun performRegister(fullName: String, email: String, password: String) {
        authLoading = true
        authError = null
        ApiClient.register(fullName, email, password) { response ->
            authLoading = false
            if (response.status == "success" && response.data != null) {
                completeAuthSession(response.data, "Akun berhasil dibuat!")
            } else {
                authError = response.message ?: "Pendaftaran gagal"
            }
        }
    }

    private fun performPasswordReset(email: String, onSuccess: () -> Unit) {
        if (email.isBlank()) {
            authError = "Masukkan email yang terdaftar"
            return
        }
        authLoading = true
        authError = null
        ApiClient.sendPasswordResetEmail(email) { response ->
            authLoading = false
            if (response.status == "success") {
                onSuccess()
            } else {
                authError = response.message ?: "Gagal mengirim email pemulihan"
            }
        }
    }

    private fun performLogout() {
        transactions.clear()
        ApiClient.auth.signOut()
        getSharedPreferences("FinTrackPrefs", MODE_PRIVATE)
            .edit()
            .remove("user_uid")
            .remove("username")
            .apply()
        isLoggedIn = false
        authRoute = AuthRoute.MASUK
        authError = null
        activeTab = MainTab.BERANDA
        showToast("Berhasil keluar")
    }

    private fun saveTransactionsToLocalCache() {
        try {
            val jsonArray = org.json.JSONArray()
            transactions.forEach { tx ->
                val obj = org.json.JSONObject().apply {
                    put("id", tx.id)
                    put("title", tx.title)
                    put("amount", tx.amount)
                    put("date", tx.date.time)
                    put("note", tx.note)
                    put("type", tx.type)
                    put("category", tx.category)
                    put("location", tx.location)
                }
                jsonArray.put(obj)
            }
            getSharedPreferences("FinTrackPrefs", MODE_PRIVATE)
                .edit()
                .putString("cached_transactions", jsonArray.toString())
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadTransactionsFromLocalCache() {
        try {
            val prefs = getSharedPreferences("FinTrackPrefs", MODE_PRIVATE)
            val jsonStr = prefs.getString("cached_transactions", null)
            if (!jsonStr.isNullOrBlank()) {
                val jsonArray = org.json.JSONArray(jsonStr)
                transactions.clear()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    transactions.add(
                        Transaction(
                            id = obj.optString("id", "cache_$i"),
                            title = obj.optString("title", ""),
                            amount = obj.optDouble("amount", 0.0),
                            date = Date(obj.optLong("date", System.currentTimeMillis())),
                            note = obj.optString("note", ""),
                            type = obj.optString("type", "Pengeluaran"),
                            category = obj.optString("category", "Lain-lain"),
                            location = if (obj.has("location") && !obj.isNull("location")) obj.optString("location") else null
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun fetchTransactionsFromApi() {
        val userId = ApiClient.auth.currentUser?.uid ?: return
        ApiClient.getTransactions(userId) { response ->
            if (response.status == "success") {
                val networkList = response.data.orEmpty()
                transactions.clear()
                networkList.forEach { netTrans ->
                    transactions.add(
                        Transaction(
                            id = netTrans.id.orEmpty(),
                            title = netTrans.title,
                            amount = netTrans.amount,
                            date = Date(netTrans.date),
                            note = netTrans.note.orEmpty(),
                            type = netTrans.type,
                            category = netTrans.category ?: "Lain-lain",
                            proofImage = if (!netTrans.proofImage.isNullOrEmpty()) {
                                base64ToBitmap(netTrans.proofImage)
                            } else {
                                null
                            },
                            location = netTrans.location
                        )
                    )
                }
                saveTransactionsToLocalCache()
            } else {
                showToast("Gagal memuat transaksi: ${response.message}")
            }
        }
    }

    private fun saveNewTransaction(
        title: String,
        amount: Double,
        type: String,
        category: String,
        note: String,
        transactionDate: Date = Date()
    ) {
        val userId = ApiClient.auth.currentUser?.uid
        if (userId == null) {
            showToast("Sesi berakhir, silakan masuk kembali")
            return
        }

        isSavingTransaction = true
        val encodedProof = draftProofBitmap?.let { bitmapToBase64(it) }

        val newTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            title = title,
            amount = amount,
            date = transactionDate,
            note = note,
            type = type,
            category = category,
            proofImage = draftProofBitmap,
            location = draftLocationString
        )
        transactions.add(0, newTx)
        saveTransactionsToLocalCache()

        val payload = NetworkTransaction(
            title = title,
            amount = amount,
            date = transactionDate.time,
            note = note.ifBlank { null },
            type = type,
            category = category,
            location = draftLocationString,
            proofImage = encodedProof,
            userId = userId
        )

        ApiClient.addTransaction(payload) { response ->
            isSavingTransaction = false
            if (response.status == "success") {
                showToast("Transaksi berhasil disimpan")
                showAddTransactionSheet = false
                draftProofBitmap = null
                draftLocationString = null
                fetchTransactionsFromApi()
                saveTransactionsToLocalCache()
            } else {
                transactions.remove(newTx)
                saveTransactionsToLocalCache()
                showToast("Gagal menyimpan: ${response.message}")
            }
        }
    }

    private fun launchCameraWithPermission() {
        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCurrentLocationWithPermission() {
        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            fetchCurrentDeviceLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun fetchCurrentDeviceLocation() {
        try {
            val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = locationManager.getProviders(true)
            var bestLocation: Location? = null
            for (provider in providers) {
                val l = locationManager.getLastKnownLocation(provider) ?: continue
                if (bestLocation == null || l.accuracy < bestLocation.accuracy) {
                    bestLocation = l
                }
            }
            if (bestLocation == null) {
                showToast("Lokasi tidak ditemukan, pastikan GPS aktif atau pilih di peta")
                return
            }

            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
            val addressText = if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                addr.getAddressLine(0) ?: "${addr.locality ?: ""}, ${addr.subAdminArea ?: ""}".trim(' ', ',')
            } else {
                "Lat: ${"%.4f".format(bestLocation.latitude)}, Lon: ${"%.4f".format(bestLocation.longitude)}"
            }
            draftLocationString = addressText
        } catch (e: Exception) {
            showToast("Gagal mengambil lokasi: ${e.message}")
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, output)
        return Base64.encodeToString(output.toByteArray(), Base64.DEFAULT)
    }

    private fun base64ToBitmap(base64Str: String): Bitmap? {
        return try {
            val bytes = Base64.decode(base64Str, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun decodeUriToBitmap(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
