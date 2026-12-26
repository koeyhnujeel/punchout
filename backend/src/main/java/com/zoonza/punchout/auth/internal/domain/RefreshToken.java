package com.zoonza.punchout.auth.internal.domain;

import lombok.Getter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Getter
public class RefreshToken {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UUID familyId;
    private final String secret;

    private RefreshToken(UUID familyId, String secret) {
        this.familyId = familyId;
        this.secret = secret;
    }

    public static RefreshToken issue() {
        return new RefreshToken(UUID.randomUUID(), newSecret());
    }

    public static Optional<RefreshToken> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }

        String[] parts = value.split("\\.", 2);
        if (parts.length != 2 || parts[1].isEmpty()) {
            return Optional.empty();
        }

        try {
            return Optional.of(new RefreshToken(UUID.fromString(parts[0]), parts[1]));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public RefreshToken rotate() {
        return new RefreshToken(this.familyId, newSecret());
    }

    public String value() {
        return this.familyId + "." + this.secret;
    }

    public String hash() {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] digest = sha256.digest(secret.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다", e);
        }
    }

    private static String newSecret() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
