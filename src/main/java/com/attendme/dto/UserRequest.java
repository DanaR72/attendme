package com.attendme.dto;

import com.attendme.entity.Role;
import jakarta.validation.constraints.*;

public record UserRequest(
        @NotBlank(message = "الرقم الجامعي مطلوب")
        @Pattern(regexp = "^\\d{8,10}$", message = "يجب أن يتكون الرقم الجامعي من 8 إلى 10 أرقام")
        String universityId,

        @NotBlank(message = "الاسم الكامل مطلوب")
        @Size(max = 100, message = "الاسم الكامل طويل جداً")
        String fullName,

        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        @Size(max = 120, message = "البريد الإلكتروني طويل جداً")
        String email,

        @Size(min = 8, max = 64, message = "يجب أن تتكون كلمة المرور من 8 إلى 64 حرفاً")
        String password,

        @NotNull(message = "الدور مطلوب")
        Role role) {
}
