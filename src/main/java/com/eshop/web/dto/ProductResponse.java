package com.eshop.web.dto;

import com.eshop.entity.Product;

import java.math.BigDecimal;

/**
 * Vue publique d'un produit.
 */
public record ProductResponse(Long id, String name, String description, BigDecimal price, Integer stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock());
    }
}
