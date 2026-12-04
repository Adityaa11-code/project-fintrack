package com.example.fintrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fintrack.ui.theme.FinTrackColors
import com.example.fintrack.ui.theme.FinTrackType

@Composable
fun MasukScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLoginSubmit: (email: String, password: String) -> Unit,
    onGoogleClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayedError = localError ?: errorMessage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinTrackColors.Surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            BrandHeader(
                eyebrow = "MASUK AKUN",
                title = "Selamat datang",
                subtitle = "Kelola pemasukan dan pengeluaranmu dengan cepat."
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GoogleAuthButton(
                    text = "Lanjutkan dengan Google",
                    onClick = onGoogleClick
                )

                OrDivider(text = "atau masuk dengan email")
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (!displayedError.isNullOrBlank()) {
                    ErrorBanner(message = displayedError)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Email",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurface
                    )
                    FinTrackTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            localError = null
                        },
                        placeholder = "nama@email.com",
                        keyboardType = KeyboardType.Email
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Password",
                            style = FinTrackType.LabelLg,
                            color = FinTrackColors.OnSurface
                        )
                        Text(
                            text = "Lupa password?",
                            style = FinTrackType.LabelLg,
                            color = FinTrackColors.Primary,
                            modifier = Modifier.clickable { onForgotPasswordClick() }
                        )
                    }

                    FinTrackPasswordField(
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                        },
                        placeholder = "Masukkan password",
                        visible = passwordVisible,
                        onToggleVisibility = { passwordVisible = !passwordVisible }
                    )
                }

                PrimaryFullButton(
                    text = "Masuk",
                    isLoading = isLoading,
                    onClick = {
                        val trimmedEmail = email.trim()
                        if (trimmedEmail.isEmpty()) {
                            localError = "Email wajib diisi"
                            return@PrimaryFullButton
                        }
                        if (password.isEmpty()) {
                            localError = "Password wajib diisi"
                            return@PrimaryFullButton
                        }
                        onLoginSubmit(trimmedEmail, password)
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Belum punya akun? ",
                style = FinTrackType.BodyMd,
                color = FinTrackColors.OnSurfaceVariant
            )
            Text(
                text = "Daftar sekarang",
                style = FinTrackType.LabelLg,
                color = FinTrackColors.Primary,
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }
    }
}

@Composable
fun DaftarScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onRegisterSubmit: (username: String, email: String, password: String) -> Unit,
    onGoogleClick: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayedError = localError ?: errorMessage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinTrackColors.Surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            BrandHeader(
                eyebrow = "BUAT AKUN",
                title = "Mulai atur keuanganmu",
                subtitle = "Daftar cepat dengan Google atau gunakan email pribadi."
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GoogleAuthButton(
                    text = "Daftar dengan Google",
                    onClick = onGoogleClick
                )

                OrDivider(text = "atau daftar dengan email")
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (!displayedError.isNullOrBlank()) {
                    ErrorBanner(message = displayedError)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nama lengkap",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurface
                    )
                    FinTrackTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            localError = null
                        },
                        placeholder = "cth. John Thor"
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Email",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurface
                    )
                    FinTrackTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            localError = null
                        },
                        placeholder = "nama@email.com",
                        keyboardType = KeyboardType.Email
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Password",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurface
                    )
                    FinTrackPasswordField(
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                        },
                        placeholder = "Minimal 8 karakter",
                        visible = passwordVisible,
                        onToggleVisibility = { passwordVisible = !passwordVisible }
                    )
                }

                PrimaryFullButton(
                    text = "Daftar sekarang",
                    isLoading = isLoading,
                    onClick = {
                        val trimmedName = fullName.trim()
                        val trimmedEmail = email.trim()
                        if (trimmedName.isEmpty() || trimmedEmail.isEmpty() || password.isEmpty()) {
                            localError = "Semua data wajib diisi"
                            return@PrimaryFullButton
                        }
                        if (password.length < 6) {
                            localError = "Password minimal 6 karakter"
                            return@PrimaryFullButton
                        }
                        onRegisterSubmit(trimmedName, trimmedEmail, password)
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sudah punya akun? ",
                style = FinTrackType.BodyMd,
                color = FinTrackColors.OnSurfaceVariant
            )
            Text(
                text = "Masuk",
                style = FinTrackType.LabelLg,
                color = FinTrackColors.Primary,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
    }
}

