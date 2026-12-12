package com.attendme.controller;

import com.attendme.config.AuthUser;
import com.attendme.dto.*;
import com.attendme.service.AdminService;
import com.attendme.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ReportService reportService;

    public AdminController(AdminService adminService, ReportService reportService) {
        this.adminService = adminService;
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public AdminSummary summary() {
        return reportService.adminSummary();
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.listUsers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody UserRequest req) {
        return adminService.createUser(req);
    }

    @PutMapping("/users/{id}")
    public UserResponse updateUser(@PathVariable("id") Long id, @Valid @RequestBody UserRequest req) {
        return adminService.updateUser(id, req);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable("id") Long id, @AuthenticationPrincipal AuthUser me) {
        adminService.deleteUser(me, id);
    }

    @GetMapping("/courses")
    public List<CourseResponse> courses() {
        return adminService.listCourses();
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse createCourse(@Valid @RequestBody CourseRequest req) {
        return adminService.createCourse(req);
    }

    @PutMapping("/courses/{id}")
    public CourseResponse updateCourse(@PathVariable("id") Long id, @Valid @RequestBody CourseRequest req) {
        return adminService.updateCourse(id, req);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable("id") Long id) {
        adminService.deleteCourse(id);
    }

    @GetMapping("/sections")
    public List<SectionResponse> sections() {
        return adminService.listSections();
    }

    @PostMapping("/sections")
    @ResponseStatus(HttpStatus.CREATED)
    public SectionResponse createSection(@Valid @RequestBody SectionRequest req) {
        return adminService.createSection(req);
    }

    @PutMapping("/sections/{id}")
    public SectionResponse updateSection(@PathVariable("id") Long id, @Valid @RequestBody SectionRequest req) {
        return adminService.updateSection(id, req);
    }

    @DeleteMapping("/sections/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSection(@PathVariable("id") Long id) {
        adminService.deleteSection(id);
    }

    @GetMapping("/enrollments")
    public List<EnrollmentResponse> enrollments() {
        return adminService.listEnrollments();
    }

    @PostMapping("/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse createEnrollment(@Valid @RequestBody EnrollmentRequest req) {
        return adminService.createEnrollment(req);
    }

    @DeleteMapping("/enrollments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEnrollment(@PathVariable("id") Long id) {
        adminService.deleteEnrollment(id);
    }
}
