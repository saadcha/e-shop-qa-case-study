package com.eshop.web.dto;

/**
 * Reponse d'authentification : token JWT + profil minimal.
 */
public record AuthResponse(String token, String email, String role) {
}
