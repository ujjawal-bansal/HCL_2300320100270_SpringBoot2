package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers/{customerId}/cart")
public class CartController {

    private final CartRepository carts;
    private final CustomerRepository customers;
    private final ProductRepository products;

    public CartController(CartRepository carts, CustomerRepository customers, ProductRepository products) {
        this.carts = carts;
        this.customers = customers;
        this.products = products;
    }

    @GetMapping
    public Map<String, Object> getCart(@PathVariable Long customerId) {
        requireCustomer(customerId);
        List<CartRepository.CartLine> items = carts.getItems(customerId);
        return payload(customerId, "Cart", items);
    }

    @PostMapping("/items")
    public Map<String, Object> addItem(@PathVariable Long customerId, @RequestBody AddItemRequest req) {
        requireCustomer(customerId);
        Product p = products.findById(req.productId());
        if (p == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + req.productId());
        }
        int qty = Math.max(1, req.quantity() == null ? 1 : req.quantity());
        CartRepository.CartLine existing = carts.getItem(customerId, p.id());
        int already = existing == null ? 0 : existing.quantity();
        if (already + qty > p.stock()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only " + p.stock() + " in stock (cart already has " + already + ")");
        }
        carts.add(customerId, p.id(), qty);
        return payload(customerId, "Added: " + p.name(), carts.getItems(customerId));
    }

    @PutMapping("/items/{productId}")
    public Map<String, Object> updateItem(@PathVariable Long customerId, @PathVariable Long productId,
            @RequestBody UpdateItemRequest req) {
        requireCustomer(customerId);
        Product p = products.findById(productId);
        if (p == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + productId);
        }
        if (req.quantity() != null && req.quantity() > p.stock()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only " + p.stock() + " in stock");
        }
        carts.update(customerId, productId, req.quantity() == null ? 0 : req.quantity());
        return payload(customerId, "Updated", carts.getItems(customerId));
    }

    @DeleteMapping("/items/{productId}")
    public Map<String, Object> removeItem(@PathVariable Long customerId, @PathVariable Long productId) {
        requireCustomer(customerId);
        if (!carts.remove(customerId, productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not in cart: " + productId);
        }
        return payload(customerId, "Removed", carts.getItems(customerId));
    }

    @DeleteMapping
    public Map<String, Object> clear(@PathVariable Long customerId) {
        requireCustomer(customerId);
        carts.clear(customerId);
        return payload(customerId, "Cart cleared", carts.getItems(customerId));
    }

    private void requireCustomer(Long customerId) {
        if (customers.findById(customerId) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + customerId);
        }
    }

    private Map<String, Object> payload(Long customerId, String message, List<CartRepository.CartLine> items) {
        double grandTotal = items.stream().mapToDouble(CartRepository.CartLine::subtotal).sum();
        double rounded = Math.round(grandTotal * 100.0) / 100.0;
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", message);
        payload.put("customerId", customerId);
        payload.put("items", items);
        payload.put("totalItems", items.stream().mapToInt(CartRepository.CartLine::quantity).sum());
        payload.put("grandTotal", rounded);
        return payload;
    }

    record AddItemRequest(Long productId, Integer quantity) {}
    record UpdateItemRequest(Integer quantity) {}
}
