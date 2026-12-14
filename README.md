# StokWarung (Android)

Aplikasi stok barang untuk toko kelontong. Dibuat dengan Kotlin dan Jetpack Compose, dan mengambil data dari StokWarung API.

## Cara menjalankan

1. Jalankan StokWarung API sesuai README di folder `stokwarung-api`.
2. Buka folder ini di Android Studio, lalu jalankan di emulator.

Emulator memakai alamat `http://10.0.2.2:8000/api/`. Untuk HP, ganti `API_URL` di `gradle.properties` dengan IP laptop, misalnya `http://192.168.1.10:8000/api/`, lalu build ulang. HP dan laptop harus memakai Wi-Fi yang sama.

## Susunan kode

| Folder | Isi |
|---|---|
| `data/remote` | Daftar endpoint, bentuk JSON, dan interceptor token |
| `data/repository` | Memanggil API dan mengubah kegagalan menjadi pesan |
| `data/SessionManager.kt` | Token dan data pengguna di DataStore |
| `ui/ViewModels.kt` | ViewModel untuk akun, produk, kategori, stok, dan kasir |
| `ui/SikobarApp.kt` | Navigasi dan sambungan ViewModel ke layar |
| `ui/screens` | Tampilan setiap layar |

## Pengujian

- `gradlew testDebugUnitTest` menguji sambungan API dengan server tiruan.
- `gradlew connectedDebugAndroidTest` menguji alur aplikasi di emulator. Server harus menyala dan berisi data contoh (`php artisan migrate:fresh --seed`).
