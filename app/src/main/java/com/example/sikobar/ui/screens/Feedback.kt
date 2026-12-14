package com.example.sikobar.ui.screens

import android.content.Context
import android.widget.Toast

fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

/** Untuk menu yang belum dibuat di kerangka ini. */
fun showComingSoon(context: Context) = showToast(context, "Fitur ini segera hadir")
