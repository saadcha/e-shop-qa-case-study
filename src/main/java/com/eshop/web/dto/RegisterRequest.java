package com.eshop.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Requete d'inscription d'un nouveau client.
 */
public record RegisterRequest(
        @NotBlank(message = "l'email est obligatoire")
        @Email(message = "l'email doit etre valide")
        String email,

        @NotBlank(message = "le mot de passe est obligatoire")
        @Size(min = 6, message = "le mot de passe doit contenir au moins 6 caracteres")
        String password,

        @NotBlank(message = "le nom complet est obligatoire")
        String fullName) {
}
