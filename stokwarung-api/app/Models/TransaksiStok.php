<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class TransaksiStok extends Model
{
    protected $table = 'transaksi_stok';

    protected $fillable = ['produk_id', 'user_id', 'jenis', 'jumlah', 'tanggal', 'keterangan'];

    /** Produk yang sudah dihapus tetap terbaca supaya riwayatnya utuh. */
    public function produk(): BelongsTo
    {
        return $this->belongsTo(Produk::class)->withTrashed();
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    /** Pemilik melihat semua transaksi tokonya, kasir hanya catatannya sendiri. */
    public function scopeTerlihatOleh(Builder $query, User $user): void
    {
        $query->whereHas('produk', fn ($q) => $q->where('toko_id', $user->toko_id));

        if (! $user->isPemilik()) {
            $query->where('user_id', $user->id);
        }
    }
}
