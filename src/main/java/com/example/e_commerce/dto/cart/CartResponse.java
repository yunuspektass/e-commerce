package com.example.e_commerce.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {
    
    private Long id;
    private Long customerId;
    private BigDecimal totalPrice;
    private List<CartItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public int getTotalItemCount() {
        return items != null ? items.stream()
                .mapToInt(CartItemResponse::getQuantity)
                .sum() : 0;
    }
    
    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }
}