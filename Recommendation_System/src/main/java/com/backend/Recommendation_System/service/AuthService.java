package com.backend.Recommendation_System.service;

import com.backend.Recommendation_System.dto.AuthResponse;
import com.backend.Recommendation_System.entity.UserAccount;
import com.backend.Recommendation_System.repository.UserAccountRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import java.io.IOException;
import java.security.GeneralSecurityException;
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
    private final GoogleIdTokenVerifier googleTokenVerifier;

    public AuthService(UserAccountRepository users, PasswordEncoder passwordEncoder, JwtService jwtService,
                       @Value("${security.admin-emails}") String adminEmails,
                       @Value("${security.google.client-id:}") String googleClientId) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.adminEmails = java.util.Arrays.stream(adminEmails.split(","))
                .map(String::trim).filter(email -> !email.isEmpty())
                .map(this::normalizeEmail).collect(Collectors.toUnmodifiableSet());
        String clientId = googleClientId == null ? "" : googleClientId.trim();
        this.googleTokenVerifier = clientId.isEmpty() ? null : new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Set.of(clientId))
                .build();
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
                .filter(user -> user.getPasswordHash() != null && passwordEncoder.matches(password, user.getPasswordHash()))
                .map(user -> response(user, rememberMe));
    }

    public boolean googleSignInConfigured() {
        return googleTokenVerifier != null;
    }

    @Transactional
    public Optional<AuthResponse> loginWithGoogle(String credential) {
        if (googleTokenVerifier == null) return Optional.empty();

        final GoogleIdToken verifiedToken;
        try {
            verifiedToken = googleTokenVerifier.verify(credential);
        } catch (IOException | GeneralSecurityException exception) {
            throw new IllegalStateException("Google token verification is temporarily unavailable.", exception);
        }
        if (verifiedToken == null) return Optional.empty();

        GoogleIdToken.Payload payload = verifiedToken.getPayload();
        String googleSubject = payload.getSubject();
        String emailClaim = payload.getEmail();
        if (googleSubject == null || googleSubject.isBlank() || emailClaim == null
                || emailClaim.isBlank() || !Boolean.TRUE.equals(payload.getEmailVerified())) {
            return Optional.empty();
        }

        String email = normalizeEmail(emailClaim);
        Optional<UserAccount> byGoogleSubject = users.findByGoogleSubject(googleSubject);
        if (byGoogleSubject.isPresent()) return byGoogleSubject.map(user -> response(user, false));

        Optional<UserAccount> byEmail = users.findByEmail(email);
        if (byEmail.isPresent()) {
            UserAccount existing = byEmail.get();
            if (existing.getGoogleSubject() != null) return Optional.empty();
            // Link an existing password account only when Google is authoritative for this address.
            if (existing.getPasswordHash() != null && !isAuthoritativeGoogleEmail(email, payload)) {
                return Optional.empty();
            }
            existing.setGoogleSubject(googleSubject);
            users.save(existing);
            return Optional.of(response(existing, false));
        }

        String fullName = payload.get("name") instanceof String name && !name.isBlank()
                ? name.trim() : email.substring(0, email.indexOf('@'));
        if (fullName.length() > 100) fullName = fullName.substring(0, 100);
        UserAccount user = new UserAccount(fullName, email, null, roleFor(email, "USER"));
        user.setGoogleSubject(googleSubject);
        return Optional.of(response(users.save(user), false));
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

    private boolean isAuthoritativeGoogleEmail(String email, GoogleIdToken.Payload payload) {
        return email.endsWith("@gmail.com")
                || (payload.getHostedDomain() != null && !payload.getHostedDomain().isBlank());
    }
}
