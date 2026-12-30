package com.example.demo.shop;

import java.util.List;

public record Order(Long id, String customerName, String email, String address,
            double total, String status, String createdAt, List<OrderLine> items) {}
