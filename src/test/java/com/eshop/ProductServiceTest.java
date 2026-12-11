package com.eshop;

import com.eshop.entity.Product;
import com.eshop.exception.ResourceNotFoundException;
import com.eshop.repository.ProductRepository;
import com.eshop.service.ProductService;
import com.eshop.web.dto.ProductRequest;
import com.eshop.web.dto.ProductResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service produit.
 * Exemple de style attendu pour les futurs tests (Phase 3 de la roadmap).
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct() {
        return Product.builder()
                .id(1L)
                .name("Souris sans fil")
                .description("Souris ergonomique")
                .price(new BigDecimal("349.00"))
                .stock(10)
                .build();
    }

    @Test
    void getById_returnsProductWhenFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct()));

        ProductResponse response = productService.getById(1L);

        assertEquals("Souris sans fil", response.name());
        assertEquals(0, response.price().compareTo(new BigDecimal("349.00")));
    }

    @Test
    void getById_throwsWhenProductMissing() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getById(99L));
    }

    @Test
    void findAll_withKeyword_usesSearch() {
        when(productRepository.findByNameContainingIgnoreCase("souris", PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(sampleProduct())));

        Page<ProductResponse> page = productService.findAll("souris", PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
        assertEquals("Souris sans fil", page.getContent().get(0).name());
    }

    @Test
    void create_savesProduct() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.create(
                new ProductRequest("Clavier", "Mecanique", new BigDecimal("890.00"), 5));

        assertNotNull(response);
        assertEquals("Clavier", response.name());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void delete_throwsWhenProductMissing() {
        when(productRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.delete(42L));
    }
}
