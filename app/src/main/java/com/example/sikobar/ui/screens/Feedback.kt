package com.example.sikobar.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.sikobar.ui.FormState
import com.example.sikobar.ui.UiState
import com.example.sikobar.ui.theme.BrandGreen
import com.example.sikobar.ui.theme.StatusBarIcons

fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

/** Menampilkan pesan gagal dari server setelah formulir dikirim. */
@Composable
fun FormErrorToast(form: FormState) {
    val context = LocalContext.current
    LaunchedEffect(form) { form.message?.let { showToast(context, it) } }
}

/** Memilih tampilan loading, error dengan tombol Coba Lagi, atau isi layar. */
@Composable
fun <T> StateContent(state: UiState<T>, onRetry: () -> Unit, content: @Composable (T) -> Unit) {
    val data = state.data
    when {
        data != null -> content(data)
        state.error != null -> {
            StatusBarIcons(darkIcons = true)
            ErrorState(onRetry = onRetry, message = state.error)
        }
        else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BrandGreen)
        }
    }
}
