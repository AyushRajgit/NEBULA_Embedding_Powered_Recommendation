package com.backend.Recommendation_System.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private static final String HEADER = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    private static final long SESSION_SECONDS = 12 * 60 * 60;
    private static final long REMEMBERED_SECONDS = 7 * 24 * 60 * 60;

    private final ObjectMapper objectMapper;
    private final byte[] secret;

    public JwtService(ObjectMapper objectMapper, @Value("${security.jwt.secret}") String secret) {
        this.objectMapper = objectMapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) {
            throw new IllegalStateException("security.jwt.secret must contain at least 32 bytes");
        }
    }

    public IssuedToken issue(String email, String fullName, String role, boolean rememberMe) {
        Instant expiresAt = Instant.now().plusSeconds(rememberMe ? REMEMBERED_SECONDS : SESSION_SECONDS);
        try {
            byte[] payload = objectMapper.writeValueAsBytes(Map.of(
                    "sub", email,
                    "name", fullName,
                    "roles", List.of("ROLE_" + role),
                    "iat", Instant.now().getEpochSecond(),
                    "exp", expiresAt.getEpochSecond()
            ));
            String unsigned = HEADER + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload);
            return new IssuedToken(unsigned + "." + sign(unsigned), expiresAt);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not create access token", exception);
        }
    }

    public TokenClaims verify(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;
            String unsigned = parts[0] + "." + parts[1];
            byte[] supplied = Base64.getUrlDecoder().decode(parts[2]);
            byte[] expected = Base64.getUrlDecoder().decode(sign(unsigned));
            if (!MessageDigest.isEqual(supplied, expected)) return null;
            var payload = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (!payload.hasNonNull("sub") || payload.path("exp").asLong(0) <= Instant.now().getEpochSecond()) return null;
            List<String> roles = new java.util.ArrayList<>();
            payload.path("roles").forEach(role -> roles.add(role.asText()));
            if (roles.isEmpty()) roles.add("ROLE_USER");
            return new TokenClaims(payload.path("sub").asText(), List.copyOf(roles));
        } catch (Exception exception) {
            return null;
        }
    }

    private String sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }

    public record IssuedToken(String value, Instant expiresAt) {}
    public record TokenClaims(String subject, List<String> roles) {}
}
