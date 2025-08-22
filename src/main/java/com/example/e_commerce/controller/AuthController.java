package com.example.e_commerce.controller;

import com.example.e_commerce.dto.customer.CustomerCreateRequest;
import com.example.e_commerce.dto.auth.JwtAuthenticationResponse;
import com.example.e_commerce.dto.auth.LoginRequest;
import com.example.e_commerce.entity.Customer;
import com.example.e_commerce.security.JwtTokenProvider;
import com.example.e_commerce.security.UserPrincipal;
import com.example.e_commerce.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody CustomerCreateRequest request) {
        Customer customer = customerService.addCustomer(request);
        

        String jwt = jwtTokenProvider.generateTokenFromUserId(customer.getId());
        
        JwtAuthenticationResponse response = new JwtAuthenticationResponse(
            jwt, 
            "Bearer",
            customer.getId(), 
            customer.getEmail(), 
            customer.getFirstName(), 
            customer.getLastName()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateCustomer(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(),
                loginRequest.getPassword()
            )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        String jwt = jwtTokenProvider.generateToken(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        JwtAuthenticationResponse response = new JwtAuthenticationResponse(
            jwt,
            "Bearer",
            userPrincipal.getId(),
            userPrincipal.getEmail(),
            userPrincipal.getFirstName(),
            userPrincipal.getLastName()
        );
        
        return ResponseEntity.ok(response);
    }
}