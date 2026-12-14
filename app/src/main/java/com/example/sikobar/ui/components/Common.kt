package com.example.sikobar.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.sikobar.data.Product
import com.example.sikobar.data.StockActivity
import com.example.sikobar.data.StockStatus
import com.example.sikobar.data.StockType
import com.example.sikobar.ui.theme.*
import com.example.sikobar.util.rupiah

val CardShape = RoundedCornerShape(12.dp)

// ---------------------------------------------------------------------------
// Bar atas & bawah
// ---------------------------------------------------------------------------

/** Bar judul putih dengan tombol kembali opsional. */
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
        Text(
            title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        actions()
    }
}

data class NavItem(val label: String, val icon: ImageVector)

/** Navigasi bawah: item aktif diberi latar pil hijau muda. */
@Composable
fun AppBottomBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = BorderGray, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 52.dp, height = 28.dp)
                            .background(if (selected) MintContainer else Color.Transparent, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            tint = if (selected) BrandGreen else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        item.label,
                        fontSize = 11.sp,
                        color = if (selected) BrandGreen else TextSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

/** Header hijau pada dashboard Pemilik & Kasir. */
@Composable
fun DashboardHeader(
    greeting: String,
    title: String,
    roleLabel: String,
    onNotification: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrandGreen)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(greeting, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            RoleChip(roleLabel, background = MintContainer, content = BrandGreenDark)
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
                .clickable(onClick = onNotification),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Notifications, contentDescription = "Notifikasi", tint = Color.White, modifier = Modifier.size(22.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Elemen kecil
// ---------------------------------------------------------------------------

@Composable
fun RoleChip(text: String, background: Color = MintContainer, content: Color = BrandGreenDark) {
    Text(
        text,
        color = content,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(background, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

/** Kotak ikon berwarna (dipakai di kartu statistik, menu, riwayat). */
@Composable
fun IconBox(
    icon: ImageVector,
    background: Color,
    tint: Color,
    size: Dp = 32.dp,
    iconSize: Dp = 18.dp,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp),
) {
    Box(
        modifier = Modifier.size(size).background(background, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** Kartu putih bersudut membulat. */
@Composable
fun WhiteCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(CardShape)
            .background(Color.White)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun SectionHeader(title: String, actionText: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.weight(1f))
        if (actionText != null) {
            Text(
                actionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrandGreen,
                modifier = Modifier.clickable(onClick = onAction).padding(4.dp)
            )
        }
    }
}

/** Kartu statistik pada dashboard (Total Produk, Stok Menipis, dll). */
@Composable
fun StatCard(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    WhiteCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        IconBox(icon, iconBackground, iconTint, size = 28.dp, iconSize = 16.dp)
        Spacer(Modifier.height(10.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}

/** Tombol aksi cepat: kotak putih berikon + label di bawahnya. */
@Composable
fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(Color.White, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, color = TextPrimary, textAlign = TextAlign.Center, lineHeight = 15.sp)
    }
}

/** Banner info biru / peringatan kuning. */
@Composable
fun InfoBanner(
    text: String,
    background: Color = InfoSoft,
    content: Color = InfoBlue,
    icon: ImageVector = Icons.Outlined.Info,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = content, lineHeight = 17.sp)
    }
}

// ---------------------------------------------------------------------------
// Produk
// ---------------------------------------------------------------------------

/** Foto kecil produk, atau ikon kotak jika belum ada foto. */
@Composable
fun ProductThumb(photoUrl: String?, size: Dp = 44.dp) {
    if (photoUrl != null) {
        AsyncImage(
            model = photoUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(RoundedCornerShape(10.dp)).background(MintContainer)
        )
        return
    }
    IconBox(
        icon = AppIcons.Box,
        background = MintContainer,
        tint = BrandGreen,
        size = size,
        iconSize = size * 0.5f,
        shape = RoundedCornerShape(10.dp)
    )
}

/** Badge stok: hijau = aman, kuning = menipis, merah = habis. */
@Composable
fun StockBadge(product: Product) {
    val (bg, fg) = when (product.status) {
        StockStatus.AVAILABLE -> MintContainer to BrandGreenDark
        StockStatus.LOW -> WarnSoft to WarnAmber
        StockStatus.OUT -> DangerSoft to DangerRed
    }
    Text(
        "${product.stock} ${product.unitShort}",
        color = fg,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

/** Baris produk (komponen "Product Row" di Figma). */
@Composable
fun ProductRow(product: Product, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductThumb(product.photoUrl)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                product.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Produk yang stoknya habis ditampilkan dicoret, seperti di desain.
            val soldOut = product.status == StockStatus.OUT
            val strike = if (soldOut) TextDecoration.LineThrough else TextDecoration.None
            Text(
                product.caption,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
                textDecoration = strike
            )
            Text(
                rupiah(product.sellPrice),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (soldOut) TextSecondary else BrandGreen,
                textDecoration = strike
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text("Stok", fontSize = 11.sp, color = TextHint)
            Spacer(Modifier.height(4.dp))
            StockBadge(product)
        }
    }
}

/** Baris riwayat stok masuk/keluar. */
@Composable
fun ActivityRow(
    activity: StockActivity,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val incoming = activity.type == StockType.IN
    Row(modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBox(
            icon = if (incoming) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
            background = if (incoming) MintContainer else DangerSoft,
            tint = if (incoming) BrandGreen else DangerRed,
            size = 28.dp,
            iconSize = 16.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 11.sp, color = TextSecondary)
            if (activity.note.isNotBlank()) {
                Text(activity.note, fontSize = 11.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Text(
            (if (incoming) "+" else "−") + activity.quantity,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (incoming) BrandGreen else DangerRed
        )
    }
}

// ---------------------------------------------------------------------------
// Utilitas visual
// ---------------------------------------------------------------------------

/** Garis tepi putus-putus (area unggah foto). */
fun Modifier.dashedBorder(color: Color, radius: Dp, strokeWidth: Dp = 1.5.dp): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        style = Stroke(
            width = strokeWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        ),
        cornerRadius = CornerRadius(radius.toPx())
    )
}

/** Kotak abu-abu berkedip untuk skeleton loading. */
@Composable
fun SkeletonBox(modifier: Modifier, radius: Dp = 6.dp) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "skeletonAlpha"
    )
    Box(modifier.alpha(alpha).background(SkeletonGray, RoundedCornerShape(radius)))
}
