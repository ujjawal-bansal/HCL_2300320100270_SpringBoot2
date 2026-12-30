package com.example.demo.shop;

record ProductRequest(String name, String description, Double price, String category,
            Integer stock) {}
