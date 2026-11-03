package com.example.demo.shop;

public record Product(Long id, String name, String description, double price, String category, int stock) {
}
