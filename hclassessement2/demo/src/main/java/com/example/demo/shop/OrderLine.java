package com.example.demo.shop;

public record OrderLine(Long productId, String productName, double unitPrice, int quantity, double subtotal) {}
