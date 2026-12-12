package com.attendme.dto;

import com.attendme.entity.AttendanceStatus;

import java.time.LocalDateTime;

public record OpenSessionForStudent(Long sessionId, String courseCode, String courseTitle, String sectionNo,
                                    String instructorName, LocalDateTime openedAt, Integer lateAfterMin,
                                    AttendanceStatus myStatus) {
}
