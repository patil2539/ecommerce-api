package com.fresher.ecommerce.dto.response;

import com.fresher.ecommerce.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private List<OrderItemResponse> items;
    private Double totalAmount;
    private OrderStatus status;
    private LocalDateTime orderDate;
}
