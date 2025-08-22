package com.example.e_commerce.controller;

import com.example.e_commerce.dto.customer.CustomerUpdateRequest;
import com.example.e_commerce.entity.Customer;
import com.example.e_commerce.security.CurrentUser;
import com.example.e_commerce.security.UserPrincipal;
import com.example.e_commerce.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;
    
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Customer> getCurrentCustomer(@CurrentUser UserPrincipal currentUser) {
        Customer customer = customerService.getCustomerById(currentUser.getId());
        return ResponseEntity.ok(customer);
    }
    
    @PutMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Customer> updateCurrentCustomer(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CustomerUpdateRequest request) {
        Customer updatedCustomer = customerService.updateCustomer(currentUser.getId(), request);
        return ResponseEntity.ok(updatedCustomer);
    }
    
    @DeleteMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> deleteCurrentCustomer(@CurrentUser UserPrincipal currentUser) {
        customerService.deleteCustomer(currentUser.getId());
        return ResponseEntity.ok("Customer account deleted successfully");
    }
}