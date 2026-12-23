package com.example.sikobar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.StoreInfo
import com.example.sikobar.data.User
import com.example.sikobar.ui.FormState
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.theme.*
import com.example.sikobar.util.isValidEmail

/** Kerangka formulir: bar judul, isian yang bisa digulir, dan tombol simpan di bawah. */
@Composable
private fun FormPage(
    title: String,
    saving: Boolean,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    Column(Modifier.fillMaxSize().background(AppBackground).imePadding()) {
        AppTopBar(title = title, onBack = onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
        Box(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(16.dp)) {
            PrimaryButton(
                text = if (saving) "Menyimpan..." else "Simpan",
                enabled = !saving,
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** @param store null untuk kasir, karena data toko hanya bisa diubah Pemilik. */
@Composable
fun EditProfileScreen(
    user: User,
    store: StoreInfo?,
    form: FormState,
    onBack: () -> Unit,
    onSave: (name: String, email: String, store: StoreInfo?) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(user.name) }
    var email by rememberSaveable { mutableStateOf(user.email) }
    var storeName by rememberSaveable { mutableStateOf(store?.name.orEmpty()) }
    var address by rememberSaveable { mutableStateOf(store?.address.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(store?.phone.orEmpty()) }

    val nameError = if (name.isBlank()) "Nama wajib diisi" else null
    val emailError = if (!isValidEmail(email)) "Format email tidak valid" else null
    val storeError = if (store != null && storeName.isBlank()) "Nama toko wajib diisi" else null

    FormPage(
        title = "Edit Profil",
        saving = form.saving,
        onBack = onBack,
        onSubmit = {
            if (nameError == null && emailError == null && storeError == null) {
                onSave(name, email, store?.let { StoreInfo(storeName, address, phone) })
            }
        }
    ) {
        AppTextField(name, { name = it }, label = "Nama Lengkap", error = nameError ?: form.errors["nama"])
        AppTextField(
            email, { email = it },
            label = "Email",
            keyboardType = KeyboardType.Email,
            error = emailError ?: form.errors["email"]
        )
        if (store != null) {
            AppTextField(storeName, { storeName = it }, label = "Nama Toko", error = storeError ?: form.errors["nama_toko"])
            AppTextField(address, { address = it }, label = "Alamat Toko", placeholder = "Opsional", error = form.errors["alamat"])
            AppTextField(
                phone, { phone = it },
                label = "Telepon Toko",
                placeholder = "Opsional",
                keyboardType = KeyboardType.Phone,
                error = form.errors["telepon"]
            )
        }
    }
}

@Composable
fun ChangePasswordScreen(
    form: FormState,
    onBack: () -> Unit,
    onSave: (old: String, new: String) -> Unit,
) {
    var old by rememberSaveable { mutableStateOf("") }
    var new by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val oldError = if (submitted && old.isEmpty()) "Password lama wajib diisi" else null
    val newError = if (submitted && new.length < 6) "Password minimal 6 karakter" else null
    val confirmError = if (submitted && confirm != new) "Konfirmasi password tidak sama" else null

    FormPage(
        title = "Ubah Password",
        saving = form.saving,
        onBack = onBack,
        onSubmit = {
            submitted = true
            if (old.isNotEmpty() && new.length >= 6 && confirm == new) onSave(old, new)
        }
    ) {
        PasswordField(old, { old = it }, "Password Lama", oldError ?: form.errors["password_lama"])
        PasswordField(new, { new = it }, "Password Baru", newError ?: form.errors["password"])
        PasswordField(confirm, { confirm = it }, "Konfirmasi Password Baru", confirmError)
        Text("Perangkat lain yang memakai akun ini harus login ulang.", fontSize = 12.sp, color = TextSecondary)
    }
}

@Composable
private fun PasswordField(value: String, onValueChange: (String) -> Unit, label: String, error: String?) {
    AppTextField(value, onValueChange, label = label, isPassword = true, keyboardType = KeyboardType.Password, error = error)
}

// ===========================================================================
// Kelola Akun Kasir (khusus Pemilik)
// ===========================================================================

/** @param onAdd memanggil fungsi terakhir untuk menutup formulir setelah berhasil disimpan. */
@Composable
fun CashierScreen(
    cashiers: List<User>,
    form: FormState,
    onBack: () -> Unit,
    onAdd: (name: String, email: String, password: String, close: () -> Unit) -> Unit,
    onDeactivate: (Int) -> Unit,
    onActivate: (Int) -> Unit = {},
) {
    StatusBarIcons(darkIcons = true)
    var adding by rememberSaveable { mutableStateOf(false) }
    var deactivating by remember { mutableStateOf<User?>(null) }

    Box(Modifier.fillMaxSize().background(AppBackground)) {
        Column(Modifier.fillMaxSize()) {
            AppTopBar(title = "Kelola Akun Kasir", onBack = onBack)
            if (cashiers.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada akun kasir. Ketuk tombol tambah untuk membuatnya.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cashiers, key = { it.id }) { cashier -> CashierRow(cashier, onDeactivate = { deactivating = cashier }, onActivate = { onActivate(cashier.id) }) }
                }
            }
        }
        FloatingActionButton(
            onClick = { adding = true },
            containerColor = BrandGreen,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(16.dp)
        ) {
            Icon(Icons.Outlined.PersonAdd, contentDescription = "Tambah kasir")
        }
    }

    if (adding) {
        AddCashierSheet(
            form = form,
            onDismiss = { adding = false },
            onSave = { name, email, password -> onAdd(name, email, password) { adding = false } }
        )
    }

    deactivating?.let { cashier ->
        AlertDialog(
            onDismissRequest = { deactivating = null },
            title = { Text("Nonaktifkan akun?") },
            text = { Text("${cashier.name} tidak bisa login lagi. Riwayat stok yang dicatatnya tetap tersimpan.") },
            confirmButton = {
                TextButton(onClick = { onDeactivate(cashier.id); deactivating = null }) {
                    Text("Nonaktifkan", color = DangerRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = { TextButton(onClick = { deactivating = null }) { Text("Batal", color = TextSecondary) } },
            containerColor = Color.White
        )
    }
}

@Composable
private fun CashierRow(cashier: User, onDeactivate: () -> Unit, onActivate: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color.White, CardShape).padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).background(MintContainer, CircleShape), contentAlignment = Alignment.Center) {
            Text(cashier.initials, fontWeight = FontWeight.Bold, color = BrandGreen)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(cashier.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(cashier.email, fontSize = 11.sp, color = TextSecondary)
        }
        if (cashier.active) {
            TextButton(onClick = onDeactivate) { Text("Nonaktifkan", color = DangerRed, fontSize = 12.sp) }
        } else {
            RoleChip("NONAKTIF", background = BorderGray, content = TextSecondary)
            TextButton(onClick = onActivate) { Text("Aktifkan", color = BrandGreen, fontSize = 12.sp) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCashierSheet(
    form: FormState,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, password: String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Tambah Akun Kasir", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            AppTextField(
                name, { name = it },
                label = "Nama Kasir",
                error = if (submitted && name.isBlank()) "Nama wajib diisi" else form.errors["nama"]
            )
            AppTextField(
                email, { email = it },
                label = "Email Kasir",
                placeholder = "nama@email.com",
                keyboardType = KeyboardType.Email,
                error = if (submitted && !isValidEmail(email)) "Format email tidak valid" else form.errors["email"]
            )
            PasswordField(
                password, { password = it }, "Password Awal",
                if (submitted && password.length < 6) "Password minimal 6 karakter" else form.errors["password"]
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlineButton("Batal", onClick = onDismiss, modifier = Modifier.weight(1f))
                PrimaryButton(
                    "Simpan",
                    enabled = !form.saving,
                    onClick = {
                        submitted = true
                        if (name.isNotBlank() && isValidEmail(email) && password.length >= 6) onSave(name, email, password)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
