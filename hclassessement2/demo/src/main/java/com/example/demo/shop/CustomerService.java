package com.example.demo.shop;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    public Customer register(RegisterRequest req) {
        if (req.name() == null || req.name().isBlank() || req.email() == null || req.email().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name and email are required");
        }
        if (customers.emailTaken(req.email(), null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered: " + req.email());
        }
        return customers.register(req.name(), req.email(), req.address());
    }

    public List<Customer> findAll() {
        return customers.findAll();
    }

    public Customer get(Long id) {
        Customer customer = customers.findById(id);
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        return customer;
    }

    public Customer update(Long id, RegisterRequest req) {
        get(id);
        if (req.email() != null && customers.emailTaken(req.email(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use: " + req.email());
        }
        return customers.update(id, req.name(), req.email(), req.address());
    }

    public void delete(Long id) {
        if (!customers.deleteById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
    }
}
