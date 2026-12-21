package com.backend.Recommendation_System.dto;

import java.time.Instant;

public record AuthResponse(String accessToken, String tokenType, Instant expiresAt, UserSummary user) {
    public record UserSummary(Long id, String fullName, String email, String role) {}
}
