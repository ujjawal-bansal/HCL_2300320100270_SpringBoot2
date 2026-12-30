package com.example.demo.shop;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbc;

    public ProductRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Product> MAPPER = (rs, rowNum) -> new Product(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDouble("price"),
            rs.getString("category"),
            rs.getInt("stock"));

    public static RowMapper<Product> mapper() {
        return MAPPER;
    }

    public List<Product> findAll(String category, String search) {
        StringBuilder sql = new StringBuilder("SELECT * FROM products WHERE 1=1");
        if (category != null && !category.isBlank()) {
            sql.append(" AND category = ?");
        }
        if (search != null && !search.isBlank()) {
            sql.append(" AND (name LIKE ? OR description LIKE ?)");
        }
        sql.append(" ORDER BY id");

        String like = (search == null || search.isBlank()) ? null : "%" + search + "%";
        boolean hasCategory = category != null && !category.isBlank();

        if (hasCategory && like != null) {
            return jdbc.query(sql.toString(), MAPPER, category, like, like);
        } else if (hasCategory) {
            return jdbc.query(sql.toString(), MAPPER, category);
        } else if (like != null) {
            return jdbc.query(sql.toString(), MAPPER, like, like);
        }
        return jdbc.query(sql.toString(), MAPPER);
    }

    public Product findById(Long id) {
        List<Product> list = jdbc.query("SELECT * FROM products WHERE id = ?", MAPPER, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<String> categories() {
        return jdbc.queryForList("SELECT DISTINCT category FROM products ORDER BY category", String.class);
    }

    public Product create(String name, String description, double price, String category, int stock) {
        org.springframework.jdbc.support.KeyHolder kh = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO products (name, description, price, category, stock) VALUES (?, ?, ?, ?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setString(4, category);
            ps.setInt(5, stock);
            return ps;
        }, kh);
        Number key = kh.getKey();
        return findById(key == null ? null : key.longValue());
    }

    public Product update(Long id, String name, String description, Double price,
                          String category, Integer stock) {
        Product existing = findById(id);
        if (existing == null) return null;
        jdbc.update("UPDATE products SET name = ?, description = ?, price = ?, category = ?, stock = ? WHERE id = ?",
                name != null ? name : existing.name(),
                description != null ? description : existing.description(),
                price != null ? price : existing.price(),
                category != null ? category : existing.category(),
                stock != null ? stock : existing.stock(),
                id);
        return findById(id);
    }

    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM products WHERE id = ?", id) > 0;
    }

    public void decreaseStock(Long id, int quantity) {
        jdbc.update("UPDATE products SET stock = stock - ? WHERE id = ?", quantity, id);
    }

    public void restoreStock(Long id, int quantity) {
        jdbc.update("UPDATE products SET stock = stock + ? WHERE id = ?", quantity, id);
    }
}
