package com.omnistore.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Service
public class TokenService {

    private static final String HMAC_ALG = "HmacSHA256";

    private final byte[] secretBytes;
    private final long ttlSeconds;

    public TokenService(
            @Value("${app.auth.token-secret:omnistore-dev-secret-key-change-in-production-2026}") String secret,
            @Value("${app.auth.token-ttl-hours:24}") long ttlHours
    ) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlHours * 3600L;
    }

    public IssuedToken issue(String username, String role) {
        long exp = Instant.now().getEpochSecond() + ttlSeconds;
        String payload = username + "|" + role + "|" + exp;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return new IssuedToken(encodedPayload + "." + signature, exp);
    }

    public Optional<TokenClaims> verify(String token) {
        if (token == null || !token.contains(".")) return Optional.empty();
        String[] parts = token.split("\\.");
        if (parts.length != 2) return Optional.empty();

        String expectedSig = sign(parts[0]);
        if (!MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                parts[1].getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }

        try {
            String decoded = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String[] fields = decoded.split("\\|");
            if (fields.length != 3) return Optional.empty();

            long exp = Long.parseLong(fields[2]);
            if (Instant.now().getEpochSecond() > exp) {
                return Optional.empty();
            }
            return Optional.of(new TokenClaims(fields[0], fields[1], exp));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot sign auth token", e);
        }
    }

    public record IssuedToken(String token, long expiresAtEpochSeconds) {}
    public record TokenClaims(String username, String role, long expiresAtEpochSeconds) {}
}
