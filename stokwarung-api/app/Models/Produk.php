<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\SoftDeletes;

class Produk extends Model
{
    use SoftDeletes;

    protected $table = 'produk';

    /** Kolom stok sengaja tidak ada di sini: stok hanya berubah lewat catatStok(). */
    protected $fillable = [
        'toko_id', 'kategori_id', 'nama', 'sku', 'satuan',
        'harga_beli', 'harga_jual', 'stok_minimum', 'supplier', 'foto',
    ];

    protected $attributes = ['stok' => 0];

    /** Isian form-data datang sebagai teks, sedangkan API harus mengirim angka. */
    protected function casts(): array
    {
        return [
            'kategori_id' => 'integer', 'harga_beli' => 'integer', 'harga_jual' => 'integer',
            'stok' => 'integer', 'stok_minimum' => 'integer',
        ];
    }

    public function kategori(): BelongsTo
    {
        return $this->belongsTo(Kategori::class);
    }

    public function transaksi(): HasMany
    {
        return $this->hasMany(TransaksiStok::class);
    }

    public function getStatusAttribute(): string
    {
        return match (true) {
            $this->stok <= 0 => 'habis',
            $this->stok <= $this->stok_minimum => 'menipis',
            default => 'aman',
        };
    }

    public function scopeStatus(Builder $query, string $status): void
    {
        match ($status) {
            'habis' => $query->where('stok', 0),
            'menipis' => $query->where('stok', '>', 0)->whereColumn('stok', '<=', 'stok_minimum'),
            'aman' => $query->where('stok', '>', 0)->whereColumn('stok', '>', 'stok_minimum'),
        };
    }

    /**
     * Menyimpan transaksi dan mengubah stok. Panggil di dalam DB::transaction
     * dengan baris produk yang sudah dikunci.
     */
    public function catatStok(User $user, string $jenis, int $jumlah, ?string $keterangan, ?string $tanggal = null): TransaksiStok
    {
        $this->stok += $jenis === 'masuk' ? $jumlah : -$jumlah;
        $this->save();

        return $this->transaksi()->create([
            'user_id' => $user->id,
            'jenis' => $jenis,
            'jumlah' => $jumlah,
            'tanggal' => $tanggal ?? today()->toDateString(),
            'keterangan' => $keterangan,
        ]);
    }
}
