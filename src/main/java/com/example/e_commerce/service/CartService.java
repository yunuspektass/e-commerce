package com.example.e_commerce.service;

import com.example.e_commerce.entity.*;
import com.example.e_commerce.exception.BadRequestException;
import com.example.e_commerce.exception.InsufficientStockException;
import com.example.e_commerce.exception.ResourceNotFoundException;
import com.example.e_commerce.repository.CartItemRepository;
import com.example.e_commerce.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CustomerService customerService;
    
    public Cart getCart(Long customerId) {
        return cartRepository.findByCustomerIdWithItems(customerId)
                .orElseGet(() -> createCartForCustomer(customerId));
    }
    
    private Cart createCartForCustomer(Long customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        Cart cart = new Cart(customer);
        return cartRepository.save(cart);
    }
    
    public Cart addProductToCart(Long customerId, Long productId, Integer quantity) {

        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be positive");
        }
        

        Cart cart = getCart(customerId);
        

        Product product = productService.getProduct(productId);
        if (!product.hasStock(quantity)) {
            throw new InsufficientStockException(
                "Insufficient stock for product: " + product.getName() + 
                ". Available: " + product.getStockQuantity() + ", Requested: " + quantity
            );
        }
        

        Optional<CartItem> existingCartItem = cartItemRepository.findByCartAndProduct(cart, product);
        
        if (existingCartItem.isPresent()) {

            CartItem cartItem = existingCartItem.get();
            int newQuantity = cartItem.getQuantity() + quantity;
            

            if (!product.hasStock(newQuantity)) {
                throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getName() + 
                    ". Available: " + product.getStockQuantity() + ", Requested total: " + newQuantity
                );
            }
            
            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);
        } else {

            CartItem cartItem = new CartItem(cart, product, quantity);
            cart.addItem(cartItem);
            cartItemRepository.save(cartItem);
        }
        

        cart.calculateTotalPrice();
        return cartRepository.save(cart);
    }
    
    public Cart removeProductFromCart(Long customerId, Long productId) {
        Cart cart = getCart(customerId);
        Product product = productService.getProduct(productId);
        
        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));
        
        cart.removeItem(cartItem);
        cartItemRepository.delete(cartItem);
        
        cart.calculateTotalPrice();
        return cartRepository.save(cart);
    }
    
    public Cart updateCart(Long customerId, Long productId, Integer quantity) {
        if (quantity <= 0) {
            return removeProductFromCart(customerId, productId);
        }
        
        Cart cart = getCart(customerId);
        Product product = productService.getProduct(productId);
        

        if (!product.hasStock(quantity)) {
            throw new InsufficientStockException(
                "Insufficient stock for product: " + product.getName() + 
                ". Available: " + product.getStockQuantity() + ", Requested: " + quantity
            );
        }
        
        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));
        
        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);
        
        cart.calculateTotalPrice();
        return cartRepository.save(cart);
    }
    
    public Cart emptyCart(Long customerId) {
        Cart cart = getCart(customerId);
        

        cartItemRepository.deleteByCart(cart);
        cart.clearItems();
        
        return cartRepository.save(cart);
    }
    
    public int getCartItemCount(Long customerId) {
        Cart cart = getCart(customerId);
        return cart.getTotalItemCount();
    }
    
    public boolean isCartEmpty(Long customerId) {
        Cart cart = getCart(customerId);
        return cart.isEmpty();
    }
    

    public void validateCartForCheckout(Long customerId) {
        Cart cart = getCart(customerId);
        
        if (cart.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }
        

        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (!product.isInStock()) {
                throw new InsufficientStockException("Product is out of stock: " + product.getName());
            }
            if (!product.hasStock(item.getQuantity())) {
                throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getName() + 
                    ". Available: " + product.getStockQuantity() + ", In cart: " + item.getQuantity()
                );
            }
        }
    }
}