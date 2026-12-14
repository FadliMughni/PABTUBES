# StokWarung API

REST API untuk aplikasi stok barang toko kelontong StokWarung. Dibuat dengan Laravel 13, Laravel Sanctum, dan MySQL.

## Kebutuhan

- PHP 8.3 atau lebih baru dengan ekstensi pdo_mysql
- Composer
- MySQL 8 atau MariaDB 10.4 (bawaan XAMPP)

## Cara menjalankan

1. Nyalakan MySQL, lalu impor `database/stokwarung.sql` lewat phpMyAdmin. Berkas ini membuat basis data `stokwarung` beserta data contohnya.
2. Salin `.env.example` menjadi `.env`. Ubah bagian `DB_` jika pengguna atau password MySQL berbeda.
3. Jalankan:

   ```
   composer install
   php artisan key:generate
   php artisan storage:link
   php artisan serve --host=0.0.0.0 --port=8000
   ```

Langkah 1 bisa diganti dengan membuat basis data kosong bernama `stokwarung`, lalu menjalankan `php artisan migrate --seed`.

## Akun contoh

| Peran | Email | Password |
|---|---|---|
| Pemilik | sari@tokobusari.id | password123 |
| Kasir | rina.kasir@tokobusari.id | password123 |

## Dokumentasi API

Impor `docs/StokWarung.postman_collection.json` ke Postman. Jalankan Login Pemilik dan Login Kasir lebih dulu, karena token disimpan otomatis untuk permintaan lain.

## Pengujian

Buat basis data kosong bernama `stokwarung_test`, lalu jalankan `php artisan test`. Isi basis data itu dihapus setiap kali tes berjalan.
