package com.attendme.config;

import com.attendme.entity.Role;

public record AuthUser(Long id, String fullName, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
