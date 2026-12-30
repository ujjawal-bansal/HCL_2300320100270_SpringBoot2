package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final String ADMIN_KEY = "admin123";

    private final ProductService products;

    public ProductController(ProductService products) {
        this.products = products;
    }

    @GetMapping
    public List<Product> list(@RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        return products.findAll(category, search);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return products.get(id);
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return products.categories();
    }

    @PostMapping
    public Map<String, Object> create(@RequestHeader(value = "X-Admin-Key", required = false) String key,
            @RequestBody ProductRequest req) {
        requireAdmin(key);
        return payload("Product created", products.create(req));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@RequestHeader(value = "X-Admin-Key", required = false) String key,
            @PathVariable Long id, @RequestBody ProductRequest req) {
        requireAdmin(key);
        return payload("Product updated", products.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@RequestHeader(value = "X-Admin-Key", required = false) String key,
            @PathVariable Long id) {
        requireAdmin(key);
        products.delete(id);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", "Product deleted");
        payload.put("productId", id);
        return payload;
    }

    private void requireAdmin(String key) {
        if (!ADMIN_KEY.equals(key)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin key required (X-Admin-Key header)");
        }
    }

    private Map<String, Object> payload(String message, Product p) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", message);
        payload.put("product", p);
        return payload;
    }
}
