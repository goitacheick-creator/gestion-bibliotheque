package com.suptechnology.bibliotheque.dto;

/**
 * Réponse retournée après une authentification réussie.
 */
public record AuthResponse(
        String token,
        String tokenType,
        long expiresIn,
        String username,
        String role
) {
}