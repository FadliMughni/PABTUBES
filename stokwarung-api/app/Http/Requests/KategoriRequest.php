<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class KategoriRequest extends FormRequest
{
    public function rules(): array
    {
        return [
            'nama' => [
                'required', 'string', 'max:50',
                Rule::unique('kategori', 'nama')
                    ->where('toko_id', $this->user()->toko_id)
                    ->ignore($this->route('id')),
            ],
        ];
    }
}
