package com.attendme.dto;

import com.attendme.entity.Role;
import com.attendme.entity.User;

public record UserResponse(Long id, String universityId, String fullName, String email, Role role) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getUniversityId(), u.getFullName(), u.getEmail(), u.getRole());
    }
}
