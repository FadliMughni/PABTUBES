<?php

// Hanya aturan yang dipakai di app/Http/Requests.
return [
    'before_or_equal' => ':Attribute tidak boleh melewati hari ini',
    'confirmed' => 'Konfirmasi :attribute tidak sama',
    'current_password' => 'Password lama salah',
    'date_format' => ':Attribute harus berformat tahun-bulan-tanggal',
    'email' => 'Format email tidak valid',
    'exists' => ':Attribute tidak ditemukan',
    'file' => ':Attribute harus berupa berkas',
    'in' => ':Attribute tidak valid',
    'integer' => ':Attribute harus berupa angka bulat',
    'max' => [
        'numeric' => ':Attribute maksimal :max',
        'file' => ':Attribute maksimal 2 MB',
        'string' => ':Attribute maksimal :max karakter',
    ],
    'mimes' => ':Attribute harus berformat JPG atau PNG',
    'min' => [
        'numeric' => ':Attribute minimal :min',
        'string' => ':Attribute minimal :min karakter',
    ],
    'required' => ':Attribute wajib diisi',
    'string' => ':Attribute harus berupa teks',
    'unique' => ':Attribute sudah dipakai',
    'uploaded' => ':Attribute gagal diunggah, periksa ukurannya (maksimal 2 MB)',

    'attributes' => [
        'harga_beli' => 'harga beli',
        'harga_jual' => 'harga jual',
        'kategori_id' => 'kategori',
        'nama_toko' => 'nama toko',
        'password_lama' => 'password lama',
        'produk_id' => 'produk',
        'sku' => 'SKU',
        'stok_awal' => 'stok awal',
        'stok_minimum' => 'stok minimum',
    ],
];
