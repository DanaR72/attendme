package com.attendme.dto;

public record InstructorSectionResponse(Long sectionId, String courseCode, String courseTitle, String sectionNo,
                                        String term, long enrolledStudents, long closedSessions,
                                        Long openSessionId) {
}
