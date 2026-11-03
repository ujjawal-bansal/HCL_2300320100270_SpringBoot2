package com.example.demo.shop;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CartRepository {

    public record CartLine(Long id, Long customerId, Long productId, String productName,
            double price, int quantity, double subtotal, int stock) {}

    private final JdbcTemplate jdbc;

    public CartRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<CartLine> LINE_MAPPER = (rs, i) -> new CartLine(
            rs.getLong("id"),
            rs.getLong("customer_id"),
            rs.getLong("product_id"),
            rs.getString("name"),
            rs.getDouble("price"),
            rs.getInt("quantity"),
            rs.getDouble("price") * rs.getInt("quantity"),
            rs.getInt("stock"));

    public List<CartLine> getItems(Long customerId) {
        return jdbc.query("""
                SELECT ci.id, ci.customer_id, ci.product_id, ci.quantity,
                       p.name, p.price, p.stock
                FROM cart_items ci JOIN products p ON p.id = ci.product_id
                WHERE ci.customer_id = ? ORDER BY ci.id
                """, LINE_MAPPER, customerId);
    }

    public CartLine getItem(Long customerId, Long productId) {
        return getItems(customerId).stream()
                .filter(l -> l.productId().equals(productId))
                .findFirst().orElse(null);
    }

    public CartLine add(Long customerId, Long productId, int quantity) {
        CartLine existing = getItem(customerId, productId);
        if (existing == null) {
            jdbc.update("INSERT INTO cart_items (customer_id, product_id, quantity) VALUES (?, ?, ?)",
                    customerId, productId, quantity);
        } else {
            jdbc.update("UPDATE cart_items SET quantity = quantity + ? WHERE customer_id = ? AND product_id = ?",
                    quantity, customerId, productId);
        }
        return getItem(customerId, productId);
    }

    public CartLine update(Long customerId, Long productId, int quantity) {
        if (quantity <= 0) {
            remove(customerId, productId);
            return null;
        }
        jdbc.update("UPDATE cart_items SET quantity = ? WHERE customer_id = ? AND product_id = ?",
                quantity, customerId, productId);
        return getItem(customerId, productId);
    }

    public boolean remove(Long customerId, Long productId) {
        return jdbc.update("DELETE FROM cart_items WHERE customer_id = ? AND product_id = ?",
                customerId, productId) > 0;
    }

    public void clear(Long customerId) {
        jdbc.update("DELETE FROM cart_items WHERE customer_id = ?", customerId);
    }

    public List<CartLine> snapshot(Long customerId) {
        return getItems(customerId);
    }
}
