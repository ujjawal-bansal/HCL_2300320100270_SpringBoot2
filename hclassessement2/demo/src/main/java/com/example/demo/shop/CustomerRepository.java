package com.example.demo.shop;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbc;

    public CustomerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Customer> MAPPER = (rs, i) -> new Customer(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("address"),
            rs.getTimestamp("created_at") == null ? null : rs.getTimestamp("created_at").toString());

    public static RowMapper<Customer> mapper() {
        return MAPPER;
    }

    public Customer register(String name, String email, String address) {
        jdbc.update("INSERT INTO customers (name, email, address) VALUES (?, ?, ?)", name, email, address);
        return findByEmail(email);
    }

    public List<Customer> findAll() {
        return jdbc.query("SELECT * FROM customers ORDER BY id", MAPPER);
    }

    public Customer findById(Long id) {
        List<Customer> list = jdbc.query("SELECT * FROM customers WHERE id = ?", MAPPER, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public Customer findByEmail(String email) {
        List<Customer> list = jdbc.query("SELECT * FROM customers WHERE email = ?", MAPPER, email);
        return list.isEmpty() ? null : list.get(0);
    }

    public Customer update(Long id, String name, String email, String address) {
        Customer existing = findById(id);
        if (existing == null) return null;
        jdbc.update("UPDATE customers SET name = ?, email = ?, address = ? WHERE id = ?",
                name != null ? name : existing.name(),
                email != null ? email : existing.email(),
                address != null ? address : existing.address(),
                id);
        return findById(id);
    }

    public boolean deleteById(Long id) {
        return jdbc.update("DELETE FROM customers WHERE id = ?", id) > 0;
    }

    public boolean emailTaken(String email, Long excludeId) {
        Integer count = excludeId == null
                ? jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE email = ?", Integer.class, email)
                : jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE email = ? AND id <> ?", Integer.class, email, excludeId);
        return count != null && count > 0;
    }
}
