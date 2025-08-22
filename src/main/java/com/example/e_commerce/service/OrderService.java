package com.example.e_commerce.service;

import com.example.e_commerce.entity.*;
import com.example.e_commerce.exception.BadRequestException;
import com.example.e_commerce.exception.ResourceNotFoundException;
import com.example.e_commerce.exception.UnauthorizedAccessException;
import com.example.e_commerce.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CustomerService customerService;
    
    public Order placeOrder(Long customerId, String shippingAddress, String notes) {

        Customer customer = customerService.getCustomerById(customerId);
        

        cartService.validateCartForCheckout(customerId);
        Cart cart = cartService.getCart(customerId);
        
        if (cart.isEmpty()) {
            throw new BadRequestException("Cannot place order with empty cart");
        }
        
        // Create order
        Order order = new Order(customer, shippingAddress);
        if (notes != null && !notes.trim().isEmpty()) {
            order.setNotes(notes);
        }
        

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            

            OrderItem orderItem = new OrderItem(order, product, cartItem.getQuantity());
            order.addItem(orderItem);
            

            productService.decreaseStock(product.getId(), cartItem.getQuantity());
        }
        

        order.calculateTotalPrice();
        order = orderRepository.save(order);
        

        cartService.emptyCart(customerId);
        
        return order;
    }
    
    public Order getOrderForCode(String orderCode, Long customerId) {
        Order order = orderRepository.findByOrderCodeWithItems(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with code: " + orderCode));
        
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedAccessException("Access denied to order: " + orderCode);
        }
        
        return order;
    }
    
    public List<Order> getAllOrdersForCustomer(Long customerId) {
        return orderRepository.findByCustomerIdWithItems(customerId);
    }
    
    public Page<Order> getAllOrdersForCustomer(Long customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(customerId, pageable);
    }
    
    public Order getOrderById(Long orderId, Long customerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedAccessException("Access denied to order: " + orderId);
        }
        
        return order;
    }
    
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    public Order cancelOrder(Long orderId, Long customerId) {
        Order order = getOrderById(orderId, customerId);
        
        if (!order.canBeCanceled()) {
            throw new BadRequestException("Order cannot be canceled in current status: " + order.getStatus());
        }
        

        for (OrderItem orderItem : order.getItems()) {
            productService.increaseStock(orderItem.getProduct().getId(), orderItem.getQuantity());
        }
        
        order.markAsCanceled();
        return orderRepository.save(order);
    }
    
    public long getOrderCountForCustomer(Long customerId) {
        return orderRepository.countByCustomerId(customerId);
    }
    
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    public Page<Order> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable);
    }
    

    public Order getOrderByCodeAdmin(String orderCode) {
        return orderRepository.findByOrderCodeWithItems(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with code: " + orderCode));
    }
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }
}