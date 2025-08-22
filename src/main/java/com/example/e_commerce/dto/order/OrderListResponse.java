package com.example.e_commerce.dto.order;

import com.example.e_commerce.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderListResponse {
    
    private Long id;
    private String orderCode;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime orderDate;
    private String shippingAddress;
    private int totalItemCount;
    private LocalDateTime createdAt;
    
    public boolean canBeCanceled() {
        return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;
    }
}