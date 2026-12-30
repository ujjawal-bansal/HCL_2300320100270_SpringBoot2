package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CartService {

    private final CartRepository carts;
    private final CustomerService customers;
    private final ProductService products;

    public CartService(CartRepository carts, CustomerService customers, ProductService products) {
        this.carts = carts;
        this.customers = customers;
        this.products = products;
    }

    public Summary getCart(Long customerId) {
        customers.get(customerId);
        List<CartRepository.CartLine> items = carts.getItems(customerId);
        return payload(customerId, "Cart", items);
    }

    public Summary addItem(Long customerId, Long productId, Integer quantity) {
        customers.get(customerId);
        Product p = products.get(productId);
        int qty = Math.max(1, quantity == null ? 1 : quantity);
        CartRepository.CartLine existing = carts.getItem(customerId, p.id());
        int already = existing == null ? 0 : existing.quantity();
        if (already + qty > p.stock()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only " + p.stock() + " in stock (cart already has " + already + ")");
        }
        carts.add(customerId, p.id(), qty);
        return payload(customerId, "Added: " + p.name(), carts.getItems(customerId));
    }

    public Summary updateItem(Long customerId, Long productId, Integer quantity) {
        customers.get(customerId);
        Product p = products.get(productId);
        if (quantity != null && quantity > p.stock()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only " + p.stock() + " in stock");
        }
        carts.update(customerId, productId, quantity == null ? 0 : quantity);
        return payload(customerId, "Updated", carts.getItems(customerId));
    }

    public Summary removeItem(Long customerId, Long productId) {
        customers.get(customerId);
        if (!carts.remove(customerId, productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not in cart: " + productId);
        }
        return payload(customerId, "Removed", carts.getItems(customerId));
    }

    public Summary clear(Long customerId) {
        customers.get(customerId);
        carts.clear(customerId);
        return payload(customerId, "Cart cleared", carts.getItems(customerId));
    }

    private Summary payload(Long customerId, String message, List<CartRepository.CartLine> items) {
        double grandTotal = items.stream().mapToDouble(CartRepository.CartLine::subtotal).sum();
        double rounded = Math.round(grandTotal * 100.0) / 100.0;
        int quantity = items.stream().mapToInt(CartRepository.CartLine::quantity).sum();
        return new Summary(message, customerId, items, quantity, rounded);
    }

    public record Summary(String message, Long customerId, List<CartRepository.CartLine> items,
            int totalItems, double grandTotal) {}
}
