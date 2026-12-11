package com.eshop.service;

import com.eshop.entity.Cart;
import com.eshop.entity.CartItem;
import com.eshop.entity.Product;
import com.eshop.entity.User;
import com.eshop.exception.ResourceNotFoundException;
import com.eshop.repository.CartRepository;
import com.eshop.repository.ProductRepository;
import com.eshop.repository.UserRepository;
import com.eshop.web.dto.CartItemRequest;
import com.eshop.web.dto.CartItemResponse;
import com.eshop.web.dto.CartResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Gestion du panier de l'utilisateur connecte.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        return toResponse(getOrCreate(userId));
    }

    public CartResponse addItem(Long userId, CartItemRequest request) {
        Cart cart = getOrCreate(userId);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + request.productId()));

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        if (existingItem == null) {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.quantity());
            cart.getItems().add(item);
        } else {
            existingItem.setQuantity(existingItem.getQuantity() + request.quantity());
        }

        cartRepository.save(cart);
        return toResponse(cart);
    }

    public CartResponse updateItemQuantity(Long userId, Long itemId, Integer quantity) {
        Cart cart = getOrCreate(userId);
        CartItem item = findItemOrThrow(cart, itemId);
        item.setQuantity(quantity);
        cartRepository.save(cart);
        return toResponse(cart);
    }

    public void removeItem(Long userId, Long itemId) {
        Cart cart = getOrCreate(userId);
        CartItem item = findItemOrThrow(cart, itemId);
        cart.getItems().remove(item);
        cartRepository.save(cart);
    }

    public void clearCart(Long userId) {
        Cart cart = getOrCreate(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private Cart getOrCreate(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + userId));
            return cartRepository.save(new Cart(user));
        });
    }

    private CartItem findItemOrThrow(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Article introuvable dans le panier : " + itemId));
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity()))
                .toList();

        BigDecimal total = items.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getId(), items, total);
    }
}
