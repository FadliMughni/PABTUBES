<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class PasswordRequest extends FormRequest
{
    public function rules(): array
    {
        return [
            'password_lama' => ['required', 'current_password:sanctum'],
            'password' => ['required', 'string', 'min:6', 'max:72', 'confirmed'],
        ];
    }
}
