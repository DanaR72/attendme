package com.attendme.controller;

import com.attendme.config.AuthUser;
import com.attendme.dto.SectionReport;
import com.attendme.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sections")
    public List<SectionReport> sections(@RequestParam(name = "term", required = false) String term,
                                        @AuthenticationPrincipal AuthUser me) {
        return reportService.sectionReports(me, term);
    }

    @GetMapping("/sections/{id}/export")
    public ResponseEntity<byte[]> export(@PathVariable("id") Long sectionId, @AuthenticationPrincipal AuthUser me) {
        byte[] csv = reportService.exportCsv(me, sectionId).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"section-" + sectionId + "-attendance.csv\"")
                .body(csv);
    }
}
