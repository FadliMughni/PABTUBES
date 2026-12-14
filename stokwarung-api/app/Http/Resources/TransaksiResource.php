<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class TransaksiResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'produk_id' => $this->produk_id,
            'produk' => $this->produk->nama,
            'satuan' => $this->produk->satuan,
            'jenis' => $this->jenis,
            'jumlah' => $this->jumlah,
            'tanggal' => $this->tanggal,
            'keterangan' => $this->keterangan,
            'dicatat_oleh' => $this->user->nama,
            'stok_sekarang' => $this->produk->stok,
            'dibuat_pada' => $this->created_at->toIso8601String(),
        ];
    }
}
