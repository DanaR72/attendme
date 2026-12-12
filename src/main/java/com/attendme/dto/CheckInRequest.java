package com.attendme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CheckInRequest(
        @NotBlank(message = "رمز الجلسة مطلوب")
        @Pattern(regexp = "^\\d{6}$", message = "يجب أن يتكون رمز الجلسة من 6 أرقام تماماً")
        String code) {
}
