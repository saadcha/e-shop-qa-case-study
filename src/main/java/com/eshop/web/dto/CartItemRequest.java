package com.eshop.web.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Requete d'ajout d'un article au panier.
 */
public record CartItemRequest(
        @NotNull(message = "l'identifiant du produit est obligatoire")
        Long productId,

        @NotNull(message = "la quantite est obligatoire")
        Integer quantity) {
}