@Composable
fun LupaPasswordScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onSendResetEmail: (email: String, onSuccess: () -> Unit) -> Unit,
    onBackToLogin: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var email by remember { mutableStateOf("") }
    var resentMessage by remember { mutableStateOf(false) }
    val otpDigits = remember { mutableStateListOf("", "", "", "", "", "") }
    val focusRequesters = remember { List(6) { FocusRequester() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinTrackColors.Surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onBackToLogin() }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = FinTrackColors.OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Kembali",
                        style = FinTrackType.LabelLg,
                        color = FinTrackColors.OnSurface
                    )
                }

                Text(
                    text = "LANGKAH $step DARI 3",
                    style = FinTrackType.LabelSm.copy(fontFeatureSettings = "tnum"),
                    color = FinTrackColors.OnSurfaceVariant
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                ErrorBanner(message = errorMessage)
            }

            when (step) {
                1 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FinTrackColors.PrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MailOutline,
                                    contentDescription = null,
                                    tint = FinTrackColors.Primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lupa password?",
                                style = FinTrackType.HeadlineLg,
                                color = FinTrackColors.OnSurface
                            )
                            Text(
                                text = "Masukkan email akun FinTrack kamu. Kami akan mengirimkan tautan pemulihan dan verifikasi ke email tersebut.",
                                style = FinTrackType.BodyMd,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Email terdaftar",
                                style = FinTrackType.LabelLg,
                                color = FinTrackColors.OnSurface
                            )
                            FinTrackTextField(
                                value = email,
                                onValueChange = { email = it },
                                placeholder = "nama@email.com",
                                keyboardType = KeyboardType.Email
                            )
                        }

                        PrimaryFullButton(
                            text = "Kirim kode ke email",
                            isLoading = isLoading,
                            onClick = {
                                val trimmed = email.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSendResetEmail(trimmed) {
                                        step = 2
                                    }
                                }
                            }
                        )
                    }
                }

                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FinTrackColors.PrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MarkEmailRead,
                                    contentDescription = null,
                                    tint = FinTrackColors.Primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Periksa email verifikasi",
                                style = FinTrackType.HeadlineLg,
                                color = FinTrackColors.OnSurface
                            )
                            Text(
                                text = "Email pemulihan telah dikirim ke ${email.ifBlank { "email kamu" }}. Buka tautan di email atau lanjutkan setelah verifikasi.",
                                style = FinTrackType.BodyMd,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(6) { index ->
                                OutlinedTextField(
                                    value = otpDigits[index],
                                    onValueChange = { value ->
                                        val digit = value.filter { it.isDigit() }.take(1)
                                        otpDigits[index] = digit
                                        if (digit.isNotEmpty() && index < 5) {
                                            focusRequesters[index + 1].requestFocus()
                                        }
                                    },
                                    singleLine = true,
                                    textStyle = FinTrackType.HeadlineMd.copy(
                                        textAlign = TextAlign.Center,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = FinTrackColors.Primary,
                                        unfocusedBorderColor = FinTrackColors.OutlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .focusRequester(focusRequesters[index])
                                )
                            }
                        }

                        PrimaryFullButton(
                            text = "Verifikasi & pulihkan akses",
                            isLoading = false,
                            onClick = { step = 3 }
                        )

                        Text(
                            text = if (resentMessage) "Email pemulihan baru telah dikirim" else "Kirim ulang kode",
                            style = FinTrackType.LabelLg,
                            color = FinTrackColors.Primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSendResetEmail(email.trim()) {
                                        resentMessage = true
                                    }
                                }
                                .padding(vertical = 8.dp)
                        )
                    }
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FinTrackColors.IncomeContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = FinTrackColors.Income,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Akses akun dipulihkan",
                                style = FinTrackType.HeadlineLg,
                                color = FinTrackColors.OnSurface
                            )
                            Text(
                                text = "Silakan cek kotak masuk email kamu untuk menyelesaikan reset password lalu masuk kembali ke FinTrack.",
                                style = FinTrackType.BodyMd,
                                color = FinTrackColors.OnSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = FinTrackColors.SurfaceDim,
                            border = BorderStroke(1.dp, FinTrackColors.OutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(FinTrackColors.PrimaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = FinTrackColors.Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Email pemulihan aktif",
                                        style = FinTrackType.TitleMd,
                                        color = FinTrackColors.OnSurface
                                    )
                                    Text(
                                        text = "Tautan pemulihan dari Firebase telah dikirim.",
                                        style = FinTrackType.BodySm,
                                        color = FinTrackColors.OnSurfaceVariant
                                    )
                                }
                            }
                        }

                        PrimaryFullButton(
                            text = "Kembali ke halaman masuk",
                            isLoading = false,
                            onClick = onBackToLogin
                        )
                    }
                }
            }
        }

        Text(
            text = "Gunakan akun email yang terdaftar di FinTrack kapan saja.",
            style = FinTrackType.BodySm,
            color = FinTrackColors.OnSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        )
    }
}

