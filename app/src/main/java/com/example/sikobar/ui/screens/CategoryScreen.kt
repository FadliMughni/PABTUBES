package com.example.sikobar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.Category
import com.example.sikobar.data.SampleData
import com.example.sikobar.ui.FormState
import com.example.sikobar.ui.components.AppIcons
import com.example.sikobar.ui.components.AppTextField
import com.example.sikobar.ui.components.AppTopBar
import com.example.sikobar.ui.components.CardShape
import com.example.sikobar.ui.components.IconBox
import com.example.sikobar.ui.components.OutlineButton
import com.example.sikobar.ui.components.PrimaryButton
import com.example.sikobar.ui.theme.*

// ===========================================================================
// 08 · Kelola Kategori (+ bottom sheet Tambah/Edit Kategori)
// ===========================================================================

/** @param onSave memanggil fungsi terakhir untuk menutup formulir setelah berhasil disimpan. */
@Composable
fun CategoryScreen(
    categories: List<Category>,
    form: FormState,
    onBack: () -> Unit,
    onSave: (id: Int?, name: String, close: () -> Unit) -> Unit,
    onDelete: (Int) -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    // null = sheet tertutup; Category(id = -1) = tambah baru
    var editing by remember { mutableStateOf<Category?>(null) }
    var deleting by remember { mutableStateOf<Category?>(null) }

    Box(Modifier.fillMaxSize().background(AppBackground)) {
        Column(Modifier.fillMaxSize()) {
            AppTopBar(title = "Kategori Produk", onBack = onBack)
            Text(
                "${categories.size} kategori",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories, key = { it.id }) { category ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White, CardShape)
                            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBox(Icons.Outlined.LocalOffer, MintContainer, BrandGreen, size = 36.dp, iconSize = 18.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(category.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("${category.productCount} produk", fontSize = 11.sp, color = TextSecondary)
                        }
                        IconButton(onClick = { editing = category }) {
                            Icon(AppIcons.Pencil, contentDescription = "Ubah", tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { deleting = category }) {
                            Icon(AppIcons.Trash, contentDescription = "Hapus", tint = DangerRed, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { editing = Category(-1, "") },
            containerColor = BrandGreen,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(16.dp)
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah kategori")
        }
    }

    editing?.let { category ->
        CategorySheet(
            initialName = category.name,
            isNew = category.id < 0,
            form = form,
            takenNames = categories.filter { it.id != category.id }.map { it.name },
            onDismiss = { editing = null },
            onSave = { name ->
                onSave(if (category.id < 0) null else category.id, name) { editing = null }
            }
        )
    }

    deleting?.let { category ->
        val used = category.productCount
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(if (used > 0) "Kategori masih dipakai" else "Hapus kategori?") },
            text = {
                Text(
                    if (used > 0) "\"${category.name}\" masih berisi $used produk. Pindahkan atau hapus produknya dulu."
                    else "Kategori \"${category.name}\" akan dihapus."
                )
            },
            confirmButton = {
                if (used == 0) {
                    TextButton(onClick = { onDelete(category.id); deleting = null }) {
                        Text("Hapus", color = DangerRed, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(if (used > 0) "Tutup" else "Batal", color = TextSecondary) } },
            containerColor = Color.White
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySheet(
    initialName: String,
    isNew: Boolean,
    form: FormState,
    takenNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var submitted by remember { mutableStateOf(false) }
    val error = when {
        submitted && name.isBlank() -> "Nama kategori wajib diisi"
        takenNames.any { it.equals(name.trim(), ignoreCase = true) } -> "Kategori ini sudah ada"
        else -> form.errors["nama"]
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
        ) {
            Text(
                if (isNew) "Tambah Kategori" else "Edit Kategori",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(16.dp))
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Kategori",
                placeholder = "Mis. Rokok",
                error = error
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlineButton("Batal", onClick = onDismiss, modifier = Modifier.weight(1f))
                PrimaryButton(
                    "Simpan",
                    enabled = !form.saving,
                    onClick = {
                        submitted = true
                        val taken = takenNames.any { it.equals(name.trim(), ignoreCase = true) }
                        if (name.isNotBlank() && !taken) onSave(name)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CategoryPreview() {
    SIKOBARTheme {
        CategoryScreen(
            SampleData.categories,
            FormState(),
            onBack = {}, onSave = { _, _, _ -> }, onDelete = {})
    }
}
