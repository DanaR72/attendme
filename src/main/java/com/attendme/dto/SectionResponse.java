package com.attendme.dto;

import com.attendme.entity.Section;

public record SectionResponse(Long id, Long courseId, String courseCode, String courseTitle, Long instructorId,
                              String instructorName, String sectionNo, String term) {
    public static SectionResponse from(Section s) {
        return new SectionResponse(s.getId(), s.getCourse().getId(), s.getCourse().getCode(), s.getCourse().getTitle(),
                s.getInstructor().getId(), s.getInstructor().getFullName(), s.getSectionNo(), s.getTerm());
    }
}
