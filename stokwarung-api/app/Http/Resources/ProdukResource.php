<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class ProdukResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'kategori_id' => $this->kategori_id,
            'kategori' => $this->kategori?->nama,
            'nama' => $this->nama,
            'sku' => $this->sku,
            'satuan' => $this->satuan,
            'harga_beli' => $this->harga_beli,
            'harga_jual' => $this->harga_jual,
            'stok' => $this->stok,
            'stok_minimum' => $this->stok_minimum,
            'status' => $this->status,
            'supplier' => $this->supplier,
            // Mengikuti alamat yang dipakai aplikasi (10.0.2.2 atau IP laptop), bukan APP_URL.
            'foto_url' => $this->foto ? $request->getSchemeAndHttpHost().'/storage/'.$this->foto : null,
        ];
    }
}
