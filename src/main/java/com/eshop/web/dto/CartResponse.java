package com.eshop.web.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Vue complete du panier avec le total calcule.
 */
public record CartResponse(Long id, List<CartItemResponse> items, BigDecimal total) {
}
