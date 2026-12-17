package com.porfolio.portfolio.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {

    public static final int MAX_DISTINCT_ITEMS = 50;

    private final List<CartItem> items = new ArrayList<>();

    public synchronized int quantityOf(int productId) {
        return items.stream().filter(i -> i.getIdPaint() == productId).mapToInt(CartItem::getQuantity).sum();
    }

    public synchronized boolean isFull() {
        return items.size() >= MAX_DISTINCT_ITEMS;
    }

    public synchronized void addItem(CartItem item) {
        for (CartItem i : items) {
            if (i.getIdPaint() == item.getIdPaint()) {
                i.setQuantity(i.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public synchronized void removeItem(int productId) {
        items.removeIf(i -> i.getIdPaint() == productId);
    }

    public synchronized double getTotal() {
        return items.stream().mapToDouble(CartItem::getTotalPrice).sum();
    }

    public synchronized List<CartItem> getItems() {
        return List.copyOf(items);
    }

    public synchronized void clear() {
        items.clear();
    }

}
