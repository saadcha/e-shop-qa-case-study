package com.eshop.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Requete de creation / modification d'un produit (ADMIN).
 */
public record ProductRequest(
        @NotBlank(message = "le nom est obligatoire")
        String name,

        @Size(max = 1000, message = "la description ne doit pas depasser 1000 caracteres")
        String description,

        @NotNull(message = "le prix est obligatoire")
        BigDecimal price,

        @NotNull(message = "le stock est obligatoire")
        Integer stock) {
}
