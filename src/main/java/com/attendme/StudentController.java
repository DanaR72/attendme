package com.attendme.controller;

import com.attendme.config.AuthUser;
import com.attendme.dto.OpenSessionForStudent;
import com.attendme.dto.StudentCourseAttendance;
import com.attendme.service.CheckInService;
import com.attendme.service.ReportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final CheckInService checkInService;
    private final ReportService reportService;

    public StudentController(CheckInService checkInService, ReportService reportService) {
        this.checkInService = checkInService;
        this.reportService = reportService;
    }

    @GetMapping("/student/open-sessions")
    public List<OpenSessionForStudent> openSessions(@AuthenticationPrincipal AuthUser me) {
        return checkInService.openSessions(me.id());
    }

    @GetMapping("/me/attendance")
    public List<StudentCourseAttendance> myAttendance(@AuthenticationPrincipal AuthUser me) {
        return reportService.studentAttendance(me.id());
    }
}
