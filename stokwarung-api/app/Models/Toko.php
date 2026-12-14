<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Toko extends Model
{
    protected $table = 'toko';

    protected $fillable = ['nama', 'alamat', 'telepon'];

    public function users(): HasMany
    {
        return $this->hasMany(User::class);
    }

    public function kategori(): HasMany
    {
        return $this->hasMany(Kategori::class);
    }

    public function produk(): HasMany
    {
        return $this->hasMany(Produk::class);
    }
}
