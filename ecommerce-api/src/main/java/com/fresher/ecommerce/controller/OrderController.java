package com.fresher.ecommerce.controller;

import com.fresher.ecommerce.dto.request.UpdateOrderStatusRequest;
import com.fresher.ecommerce.dto.response.ApiResponse;
import com.fresher.ecommerce.dto.response.OrderResponse;
import com.fresher.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Checkout and order history")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<OrderResponse>> checkout(Authentication authentication) {
        OrderResponse response = orderService.checkout(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Order placed", response));
    }

    @GetMapping
    public ApiResponse<List<OrderResponse>> myOrders(Authentication authentication) {
        return ApiResponse.success("Orders fetched", orderService.getOrdersForUser(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getById(Authentication authentication, @PathVariable Long id) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ApiResponse.success("Order fetched", orderService.getOrderById(id, authentication.getName(), isAdmin));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<OrderResponse> updateStatus(@PathVariable Long id,
                                                    @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ApiResponse.success("Order status updated", orderService.updateStatus(id, request.getStatus()));
    }
}
