package com.attendme.dto;

import jakarta.validation.constraints.*;

public record CourseRequest(
        @NotBlank(message = "رمز المقرر مطلوب")
        @Size(max = 10, message = "رمز المقرر طويل جداً")
        String code,

        @NotBlank(message = "اسم المقرر مطلوب")
        @Size(max = 120, message = "اسم المقرر طويل جداً")
        String title,

        @NotNull(message = "حد الغياب مطلوب")
        @Min(value = 1, message = "يجب أن يكون حد الغياب بين 1 و 100")
        @Max(value = 100, message = "يجب أن يكون حد الغياب بين 1 و 100")
        Integer absenceLimitPct) {
}
