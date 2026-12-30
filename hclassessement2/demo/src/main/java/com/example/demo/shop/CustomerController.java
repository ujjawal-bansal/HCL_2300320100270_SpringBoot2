package com.example.demo.shop;

import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customers;

    public CustomerController(CustomerService customers) {
        this.customers = customers;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest req) {
        return payload("Customer registered", customers.register(req));
    }

    @GetMapping
    public List<Customer> getAll() {
        return customers.findAll();
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return customers.get(id);
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody RegisterRequest req) {
        return payload("Customer updated", customers.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        customers.delete(id);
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
}
