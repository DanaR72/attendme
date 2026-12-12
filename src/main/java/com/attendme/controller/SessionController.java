package com.attendme.controller;

import com.attendme.config.AuthUser;
import com.attendme.dto.InstructorSectionResponse;
import com.attendme.dto.OpenSessionRequest;
import com.attendme.dto.SessionAttendanceResponse;
import com.attendme.dto.SessionResponse;
import com.attendme.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/instructor/sections")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public List<InstructorSectionResponse> mySections(@AuthenticationPrincipal AuthUser me) {
        return sessionService.mySections(me.id());
    }

    @PostMapping("/sections/{id}/sessions")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse open(@PathVariable("id") Long sectionId,
                                @Valid @RequestBody(required = false) OpenSessionRequest request,
                                @AuthenticationPrincipal AuthUser me) {
        Integer late = request == null ? null : request.lateAfterMin();
        return sessionService.open(me, sectionId, late);
    }

    @PatchMapping("/sessions/{id}/close")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public SessionAttendanceResponse close(@PathVariable("id") Long sessionId, @AuthenticationPrincipal AuthUser me) {
        return sessionService.close(me, sessionId);
    }

    @GetMapping("/sessions/{id}/attendance")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    public SessionAttendanceResponse attendance(@PathVariable("id") Long sessionId, @AuthenticationPrincipal AuthUser me) {
        return sessionService.attendance(me, sessionId);
    }
}
