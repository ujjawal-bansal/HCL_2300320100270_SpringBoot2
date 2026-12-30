package com.example.demo.shop;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderRepository {
    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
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

    public long insert(String customerName, String email, String address, double total) {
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
        return key == null ? 0L : key.longValue();
    }

    public void addLine(long orderId, Product product, int quantity) {
        jdbc.update(
                "INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity, subtotal) VALUES (?, ?, ?, ?, ?, ?)",
                orderId, product.id(), product.name(), product.price(), quantity, product.price() * quantity);
    }

    public void cancel(long orderId) {
        jdbc.update("UPDATE orders SET status = 'CANCELLED' WHERE id = ?", orderId);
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
}
