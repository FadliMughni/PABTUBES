package com.example.sikobar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.ui.components.AppTextField
import com.example.sikobar.ui.components.AppTopBar
import com.example.sikobar.ui.components.PrimaryButton
import com.example.sikobar.ui.theme.*
import com.example.sikobar.util.isValidEmail

// ===========================================================================
// 01 · Login
// ===========================================================================

@Composable
fun LoginScreen(
    onLogin: (email: String) -> Unit,
    onRegister: () -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    val context = LocalContext.current
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val emailError = if (submitted && !isValidEmail(email)) "Format email tidak valid" else null
    val passwordError = if (submitted && password.length < 6) "Password minimal 6 karakter" else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier.size(56.dp).background(BrandGreen, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("StokWarung", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
            "Masuk untuk mengelola stok barang toko kelontong Anda.",
            fontSize = 14.sp,
            color = TextSecondary
        )
        Spacer(Modifier.height(24.dp))

        AppTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            placeholder = "nama@email.com",
            keyboardType = KeyboardType.Email,
            error = emailError
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            placeholder = "Masukkan password",
            isPassword = true,
            keyboardType = KeyboardType.Password,
            error = passwordError
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Lupa password?",
            color = BrandGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.End)
                .clickable { showComingSoon(context) }
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = "Masuk",
            onClick = {
                submitted = true
                if (isValidEmail(email) && password.length >= 6) onLogin(email)
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Belum punya akun? ", fontSize = 13.sp, color = TextSecondary)
            Text(
                "Daftar sekarang",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrandGreen,
                modifier = Modifier.clickable(onClick = onRegister)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Tips demo: email yang mengandung kata \"kasir\" akan masuk sebagai Kasir.",
            fontSize = 11.sp,
            color = TextHint,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

// ===========================================================================
// 02 · Registrasi Pemilik
// ===========================================================================

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegister: (name: String, storeName: String, email: String) -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    var name by rememberSaveable { mutableStateOf("") }
    var storeName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val nameError = if (submitted && name.isBlank()) "Nama wajib diisi" else null
    val storeError = if (submitted && storeName.isBlank()) "Nama toko wajib diisi" else null
    // Error email muncul langsung saat format salah, seperti di desain.
    val emailError = if ((submitted || email.contains("@")) && !isValidEmail(email)) "Format email tidak valid" else null
    val passwordError = if (submitted && password.length < 6) "Password minimal 6 karakter" else null
    val confirmError = if (submitted && confirm != password) "Konfirmasi password tidak sama" else null

    Column(
        Modifier
            .fillMaxSize()
            .background(AppBackground)
            .imePadding()
    ) {
        AppTopBar(title = "Daftar Akun", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                "Buat akun pemilik toko. Akun kasir ditambahkan nanti dari menu Profil.",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Spacer(Modifier.height(16.dp))
            AppTextField(name, { name = it }, label = "Nama Lengkap", placeholder = "Nama sesuai KTP", error = nameError)
            Spacer(Modifier.height(14.dp))
            AppTextField(storeName, { storeName = it }, label = "Nama Toko", placeholder = "Mis. Toko Kelontong Bu Sari", error = storeError)
            Spacer(Modifier.height(14.dp))
            AppTextField(
                email, { email = it },
                label = "Email",
                placeholder = "nama@email.com",
                keyboardType = KeyboardType.Email,
                error = emailError
            )
            Spacer(Modifier.height(14.dp))
            AppTextField(
                password, { password = it },
                label = "Password",
                placeholder = "Minimal 6 karakter",
                isPassword = true,
                keyboardType = KeyboardType.Password,
                error = passwordError
            )
            Spacer(Modifier.height(14.dp))
            AppTextField(
                confirm, { confirm = it },
                label = "Konfirmasi Password",
                placeholder = "Ulangi password",
                isPassword = true,
                keyboardType = KeyboardType.Password,
                error = confirmError
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = "Daftar",
                onClick = {
                    submitted = true
                    val valid = name.isNotBlank() && storeName.isNotBlank() && isValidEmail(email) &&
                        password.length >= 6 && confirm == password
                    if (valid) onRegister(name, storeName, email)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Sudah punya akun? ", fontSize = 13.sp, color = TextSecondary)
                Text(
                    "Masuk",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandGreen,
                    modifier = Modifier.clickable(onClick = onBack)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun LoginPreview() {
    SIKOBARTheme { LoginScreen(onLogin = {}, onRegister = {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun RegisterPreview() {
    SIKOBARTheme { RegisterScreen(onBack = {}, onRegister = { _, _, _ -> }) }
}
