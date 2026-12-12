package com.attendme.dto;

import java.util.List;

public record SectionReport(Long sectionId, String courseCode, String courseTitle, String sectionNo, String term,
                            String instructorName, int absenceLimitPct, long enrolledStudents,
                            long closedSessions, long present, long late, long absent,
                            double attendanceRate, List<StudentSummary> studentsAtRisk) {

    public record StudentSummary(Long studentId, String universityId, String fullName, long present, long late,
                                 long absent, double absencePct) {
    }
}
