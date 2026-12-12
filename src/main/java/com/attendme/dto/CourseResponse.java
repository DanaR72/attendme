package com.attendme.dto;

import com.attendme.entity.Course;

public record CourseResponse(Long id, String code, String title, Integer absenceLimitPct) {
    public static CourseResponse from(Course c) {
        return new CourseResponse(c.getId(), c.getCode(), c.getTitle(), c.getAbsenceLimitPct());
    }
}
