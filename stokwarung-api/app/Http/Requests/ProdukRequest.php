<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class ProdukRequest extends FormRequest
{
    public function rules(): array
    {
        $tokoId = $this->user()->toko_id;

        return [
            'nama' => ['required', 'string', 'max:100'],
            'kategori_id' => ['required', 'integer', Rule::exists('kategori', 'id')->where('toko_id', $tokoId)],
            'sku' => [
                'nullable', 'string', 'max:50',
                Rule::unique('produk', 'sku')->where('toko_id', $tokoId)->ignore($this->route('id')),
            ],
            'satuan' => ['required', 'string', 'max:20'],
            'harga_beli' => ['required', 'integer', 'min:0', 'max:4000000000'],
            'harga_jual' => ['required', 'integer', 'gte:harga_beli', 'max:4000000000'],
            // Hanya dipakai saat menambah produk.
            'stok_awal' => ['nullable', 'integer', 'min:0', 'max:999999'],
            'stok_minimum' => ['required', 'integer', 'min:0', 'max:999999'],
            'supplier' => ['nullable', 'string', 'max:100'],
            'foto' => ['nullable', 'file', 'mimes:jpg,jpeg,png', 'max:2048'],
        ];
    }

    public function messages(): array
    {
        return [
            'harga_jual.gte' => 'Harga jual tidak boleh lebih rendah dari harga beli',
            'sku.unique' => 'SKU sudah dipakai produk lain',
        ];
    }
}
