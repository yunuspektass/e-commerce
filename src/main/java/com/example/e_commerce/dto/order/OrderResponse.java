package com.example.e_commerce.dto.order;

import com.example.e_commerce.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    
    private Long id;
    private String orderCode;
    private Long customerId;
    private String customerName;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime orderDate;
    private String shippingAddress;
    private String notes;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public int getTotalItemCount() {
        return items != null ? items.stream()
                .mapToInt(OrderItemResponse::getQuantity)
                .sum() : 0;
    }
    
    public boolean canBeCanceled() {
        return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;
    }
}