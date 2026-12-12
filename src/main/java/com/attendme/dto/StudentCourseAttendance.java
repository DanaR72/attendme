package com.attendme.dto;

import java.util.List;

public record StudentCourseAttendance(Long sectionId, String courseCode, String courseTitle, String sectionNo,
                                      String instructorName, int absenceLimitPct, long closedSessions,
                                      long present, long late, long absent, double absencePct, boolean warning,
                                      List<SessionRecord> sessions) {

    public record SessionRecord(Long sessionId, java.time.LocalDateTime date, String status) {
    }
}
