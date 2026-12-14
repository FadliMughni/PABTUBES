<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class KasirRequest extends FormRequest
{
    public function rules(): array
    {
        return [
            'nama' => ['required', 'string', 'max:100'],
            'email' => ['required', 'email', 'max:100', 'unique:users,email'],
            'password' => ['required', 'string', 'min:6', 'max:72'],
        ];
    }
}
