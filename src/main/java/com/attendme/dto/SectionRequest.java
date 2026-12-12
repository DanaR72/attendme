package com.attendme.dto;

import jakarta.validation.constraints.*;

public record SectionRequest(
        @NotNull(message = "المقرر مطلوب") Long courseId,
        @NotNull(message = "المحاضر مطلوب") Long instructorId,
        @NotBlank(message = "رقم الشعبة مطلوب") @Size(max = 10) String sectionNo,
        @NotBlank(message = "الفصل الدراسي مطلوب") @Size(max = 20) String term) {
}
