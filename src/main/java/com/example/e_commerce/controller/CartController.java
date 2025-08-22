package com.example.e_commerce.controller;

import com.example.e_commerce.dto.cart.AddToCartRequest;
import com.example.e_commerce.entity.Cart;
import com.example.e_commerce.security.CurrentUser;
import com.example.e_commerce.security.UserPrincipal;
import com.example.e_commerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Cart> getCart(@CurrentUser UserPrincipal currentUser) {
        Cart cart = cartService.getCart(currentUser.getId());
        return ResponseEntity.ok(cart);
    }
    
    @PostMapping("/items")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Cart> addProductToCart(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody AddToCartRequest request) {
        Cart cart = cartService.addProductToCart(
            currentUser.getId(), 
            request.getProductId(), 
            request.getQuantity()
        );
        return ResponseEntity.ok(cart);
    }
    
    @PutMapping("/items/{productId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Cart> updateCart(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        Cart cart = cartService.updateCart(currentUser.getId(), productId, quantity);
        return ResponseEntity.ok(cart);
    }
    
    @DeleteMapping("/items/{productId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Cart> removeProductFromCart(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long productId) {
        Cart cart = cartService.removeProductFromCart(currentUser.getId(), productId);
        return ResponseEntity.ok(cart);
    }
    
    @DeleteMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Cart> emptyCart(@CurrentUser UserPrincipal currentUser) {
        Cart cart = cartService.emptyCart(currentUser.getId());
        return ResponseEntity.ok(cart);
    }
    
    @GetMapping("/count")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Integer> getCartItemCount(@CurrentUser UserPrincipal currentUser) {
        int count = cartService.getCartItemCount(currentUser.getId());
        return ResponseEntity.ok(count);
    }
}