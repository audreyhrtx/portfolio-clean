package com.porfolio.portfolio.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {

    public static final int MAX_DISTINCT_ITEMS = 50;

    private final List<CartItem> items = new ArrayList<>();

    public synchronized int quantityOf(Long productId) {
        return items.stream().filter(i -> i.getIdPaint().equals(productId)).mapToInt(CartItem::getQuantity).sum();
    }

    public synchronized boolean isFull() {
        return items.size() >= MAX_DISTINCT_ITEMS;
    }

    public synchronized void addItem(CartItem item) {
        for (CartItem i : items) {
            if (i.getIdPaint().equals(item.getIdPaint())) {
                i.setQuantity(i.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public synchronized void removeItem(Long productId) {
        items.removeIf(i -> i.getIdPaint().equals(productId));
    }

    public synchronized BigDecimal getTotal() {
        return items.stream().map(CartItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized List<CartItem> getItems() {
        return List.copyOf(items);
    }

    public synchronized void clear() {
        items.clear();
    }

}
