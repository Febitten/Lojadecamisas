package br.com.felipe.lojadecamisas.controller;

import br.com.felipe.lojadecamisas.entity.Cart;
import br.com.felipe.lojadecamisas.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public Cart getCart() {
        return cartService.getActiveCart();
    }

    @PostMapping("/items")
    public Cart addItem(@RequestParam Long productId,
                        @RequestParam Integer quantity) {
        return cartService.addItem(productId, quantity);
    }

    @PutMapping("/items/{itemId}")
    public Cart updateItem(@PathVariable Long itemId,
                           @RequestParam Integer quantity) {
        return cartService.updateItem(itemId, quantity);
    }

    @DeleteMapping("/items/{itemId}")
    public Cart removeItem(@PathVariable Long itemId) {
        return cartService.removeItem(itemId);
    }
}