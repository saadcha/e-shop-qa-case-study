package com.eshop.web.dto;

import java.math.BigDecimal;

/**
 * Vue d'une ligne de commande.
 */
public record OrderItemResponse(Long id, String productName, Integer quantity, BigDecimal unitPrice) {
}
