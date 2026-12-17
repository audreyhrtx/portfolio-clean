package com.porfolio.portfolio.model;

import java.io.Serializable;
import java.util.List;

import com.porfolio.portfolio.dto.CartImage;

// Ligne de panier stockée en session : copie simple (pas d'entité JPA détachée)
public class CartItem implements Serializable {

    private final int idPaint;
    private final String name;
    private final double price;
    private int quantity;
    private final List<CartImage> imagesUrl;

    public CartItem(int idPaint, String name, double price, int quantity, List<CartImage> imagesUrl) {
        this.idPaint = idPaint;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imagesUrl = imagesUrl;
    }

    public int getIdPaint() {
        return idPaint;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public List<CartImage> getImagesUrl() {
        return imagesUrl;
    }

    public double getTotalPrice() {
        return price * quantity;
    }
}
