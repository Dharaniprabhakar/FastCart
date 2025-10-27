package com.example.product.service;

import com.example.product.entity.Product;
import com.example.product.repo.ProductRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepo productRepo;

    @Cacheable(value = "products")
    public List<Product> getAllProducts() {
        System.out.println("Fetching from DB...");
        return productRepo.findAll();
    }

    @Cacheable(value = "product", key = "#id")
    public Optional<Product> getProductById(Long id) {
        System.out.println("Fetching from DB...");
        return productRepo.findById(id);
    }

    @CacheEvict(value = {"products"}, allEntries = true)
    public Product addProduct(Product product) {
        return productRepo.save(product);
    }

    @CachePut(value = "product", key = "#id")
    @CacheEvict(value = {"products"}, allEntries = true)
    public Product updateProduct(Long id, Product updated) {
        Product existing = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        existing.setStock(updated.getStock());
        return productRepo.save(existing);
    }

    @CacheEvict(value = {"product", "products"}, allEntries = true)
    public void deleteProduct(Long id) {
        productRepo.deleteById(id);
    }
}
