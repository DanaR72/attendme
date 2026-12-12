package com.attendme.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
        @NotNull(message = "الطالب مطلوب") Long studentId,
        @NotNull(message = "الشعبة مطلوبة") Long sectionId) {
}
