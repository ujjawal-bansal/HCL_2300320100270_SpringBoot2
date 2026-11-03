package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    public record OrderLine(Long productId, String productName, double unitPrice, int quantity, double subtotal) {}

    public record Order(Long id, String customerName, String email, String address,
            double total, String status, String createdAt, List<OrderLine> items) {}

    private final JdbcTemplate jdbc;

    public OrderService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Order> ORDER_MAPPER = (rs, rowNum) -> new Order(
            rs.getLong("id"),
            rs.getString("customer_name"),
            rs.getString("email"),
            rs.getString("address"),
            rs.getDouble("total"),
            rs.getString("status"),
            rs.getTimestamp("created_at") == null ? null : rs.getTimestamp("created_at").toString(),
            null);

    private static final RowMapper<OrderLine> LINE_MAPPER = (rs, rowNum) -> new OrderLine(
            rs.getLong("product_id"),
            rs.getString("product_name"),
            rs.getDouble("unit_price"),
            rs.getInt("quantity"),
            rs.getDouble("subtotal"));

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
            Product db = jdbc.query("SELECT * FROM products WHERE id = ?",
                    ProductRepository.mapper(), item.getProduct().id()).stream().findFirst().orElse(null);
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

        org.springframework.jdbc.support.KeyHolder kh = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO orders (customer_name, email, address, total, status) VALUES (?, ?, ?, ?, 'PLACED')",
                    java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, customerName);
            ps.setString(2, email);
            ps.setString(3, address);
            ps.setDouble(4, total);
            return ps;
        }, kh);
        Number key = kh.getKey();
        long orderId = key == null ? 0L : key.longValue();

        for (Cart.CartItem item : cart.getItems().values()) {
            Product db = jdbc.query("SELECT * FROM products WHERE id = ?",
                    ProductRepository.mapper(), item.getProduct().id()).stream().findFirst().orElseThrow();
            jdbc.update(
                    "INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity, subtotal) VALUES (?, ?, ?, ?, ?, ?)",
                    orderId, db.id(), db.name(), db.price(), item.getQuantity(), db.price() * item.getQuantity());
            jdbc.update("UPDATE products SET stock = stock - ? WHERE id = ?", item.getQuantity(), db.id());
        }

        return findById(orderId);
    }

    @Transactional
    public Order cancelOrder(long orderId, String email) {
        Order order = jdbc.query("SELECT * FROM orders WHERE id = ?", ORDER_MAPPER, orderId)
                .stream().findFirst().orElse(null);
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
        jdbc.update("UPDATE orders SET status = 'CANCELLED' WHERE id = ?", orderId);
        List<OrderLine> lines = items(orderId);
        for (OrderLine line : lines) {
            if (line.productId() != null) {
                jdbc.update("UPDATE products SET stock = stock + ? WHERE id = ?", line.quantity(), line.productId());
            }
        }
        return findById(orderId);
    }

    public Order findById(long orderId) {
        Order order = jdbc.query("SELECT * FROM orders WHERE id = ?", ORDER_MAPPER, orderId)
                .stream().findFirst().orElse(null);
        if (order == null)
            return null;
        return new Order(order.id(), order.customerName(), order.email(), order.address(),
                order.total(), order.status(), order.createdAt(), items(orderId));
    }

    public List<Order> historyByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email query parameter is required");
        }
        List<Order> orders = jdbc.query("SELECT * FROM orders WHERE email = ? ORDER BY created_at DESC, id DESC",
                ORDER_MAPPER, email);
        return orders.stream()
                .map(o -> new Order(o.id(), o.customerName(), o.email(), o.address(),
                        o.total(), o.status(), o.createdAt(), items(o.id())))
                .toList();
    }

    private List<OrderLine> items(long orderId) {
        return jdbc.query(
                "SELECT product_id, product_name, unit_price, quantity, subtotal FROM order_items WHERE order_id = ?",
                LINE_MAPPER, orderId);
    }

    private static RowMapper<Product> mapper() {
        return ProductRepository.mapper();
    }
}
