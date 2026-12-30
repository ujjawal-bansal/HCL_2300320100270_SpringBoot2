package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ShopController {

    private final OrderService orders;

    public ShopController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping("/checkout")
    public Map<String, Object> checkout(@RequestBody CheckoutRequest req) {
        Order order = orders.checkout(req.customerId(), req.address());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", "Order placed");
        payload.put("order", order);
        return payload;
    }

    @GetMapping("/orders")
    public List<Order> orderHistory(@RequestParam String email) {
        return orders.historyByEmail(email);
    }

    @GetMapping("/orders/{id}")
    public Order getOrder(@PathVariable long id) {
        Order order = orders.findById(id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id);
        }
        return order;
    }

    @PostMapping("/orders/{id}/cancel")
    public Map<String, Object> cancelOrder(@PathVariable long id, @RequestBody CancelRequest req) {
        Order order = orders.cancelOrder(id, req.email());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", "Order " + id + " cancelled and stock restored");
        payload.put("order", order);
        return payload;
    }

    record CheckoutRequest(Long customerId, String customerName, String email, String address) {}
    record CancelRequest(String email) {}
}
