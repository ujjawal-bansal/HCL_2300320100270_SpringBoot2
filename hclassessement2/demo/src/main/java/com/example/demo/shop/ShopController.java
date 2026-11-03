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

    private final ProductRepository products;
    private final OrderService orders;
    private final CartRepository carts;
    private final CustomerRepository customers;

    public ShopController(ProductRepository products, OrderService orders, CartRepository carts,
            CustomerRepository customers) {
        this.products = products;
        this.orders = orders;
        this.carts = carts;
        this.customers = customers;
    }

    @PostMapping("/checkout")
    public Map<String, Object> checkout(@RequestBody CheckoutRequest req) {
        if (req.customerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        Customer customer = customers.findById(req.customerId());
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + req.customerId());
        }
        Cart cart = new Cart();
        for (CartRepository.CartLine line : carts.getItems(customer.id())) {
            Product p = products.findById(line.productId());
            if (p != null) cart.add(p, line.quantity());
        }
        OrderService.Order order = orders.placeOrder(customer.name(), customer.email(),
                req.address() != null ? req.address() : customer.address(), cart);
        carts.clear(customer.id());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", "Order placed");
        payload.put("order", order);
        return payload;
    }

    @GetMapping("/orders")
    public List<OrderService.Order> orderHistory(@RequestParam String email) {
        return orders.historyByEmail(email);
    }

    @GetMapping("/orders/{id}")
    public OrderService.Order getOrder(@PathVariable long id) {
        OrderService.Order order = orders.findById(id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id);
        }
        return order;
    }

    @PostMapping("/orders/{id}/cancel")
    public Map<String, Object> cancelOrder(@PathVariable long id, @RequestBody CancelRequest req) {
        OrderService.Order order = orders.cancelOrder(id, req.email());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", "Order " + id + " cancelled and stock restored");
        payload.put("order", order);
        return payload;
    }

    record CheckoutRequest(Long customerId, String customerName, String email, String address) {}
    record CancelRequest(String email) {}
}
