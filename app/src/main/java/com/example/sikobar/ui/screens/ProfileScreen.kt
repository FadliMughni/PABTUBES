package com.example.sikobar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.data.SampleData
import com.example.sikobar.data.StoreInfo
import com.example.sikobar.data.User
import com.example.sikobar.data.UserRole
import com.example.sikobar.ui.components.*
import com.example.sikobar.ui.theme.*

// ===========================================================================
// 10 · Profil & Logout
// ===========================================================================

@Composable
fun ProfileScreen(
    user: User,
    store: StoreInfo,
    onEditProfile: () -> Unit,
    onManageCashier: () -> Unit,
    onCategories: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(darkIcons = true)
    var confirmLogout by remember { mutableStateOf(false) }
    val isOwner = user.role == UserRole.OWNER

    Column(modifier.fillMaxSize().background(AppBackground)) {
        AppTopBar(title = "Profil")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Kartu identitas
            WhiteCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(64.dp).background(MintContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(user.initials, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(user.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(user.email, fontSize = 12.sp, color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    RoleChip(user.role.label)
                }
            }

            Spacer(Modifier.height(12.dp))
            WhiteCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Storefront, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Informasi Toko", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Spacer(Modifier.height(10.dp))
                CaptionText("Nama toko")
                Text(store.name, fontSize = 14.sp, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                CaptionText("Alamat")
                Text(store.address.ifBlank { "-" }, fontSize = 14.sp, color = TextPrimary)
            }

            Spacer(Modifier.height(12.dp))
            WhiteCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) {
                val items = buildList {
                    add(Triple(AppIcons.Pencil, "Edit Profil", onEditProfile))
                    if (isOwner) {
                        add(Triple(Icons.Outlined.Group, "Kelola Akun Kasir", onManageCashier))
                        add(Triple(Icons.Outlined.LocalOffer, "Kategori Produk", onCategories))
                    }
                    add(Triple(Icons.Outlined.Lock, "Ubah Password", onChangePassword))
                }
                items.forEachIndexed { index, (icon, label, action) ->
                    if (index > 0) HorizontalDivider(color = BorderGray, modifier = Modifier.padding(horizontal = 12.dp))
                    MenuRow(icon, label, action)
                }
            }

            Spacer(Modifier.height(16.dp))
            DangerSoftButton(
                "Keluar",
                onClick = { confirmLogout = true },
                icon = Icons.AutoMirrored.Outlined.Logout,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "StokWarung v1.0.0",
                fontSize = 11.sp,
                color = TextHint,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Anda perlu login lagi untuk mengakses data toko.") },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; onLogout() }) {
                    Text("Keluar", color = DangerRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Batal", color = TextSecondary) } },
            containerColor = Color.White
        )
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 14.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ProfilePreview() {
    SIKOBARTheme {
        ProfileScreen(SampleData.owner, SampleData.store, {}, {}, {}, {}, {})
    }
}
