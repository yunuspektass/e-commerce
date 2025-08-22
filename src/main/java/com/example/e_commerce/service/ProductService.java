package com.example.e_commerce.service;

import com.example.e_commerce.dto.product.ProductCreateRequest;
import com.example.e_commerce.dto.product.ProductUpdateRequest;
import com.example.e_commerce.entity.Product;
import com.example.e_commerce.exception.InsufficientStockException;
import com.example.e_commerce.exception.ResourceNotFoundException;
import com.example.e_commerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    public Product createProduct(ProductCreateRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
        product.setActive(request.getActive() != null ? request.getActive() : true);
        
        return productRepository.save(product);
    }
    
    public Product getProduct(Long productId) {
        return productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }
    
    public Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }
    
    public List<Product> getAllProducts() {
        return productRepository.findByActiveTrue();
    }
    
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable);
    }
    
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }
    
    public Page<Product> getAvailableProducts(Pageable pageable) {
        return productRepository.findAvailableProducts(pageable);
    }
    
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    public Page<Product> getProductsByCategory(String category, Pageable pageable) {
        return productRepository.findByCategory(category, pageable);
    }
    
    public List<Product> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }
    
    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
    }
    
    public Product updateProduct(Long productId, ProductUpdateRequest request) {
        Product product = getProductById(productId);
        
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
        
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }
        
        return productRepository.save(product);
    }
    
    public void deleteProduct(Long productId) {
        Product product = getProductById(productId);
        product.setActive(false);  // Soft delete
        productRepository.save(product);
    }
    
    public void hardDeleteProduct(Long productId) {
        Product product = getProductById(productId);
        productRepository.delete(product);
    }
    
    public Product updateStock(Long productId, Integer newStock) {
        Product product = getProductById(productId);
        product.setStockQuantity(newStock);
        return productRepository.save(product);
    }
    
    public Product increaseStock(Long productId, Integer amount) {
        Product product = getProductById(productId);
        product.increaseStock(amount);
        return productRepository.save(product);
    }
    
    public Product decreaseStock(Long productId, Integer amount) {
        Product product = getProductById(productId);
        
        if (!product.hasStock(amount)) {
            throw new InsufficientStockException(
                "Insufficient stock for product: " + product.getName() + 
                ". Available: " + product.getStockQuantity() + ", Requested: " + amount
            );
        }
        
        product.decreaseStock(amount);
        return productRepository.save(product);
    }
    
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold);
    }
    
    public boolean isProductAvailable(Long productId, Integer quantity) {
        Product product = getProduct(productId);
        return product.hasStock(quantity);
    }
}