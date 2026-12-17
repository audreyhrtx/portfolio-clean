package com.porfolio.portfolio.control;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.porfolio.portfolio.dto.AddToCartRequest;
import com.porfolio.portfolio.model.Cart;
import com.porfolio.portfolio.model.Paint;
import com.porfolio.portfolio.repository.PaintRepository;
import com.porfolio.portfolio.service.CartService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final PaintRepository paintRepository;

    public CartController(CartService cartService, PaintRepository paintRepository) {
        this.cartService = cartService;
        this.paintRepository = paintRepository;
    }

    @GetMapping
    public Cart getCart(HttpSession session) {
        return cartService.getCart(session);
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<Void> removeProduct(@PathVariable Long productId, HttpSession session) {
        cartService.removeProduct(productId, session);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(HttpSession session) {
        cartService.clearCart(session);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @PostMapping("/add")
    public ResponseEntity<Paint> addProduct(@Valid @RequestBody AddToCartRequest request, HttpSession session) {
        Paint paint = paintRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        cartService.add(paint, request.getQuantity(), session);
        return new ResponseEntity<>(paint, HttpStatus.ACCEPTED);
    }

}
