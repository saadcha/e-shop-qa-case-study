package com.eshop.web.dto;

import java.math.BigDecimal;

/**
 * Vue d'une ligne du panier.
 */
public record CartItemResponse(Long id, Long productId, String productName, BigDecimal unitPrice, Integer quantity) {
}
