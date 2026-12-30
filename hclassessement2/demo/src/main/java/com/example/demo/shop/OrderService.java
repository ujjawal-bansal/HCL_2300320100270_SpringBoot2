package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final CartRepository carts;
    private final CustomerService customers;

    public OrderService(OrderRepository orders, ProductRepository products, CartRepository carts,
            CustomerService customers) {
        this.orders = orders;
        this.products = products;
        this.carts = carts;
        this.customers = customers;
    }

    @Transactional
    public Order checkout(Long customerId, String address) {
        if (customerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        Customer customer = customers.get(customerId);
        Cart cart = new Cart();
        for (CartRepository.CartLine line : carts.getItems(customer.id())) {
            Product p = products.findById(line.productId());
            if (p != null) cart.add(p, line.quantity());
        }
        Order order = placeOrder(customer.name(), customer.email(),
                address != null ? address : customer.address(), cart);
        carts.clear(customer.id());
        return order;
    }

    @Transactional
    public Order placeOrder(String customerName, String email, String address, Cart cart) {
        if (cart.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }
        if (customerName == null || customerName.isBlank()
                || email == null || email.isBlank()
                || address == null || address.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerName, email and address are required");
        }

        double totalCalc = 0;
        for (Cart.CartItem item : cart.getItems().values()) {
            Product db = products.findById(item.getProduct().id());
            if (db == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Product no longer exists: " + item.getProduct().name());
            }
            if (db.stock() < item.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Insufficient stock for '" + db.name() + "' (requested " + item.getQuantity()
                                + ", available " + db.stock() + ")");
            }
            totalCalc += db.price() * item.getQuantity();
        }
        final double total = Math.round(totalCalc * 100.0) / 100.0;

        long orderId = orders.insert(customerName, email, address, total);
        for (Cart.CartItem item : cart.getItems().values()) {
            Product product = products.findById(item.getProduct().id());
            orders.addLine(orderId, product, item.getQuantity());
            products.decreaseStock(product.id(), item.getQuantity());
        }
        return findById(orderId);
    }

    @Transactional
    public Order cancelOrder(long orderId, String email) {
        Order order = findById(orderId);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + orderId);
        }
        if (email == null || email.isBlank() || !email.equalsIgnoreCase(order.email())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Email does not match this order");
        }
        if (!"PLACED".equals(order.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order " + orderId + " is " + order.status() + " and can no longer be cancelled");
        }
        orders.cancel(orderId);
        for (OrderLine line : order.items()) {
            if (line.productId() != null) {
                products.restoreStock(line.productId(), line.quantity());
            }
        }
        return findById(orderId);
    }

    public Order findById(long orderId) {
        return orders.findById(orderId);
    }

    public List<Order> historyByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email query parameter is required");
        }
        return orders.historyByEmail(email);
    }
}
