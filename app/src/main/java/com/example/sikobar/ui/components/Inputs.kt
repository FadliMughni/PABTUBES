package com.example.sikobar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sikobar.ui.theme.BorderGray
import com.example.sikobar.ui.theme.BrandGreen
import com.example.sikobar.ui.theme.DangerRed
import com.example.sikobar.ui.theme.TextHint
import com.example.sikobar.ui.theme.TextPrimary
import com.example.sikobar.ui.theme.TextSecondary

private val FieldShape = RoundedCornerShape(8.dp)

/**
 * Input teks (komponen "Input" di Figma) dengan 3 keadaan:
 * normal (abu-abu), fokus (hijau), dan error (merah + pesan di bawah).
 * Jika [isPassword], ada tombol mata di kanan untuk melihat/menyembunyikan isinya.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    error: String? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    prefix: String? = null,
    leadingIcon: ImageVector? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onClick: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    val borderColor = when {
        error != null -> DangerRed
        focused -> BrandGreen
        else -> BorderGray
    }
    val borderWidth = if (error != null || focused) 1.5.dp else 1.dp

    Column(modifier) {
        if (label != null) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
        }
        val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        Box {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
                enabled = enabled && onClick == null,
                singleLine = singleLine,
                textStyle = TextStyle(fontSize = 14.sp, color = TextPrimary),
                cursorBrush = SolidColor(BrandGreen),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation('•') else visualTransformation,
                decorationBox = { inner ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .background(if (enabled) Color.White else Color(0xFFF3F4F6), FieldShape)
                            .border(borderWidth, borderColor, FieldShape)
                            // Sisi kanan dilebihkan agar teks password tidak tertutup tombol mata.
                            .padding(start = 12.dp, end = if (isPassword) 46.dp else 12.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (leadingIcon != null) {
                            Icon(leadingIcon, null, tint = TextHint, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        if (prefix != null) {
                            Text(prefix, fontSize = 14.sp, color = TextPrimary)
                        }
                        Box(Modifier.weight(1f)) {
                            if (value.isEmpty()) {
                                Text(placeholder, fontSize = 14.sp, color = TextHint)
                            }
                            inner()
                        }
                    }
                }
            )
            if (isPassword) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(46.dp)
                        .clip(FieldShape)
                        .clickable(role = Role.Button) { passwordVisible = !passwordVisible },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            // Lapisan transparan agar field read-only (mis. pilihan kategori) bisa diklik.
            if (onClick != null) {
                Box(Modifier.matchParentSize().then(clickModifier))
            }
        }
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(error, fontSize = 12.sp, color = DangerRed)
        }
    }
}

/** Kolom pencarian dengan ikon kaca pembesar. */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        leadingIcon = Icons.Outlined.Search,
        modifier = modifier
    )
}

/** Label kecil abu-abu di atas nilai (dipakai di kartu info). */
@Composable
fun CaptionText(text: String, modifier: Modifier = Modifier) {
    Text(text, fontSize = 12.sp, color = TextSecondary, modifier = modifier)
}

/** Menampilkan angka dengan pemisah ribuan: 21000 -> 21.000 */
class ThousandsVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val out = StringBuilder()
        val originalToTransformed = IntArray(digits.length + 1)
        digits.forEachIndexed { i, c ->
            if (i > 0 && (digits.length - i) % 3 == 0) out.append('.')
            originalToTransformed[i] = out.length
            out.append(c)
        }
        originalToTransformed[digits.length] = out.length

        val transformedToOriginal = IntArray(out.length + 1)
        var o = 0
        for (t in 0..out.length) {
            while (o < digits.length && originalToTransformed[o] < t) o++
            transformedToOriginal[t] = o
        }

        return TransformedText(
            AnnotatedString(out.toString()),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int) =
                    originalToTransformed[offset.coerceIn(0, digits.length)]

                override fun transformedToOriginal(offset: Int) =
                    transformedToOriginal[offset.coerceIn(0, out.length)]
            }
        )
    }
}
