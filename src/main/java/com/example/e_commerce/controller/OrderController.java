package com.example.e_commerce.controller;

import com.example.e_commerce.dto.order.PlaceOrderRequest;
import com.example.e_commerce.entity.Order;
import com.example.e_commerce.security.CurrentUser;
import com.example.e_commerce.security.UserPrincipal;
import com.example.e_commerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> placeOrder(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody PlaceOrderRequest request) {
        Order order = orderService.placeOrder(
            currentUser.getId(), 
            request.getShippingAddress(), 
            request.getNotes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
    
    @GetMapping("/{orderCode}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> getOrderForCode(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable String orderCode) {
        Order order = orderService.getOrderForCode(orderCode, currentUser.getId());
        return ResponseEntity.ok(order);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Order>> getAllOrdersForCustomer(@CurrentUser UserPrincipal currentUser) {
        List<Order> orders = orderService.getAllOrdersForCustomer(currentUser.getId());
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/paged")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<Order>> getAllOrdersForCustomer(
            @CurrentUser UserPrincipal currentUser, 
            Pageable pageable) {
        Page<Order> orders = orderService.getAllOrdersForCustomer(currentUser.getId(), pageable);
        return ResponseEntity.ok(orders);
    }
    
    @PutMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> cancelOrder(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long orderId) {
        Order order = orderService.cancelOrder(orderId, currentUser.getId());
        return ResponseEntity.ok(order);
    }
    
    @GetMapping("/count")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Long> getOrderCount(@CurrentUser UserPrincipal currentUser) {
        long count = orderService.getOrderCountForCustomer(currentUser.getId());
        return ResponseEntity.ok(count);
    }
}