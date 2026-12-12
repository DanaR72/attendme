package com.attendme.controller;

import com.attendme.config.AuthUser;
import com.attendme.dto.LoginRequest;
import com.attendme.dto.LoginResponse;
import com.attendme.dto.UserResponse;
import com.attendme.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal AuthUser me) {
        return authService.me(me.id());
    }
}
