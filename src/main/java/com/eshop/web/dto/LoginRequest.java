package com.eshop.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Requete de connexion.
 */
public record LoginRequest(
        @NotBlank(message = "l'email est obligatoire")
        String email,

        @NotBlank(message = "le mot de passe est obligatoire")
        String password) {
}
