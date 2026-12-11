package com.eshop;

import com.eshop.entity.Cart;
import com.eshop.entity.CartItem;
import com.eshop.entity.Product;
import com.eshop.entity.Role;
import com.eshop.entity.User;
import com.eshop.exception.ResourceNotFoundException;
import com.eshop.repository.CartRepository;
import com.eshop.repository.ProductRepository;
import com.eshop.repository.UserRepository;
import com.eshop.service.CartService;
import com.eshop.web.dto.CartItemRequest;
import com.eshop.web.dto.CartResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service panier.
 */
@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User user() {
        return User.builder()
                .id(1L)
                .email("client@eshop.com")
                .password("hash")
                .fullName("Client Demo")
                .role(Role.CLIENT)
                .build();
    }

    private Product product() {
        return Product.builder()
                .id(10L)
                .name("Souris sans fil")
                .description("Souris ergonomique")
                .price(new BigDecimal("349.00"))
                .stock(10)
                .build();
    }

    @Test
    void addItem_createsNewItemAndComputesTotal() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user()));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product()));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.addItem(1L, new CartItemRequest(10L, 2));

        assertEquals(1, response.items().size());
        assertEquals(2, response.items().get(0).quantity());
        assertEquals(0, response.total().compareTo(new BigDecimal("698.00")));
    }

    @Test
    void addItem_throwsWhenProductMissing() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user()));
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.addItem(1L, new CartItemRequest(99L, 1)));
    }

    @Test
    void removeItem_removesItemFromCart() {
        Cart cart = new Cart(user());
        cart.setId(5L);
        CartItem item = new CartItem();
        item.setId(7L);
        item.setCart(cart);
        item.setProduct(product());
        item.setQuantity(2);
        cart.getItems().add(item);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        cartService.removeItem(1L, 7L);

        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void getCart_emptyCartHasZeroTotal() {
        Cart cart = new Cart(user());
        cart.setId(5L);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        CartResponse response = cartService.getCart(1L);

        assertTrue(response.items().isEmpty());
        assertEquals(0, response.total().compareTo(BigDecimal.ZERO));
    }
}
