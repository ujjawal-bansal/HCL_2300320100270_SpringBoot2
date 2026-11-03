package com.example.demo.shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public static class CartItem {
        private Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() {
            return product;
        }

        public void setProduct(Product product) {
            this.product = product;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getSubtotal() {
            return product.price() * quantity;
        }
    }

    public void add(Product product) {
        add(product, 1);
    }

    public void add(Product product, int quantity) {
        CartItem item = items.get(product.id());
        if (item == null) {
            items.put(product.id(), new CartItem(product, Math.max(1, quantity)));
        } else {
            item.setQuantity(item.getQuantity() + Math.max(1, quantity));
        }
    }

    public void updateQuantity(Long productId, int quantity) {
        if (quantity <= 0) {
            items.remove(productId);
        } else {
            CartItem item = items.get(productId);
            if (item != null)
                item.setQuantity(quantity);
        }
    }

    public void remove(Long productId) {
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public Map<Long, CartItem> getItems() {
        return items;
    }

    public List<Map<String, Object>> getLines() {
        List<Map<String, Object>> lines = new ArrayList<>();
        for (CartItem item : items.values()) {
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("productId", item.getProduct().id());
            line.put("name", item.getProduct().name());
            line.put("description", item.getProduct().description());
            line.put("price", item.getProduct().price());
            line.put("category", item.getProduct().category());
            line.put("quantity", item.getQuantity());
            line.put("subtotal", item.getSubtotal());
            lines.add(line);
        }
        return lines;
    }

    public double getGrandTotal() {
        return getTotalRounded();
    }

    public int getTotalItems() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public double getTotal() {
        return items.values().stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public double getTotalRounded() {
        return BigDecimal.valueOf(getTotal()).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
