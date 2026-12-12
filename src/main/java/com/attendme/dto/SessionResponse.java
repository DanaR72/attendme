package com.attendme.dto;

import com.attendme.entity.Session;
import com.attendme.entity.SessionStatus;

import java.time.LocalDateTime;

public record SessionResponse(Long sessionId, Long sectionId, String courseCode, String courseTitle,
                              String sectionNo, String sessionCode, LocalDateTime openedAt,
                              LocalDateTime closedAt, Integer lateAfterMin, SessionStatus status) {

    public static SessionResponse from(Session s) {
        var sec = s.getSection();
        return new SessionResponse(s.getId(), sec.getId(), sec.getCourse().getCode(), sec.getCourse().getTitle(),
                sec.getSectionNo(), s.getSessionCode(), s.getOpenedAt(), s.getClosedAt(), s.getLateAfterMin(),
                s.getStatus());
    }
}
