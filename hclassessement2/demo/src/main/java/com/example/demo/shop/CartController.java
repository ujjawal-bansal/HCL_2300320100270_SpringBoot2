package com.example.demo.shop;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers/{customerId}/cart")
public class CartController {

    private final CartService carts;

    public CartController(CartService carts) {
        this.carts = carts;
    }

    @GetMapping
    public CartService.Summary getCart(@PathVariable Long customerId) {
        return carts.getCart(customerId);
    }

    @PostMapping("/items")
    public CartService.Summary addItem(@PathVariable Long customerId, @RequestBody AddItemRequest req) {
        return carts.addItem(customerId, req.productId(), req.quantity());
    }

    @PutMapping("/items/{productId}")
    public CartService.Summary updateItem(@PathVariable Long customerId, @PathVariable Long productId,
            @RequestBody UpdateItemRequest req) {
        return carts.updateItem(customerId, productId, req.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartService.Summary removeItem(@PathVariable Long customerId, @PathVariable Long productId) {
        return carts.removeItem(customerId, productId);
    }

    @DeleteMapping
    public CartService.Summary clear(@PathVariable Long customerId) {
        return carts.clear(customerId);
    }

    record AddItemRequest(Long productId, Integer quantity) {}
    record UpdateItemRequest(Integer quantity) {}
}
