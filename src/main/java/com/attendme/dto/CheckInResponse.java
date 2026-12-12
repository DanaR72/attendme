package com.attendme.dto;

import com.attendme.entity.AttendanceStatus;

import java.time.LocalDateTime;

public record CheckInResponse(Long sessionId, AttendanceStatus status, LocalDateTime checkedInAt) {
}
