package com.fresher.ecommerce.controller;

import com.fresher.ecommerce.dto.request.CartItemRequest;
import com.fresher.ecommerce.dto.response.ApiResponse;
import com.fresher.ecommerce.dto.response.CartResponse;
import com.fresher.ecommerce.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Logged-in user's shopping cart")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<CartResponse> getCart(Authentication authentication) {
        return ApiResponse.success("Cart fetched", cartService.getCart(authentication.getName()));
    }

    @PostMapping("/items")
    public ApiResponse<CartResponse> addItem(Authentication authentication,
                                              @Valid @RequestBody CartItemRequest request) {
        return ApiResponse.success("Item added to cart", cartService.addItem(authentication.getName(), request));
    }

    @PutMapping("/items/{itemId}")
    public ApiResponse<CartResponse> updateItem(Authentication authentication,
                                                 @PathVariable Long itemId,
                                                 @RequestParam Integer quantity) {
        return ApiResponse.success("Cart item updated", cartService.updateItem(authentication.getName(), itemId, quantity));
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<CartResponse> removeItem(Authentication authentication, @PathVariable Long itemId) {
        return ApiResponse.success("Cart item removed", cartService.removeItem(authentication.getName(), itemId));
    }
}
