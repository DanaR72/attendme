package com.attendme.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record OpenSessionRequest(
        @Min(value = 1, message = "يجب أن يكون وقت التأخير بين 1 و 60 دقيقة")
        @Max(value = 60, message = "يجب أن يكون وقت التأخير بين 1 و 60 دقيقة")
        Integer lateAfterMin) {
}
