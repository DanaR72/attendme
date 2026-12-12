package com.attendme.dto;

import com.attendme.entity.AttendanceStatus;

import java.time.LocalDateTime;

public record AttendanceRow(Long studentId, String universityId, String fullName,
                            AttendanceStatus status, LocalDateTime checkedInAt) {
}
