package com.porfolio.portfolio.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.porfolio.portfolio.dto.CartImage;
import com.porfolio.portfolio.model.Cart;
import com.porfolio.portfolio.model.CartItem;
import com.porfolio.portfolio.model.Paint;
import com.porfolio.portfolio.model.PaintStatus;

import jakarta.servlet.http.HttpSession;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "shopping_cart";

    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    // Prix, nom et images viennent de la base, jamais du client
    public void add(Paint paint, int quantity, HttpSession session) {
        if (paint.getStatus() == PaintStatus.SOLD) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produit indisponible");
        }
        Cart cart = getCart(session);
        int alreadyInCart = cart.quantityOf(paint.getIdPaint());
        if (alreadyInCart + quantity > paint.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant");
        }
        if (alreadyInCart == 0 && cart.isFull()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Panier plein");
        }

        List<CartImage> images = paint.getImagesUrl() == null ? List.of()
                : paint.getImagesUrl().stream().map(i -> new CartImage(i.getId(), i.getUrl())).toList();
        cart.addItem(new CartItem(paint.getIdPaint(), paint.getName(), paint.getPrice(), quantity, images));
    }

    public void removeProduct(Long productId, HttpSession session) {
        getCart(session).removeItem(productId);
    }

    public void clearCart(HttpSession session) {
        getCart(session).clear();
    }
}
