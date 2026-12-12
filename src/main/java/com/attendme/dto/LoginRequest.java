package com.attendme.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        @Size(max = 120, message = "البريد الإلكتروني طويل جداً")
        String email,

        @NotBlank(message = "كلمة المرور مطلوبة")
        @Size(min = 8, max = 64, message = "يجب أن تتكون كلمة المرور من 8 إلى 64 حرفاً")
        String password) {
}
