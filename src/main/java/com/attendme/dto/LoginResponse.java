package com.attendme.dto;

public record LoginResponse(String token, long expiresIn, UserResponse user) {
}
