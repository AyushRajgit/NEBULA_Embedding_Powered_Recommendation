package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.AuthResponse;
import com.backend.Recommendation_System.entity.UserAccount;
import com.backend.Recommendation_System.repository.UserAccountRepository;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Set<String> adminEmails;

    public AuthService(UserAccountRepository users, PasswordEncoder passwordEncoder, JwtService jwtService,
                       @Value("${security.admin-emails:}") String adminEmails) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.adminEmails = java.util.Arrays.stream(adminEmails.split(","))
                .map(String::trim).filter(email -> !email.isEmpty())
                .map(this::normalizeEmail).collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public AuthResponse register(String fullName, String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (users.existsByEmail(normalizedEmail)) throw new AuthException("An account with this email already exists.");
        UserAccount user = users.save(new UserAccount(fullName.trim(), normalizedEmail,
                passwordEncoder.encode(password), roleFor(normalizedEmail, "USER")));
        return response(user, false);
    }

    @Transactional(readOnly = true)
    public Optional<AuthResponse> login(String email, String password, boolean rememberMe) {
        return users.findByEmail(normalizeEmail(email))
                .filter(user -> passwordEncoder.matches(password, user.getPasswordHash()))
                .map(user -> response(user, rememberMe));
    }

    @Transactional(readOnly = true)
    public Optional<AuthResponse.UserSummary> currentUser(String email) {
        return users.findByEmail(normalizeEmail(email)).map(this::summary);
    }

    private AuthResponse response(UserAccount user, boolean rememberMe) {
        JwtService.IssuedToken token = jwtService.issue(user.getEmail(), user.getFullName(), roleFor(user), rememberMe);
        return new AuthResponse(token.value(), "Bearer", token.expiresAt(), summary(user));
    }

    private AuthResponse.UserSummary summary(UserAccount user) {
        return new AuthResponse.UserSummary(user.getId(), user.getFullName(), user.getEmail(), roleFor(user));
    }

    private String roleFor(UserAccount user) {
        return roleFor(user.getEmail(), user.getRole());
    }

    private String roleFor(String email, String currentRole) {
        return adminEmails.contains(normalizeEmail(email)) || "ADMIN".equalsIgnoreCase(currentRole) ? "ADMIN" : "USER";
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
