package com.fresher.ecommerce.service;

import com.fresher.ecommerce.dto.request.CartItemRequest;
import com.fresher.ecommerce.dto.response.CartResponse;
import com.fresher.ecommerce.entity.*;
import com.fresher.ecommerce.exception.BadRequestException;
import com.fresher.ecommerce.repository.CartItemRepository;
import com.fresher.ecommerce.repository.CartRepository;
import com.fresher.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductService productService;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("fresher@example.com").name("Fresher").role(Role.USER).build();
        cart = Cart.builder().id(1L).user(user).items(new ArrayList<>()).build();
        product = Product.builder().id(1L).name("Notebook").price(50.0).stock(5).build();
    }

    @Test
    void addItem_whenEnoughStock_shouldAddToCart() {
        CartItemRequest request = new CartItemRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(userRepository.findByEmail("fresher@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productService.getEntityById(1L)).thenReturn(product);
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.empty());
        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));

        CartResponse response = cartService.addItem("fresher@example.com", request);

        assertNotNull(response);
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    @Test
    void addItem_whenNotEnoughStock_shouldThrow() {
        CartItemRequest request = new CartItemRequest();
        request.setProductId(1L);
        request.setQuantity(100);

        when(userRepository.findByEmail("fresher@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productService.getEntityById(1L)).thenReturn(product);

        assertThrows(BadRequestException.class, () -> cartService.addItem("fresher@example.com", request));
    }
}
