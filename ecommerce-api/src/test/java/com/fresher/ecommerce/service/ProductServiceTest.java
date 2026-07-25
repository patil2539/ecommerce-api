package com.fresher.ecommerce.service;

import com.fresher.ecommerce.dto.request.ProductRequest;
import com.fresher.ecommerce.dto.response.ProductResponse;
import com.fresher.ecommerce.entity.Category;
import com.fresher.ecommerce.entity.Product;
import com.fresher.ecommerce.exception.ResourceNotFoundException;
import com.fresher.ecommerce.repository.CategoryRepository;
import com.fresher.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category category;
    private Product product;

    @BeforeEach
    void setUp() {
        category = Category.builder().id(1L).name("Books").build();
        product = Product.builder()
                .id(1L)
                .name("Clean Code")
                .description("A handbook of agile software craftsmanship")
                .price(499.0)
                .stock(10)
                .category(category)
                .build();
    }

    @Test
    void createProduct_shouldReturnSavedProduct() {
        ProductRequest request = new ProductRequest();
        request.setName("Clean Code");
        request.setDescription("A handbook of agile software craftsmanship");
        request.setPrice(499.0);
        request.setStock(10);
        request.setCategoryId(1L);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponse response = productService.create(request);

        assertNotNull(response);
        assertEquals("Clean Code", response.getName());
        assertEquals("Books", response.getCategoryName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void getById_whenProductExists_shouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Clean Code", response.getName());
    }

    @Test
    void getById_whenProductDoesNotExist_shouldThrow() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getById(99L));
    }

    @Test
    void createProduct_whenCategoryMissing_shouldThrow() {
        ProductRequest request = new ProductRequest();
        request.setName("Clean Code");
        request.setPrice(499.0);
        request.setStock(10);
        request.setCategoryId(404L);

        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.create(request));
    }
}
