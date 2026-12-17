package com.porfolio.portfolio.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import com.porfolio.portfolio.dto.CartImage;

// Ligne de panier stockée en session : copie simple (pas d'entité JPA détachée)
public class CartItem implements Serializable {

    private final Long idPaint;
    private final String name;
    private final BigDecimal price;
    private int quantity;
    private final List<CartImage> imagesUrl;

    public CartItem(Long idPaint, String name, BigDecimal price, int quantity, List<CartImage> imagesUrl) {
        this.idPaint = idPaint;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imagesUrl = imagesUrl;
    }

    public Long getIdPaint() {
        return idPaint;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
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

    public BigDecimal getTotalPrice() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
