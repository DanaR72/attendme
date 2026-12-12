package com.attendme.dto;

import com.attendme.entity.Enrollment;

public record EnrollmentResponse(Long id, Long studentId, String studentName, String universityId,
                                 Long sectionId, String sectionLabel) {
    public static EnrollmentResponse from(Enrollment e) {
        return new EnrollmentResponse(e.getId(), e.getStudent().getId(), e.getStudent().getFullName(),
                e.getStudent().getUniversityId(), e.getSection().getId(), e.getSection().label());
    }
}
