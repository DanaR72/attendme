package com.attendme.controller;

import com.attendme.config.AuthUser;
import com.attendme.dto.CheckInRequest;
import com.attendme.dto.CheckInResponse;
import com.attendme.service.CheckInService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/sessions/{id}/check-in")
    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckInResponse checkIn(@PathVariable("id") Long sessionId,
                                   @Valid @RequestBody CheckInRequest request,
                                   @AuthenticationPrincipal AuthUser me) {
        return checkInService.checkIn(me.id(), sessionId, request.code());
    }
}
