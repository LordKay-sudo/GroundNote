package dev.groundnote.dto;

import dev.groundnote.domain.AppRole;

import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        UUID userId,
        String email,
        String fullName,
        AppRole role,
        String initials
) {
    public static AuthResponse of(String token, UUID userId, String email, String fullName, AppRole role) {
        String initials = fullName.chars()
                .filter(Character::isLetter)
                .mapToObj(c -> String.valueOf((char) c))
                .limit(2)
                .reduce("", String::concat)
                .toUpperCase();
        return new AuthResponse(token, "Bearer", userId, email, fullName, role, initials);
    }
}
