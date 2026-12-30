package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<Product> findAll(String category, String search) {
        return products.findAll(category, search);
    }

    public Product get(Long id) {
        return requireProduct(id, products.findById(id));
    }

    public List<String> categories() {
        return products.categories();
    }

    public Product create(ProductRequest req) {
        if (req.name() == null || req.name().isBlank() || req.price() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name and price are required");
        }
        return products.create(req.name(), req.description(), req.price(),
                req.category() == null ? "general" : req.category(), req.stock() == null ? 0 : req.stock());
    }

    public Product update(Long id, ProductRequest req) {
        return requireProduct(id, products.update(id, req.name(), req.description(), req.price(),
                req.category(), req.stock()));
    }

    public void delete(Long id) {
        if (!products.deleteById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id);
        }
    }

    private Product requireProduct(Long id, Product product) {
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id);
        }
        return product;
    }
}
