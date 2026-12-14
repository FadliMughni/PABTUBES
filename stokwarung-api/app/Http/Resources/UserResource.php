<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class UserResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'nama' => $this->nama,
            'email' => $this->email,
            'role' => $this->role,
            'aktif' => $this->aktif,
            'toko' => $this->whenLoaded('toko', fn () => [
                'id' => $this->toko->id,
                'nama' => $this->toko->nama,
                'alamat' => $this->toko->alamat,
                'telepon' => $this->toko->telepon,
            ]),
        ];
    }
}