@Composable
private fun BrandHeader(
    eyebrow: String,
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FinTrackColors.Primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    contentDescription = "Logo FinTrack",
                    tint = FinTrackColors.OnPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = "FinTrack",
                style = FinTrackType.HeadlineMd,
                color = FinTrackColors.OnSurface
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = eyebrow,
                style = FinTrackType.LabelSm,
                color = FinTrackColors.OnSurfaceVariant
            )
            Text(
                text = title,
                style = FinTrackType.HeadlineLg,
                color = FinTrackColors.OnSurface
            )
            Text(
                text = subtitle,
                style = FinTrackType.BodyMd,
                color = FinTrackColors.OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun GoogleAuthButton(
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FinTrackColors.OutlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = FinTrackColors.Surface,
            contentColor = FinTrackColors.OnSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        GoogleLogoMark(modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = FinTrackType.LabelLg,
            color = FinTrackColors.OnSurface
        )
    }
}

@Composable
private fun GoogleLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.42f
        val stroke = w * 0.16f

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 100f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 135f,
            sweepAngle = 80f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 90f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -35f,
            sweepAngle = 80f,
            useCenter = false,
            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
        )
        val barPath = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + r, cy)
        }
        drawPath(
            path = barPath,
            color = Color(0xFF4285F4),
            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
        )
    }
}

@Composable
private fun OrDivider(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = FinTrackColors.OutlineVariant)
        Text(
            text = text,
            style = FinTrackType.BodySm,
            color = FinTrackColors.OnSurfaceVariant
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = FinTrackColors.OutlineVariant)
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FinTrackColors.ExpenseContainer)
            .border(1.dp, FinTrackColors.Expense, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = FinTrackColors.Error,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = message,
            style = FinTrackType.BodySm,
            color = FinTrackColors.OnSurface
        )
    }
}

@Composable
private fun FinTrackTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                style = FinTrackType.BodyMd,
                color = FinTrackColors.OnSurfaceVariant
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FinTrackColors.Primary,
            unfocusedBorderColor = FinTrackColors.OutlineVariant,
            focusedContainerColor = FinTrackColors.Surface,
            unfocusedContainerColor = FinTrackColors.Surface,
            focusedTextColor = FinTrackColors.OnSurface,
            unfocusedTextColor = FinTrackColors.OnSurface
        ),
        textStyle = FinTrackType.BodyMd,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun FinTrackPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                style = FinTrackType.BodyMd,
                color = FinTrackColors.OnSurfaceVariant
            )
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = "Tampilkan password",
                    tint = FinTrackColors.OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FinTrackColors.Primary,
            unfocusedBorderColor = FinTrackColors.OutlineVariant,
            focusedContainerColor = FinTrackColors.Surface,
            unfocusedContainerColor = FinTrackColors.Surface,
            focusedTextColor = FinTrackColors.OnSurface,
            unfocusedTextColor = FinTrackColors.OnSurface
        ),
        textStyle = FinTrackType.BodyMd,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PrimaryFullButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = FinTrackColors.Primary,
            contentColor = FinTrackColors.OnPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = FinTrackColors.OnPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text = text,
                style = FinTrackType.LabelLg.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}
