package com.example.sikobar.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val IdLocale: Locale = Locale.forLanguageTag("id-ID")

/** 38500 -> "Rp38.500" */
fun rupiah(value: Long): String {
    val negative = value < 0
    val digits = kotlin.math.abs(value).toString()
    val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
    return (if (negative) "-Rp" else "Rp") + grouped
}

/** 12400000 -> "Rp12,4 jt" */
fun compactRupiah(value: Long): String = when {
    value >= 1_000_000_000 -> "Rp" + String.format(IdLocale, "%.1f", value / 1_000_000_000.0) + " M"
    value >= 1_000_000 -> "Rp" + String.format(IdLocale, "%.1f", value / 1_000_000.0) + " jt"
    else -> rupiah(value)
}

/** "07 Des 2026" */
fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", IdLocale).format(Date(millis))

/** "10:24" */
fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", IdLocale).format(Date(millis))

/** "Hari ini · 10:24" atau "02 Des 2026 · 10:24" */
fun formatDayTime(millis: Long, now: Long = System.currentTimeMillis()): String {
    val day = if (isSameDay(millis, now)) "Hari ini" else formatDate(millis)
    return "$day · ${formatTime(millis)}"
}

// DatePicker memakai milidetik UTC tengah malam untuk tanggal yang dipilih,
// jadi tanggal pilihan dibaca dengan zona UTC, sedangkan "hari ini" dengan zona HP.
private val Utc: TimeZone = TimeZone.getTimeZone("UTC")

/** Tanggal dari DatePicker untuk ditampilkan, mis. "18 Des 2026". */
fun formatPickerDate(utcMillis: Long): String =
    SimpleDateFormat("dd MMM yyyy", IdLocale).apply { timeZone = Utc }.format(Date(utcMillis))

/** Tanggal dari DatePicker dalam format API, mis. "2026-12-18". */
fun toApiDate(utcMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = Utc }.format(Date(utcMillis))

/** Tanggal hari ini menurut HP dalam format API. */
fun todayApiDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/** Hari ini dalam bentuk yang dipakai DatePicker. */
fun todayPickerMillis(): Long =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = Utc }.parse(todayApiDate())!!.time

fun isSameDay(a: Long, b: Long): Boolean {
    val ca = Calendar.getInstance().apply { timeInMillis = a }
    val cb = Calendar.getInstance().apply { timeInMillis = b }
    return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
        ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
}

/** Sapaan sesuai jam: pagi / siang / sore / malam. */
fun greeting(now: Long = System.currentTimeMillis()): String {
    val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..10 -> "Selamat pagi,"
        in 11..14 -> "Selamat siang,"
        in 15..17 -> "Selamat sore,"
        else -> "Selamat malam,"
    }
}

/**
 * Waktu transaksi dari server. Jam pencatatan hanya dipakai jika tanggalnya sama,
 * karena transaksi bisa dicatat untuk tanggal sebelumnya.
 */
fun parseServerTime(date: String, createdAt: String): Long {
    val (pattern, text) = if (createdAt.startsWith(date)) "yyyy-MM-dd'T'HH:mm:ssXXX" to createdAt else "yyyy-MM-dd" to date
    return SimpleDateFormat(pattern, Locale.US).parse(text)?.time ?: 0
}

fun isValidEmail(email: String): Boolean =
    Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email.trim())
