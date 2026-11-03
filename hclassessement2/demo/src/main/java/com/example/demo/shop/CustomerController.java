package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customers;

    public CustomerController(CustomerRepository customers) {
        this.customers = customers;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest req) {
        if (req.name() == null || req.name().isBlank()
                || req.email() == null || req.email().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name and email are required");
        }
        if (customers.emailTaken(req.email(), null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered: " + req.email());
        }
        Customer c = customers.register(req.name(), req.email(), req.address());
        return payload("Customer registered", c);
    }

    @GetMapping
    public List<Customer> getAll() {
        return customers.findAll();
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        Customer c = customers.findById(id);
        if (c == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        return c;
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody RegisterRequest req) {
        Customer existing = customers.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        String newEmail = req.email() == null ? null : req.email();
        if (newEmail != null && customers.emailTaken(newEmail, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use: " + newEmail);
        }
        Customer c = customers.update(id, req.name(), newEmail, req.address());
        return payload("Customer updated", c);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        if (!customers.deleteById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", "Customer deleted");
        payload.put("customerId", id);
        return payload;
    }

    private Map<String, Object> payload(String message, Customer c) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", message);
        payload.put("customer", c);
        return payload;
    }

    record RegisterRequest(String name, String email, String address) {}
}
