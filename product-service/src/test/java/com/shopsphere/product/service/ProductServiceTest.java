package com.shopsphere.product.service;

import com.shopsphere.product.entity.Product;
import com.shopsphere.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository products;

    @InjectMocks
    ProductService service;

    @Test
    void getById_throwsNotFound_whenProductMissing() {
        when(products.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.getById(99L));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void getById_throwsNotFound_whenProductInactive() {
        Product product = new Product("Old", "gone", new BigDecimal("1.00"), 1);
        product.deactivate();
        when(products.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(ResponseStatusException.class, () -> service.getById(1L));
    }
}