package br.com.felipe.lojadecamisas.controller;

import br.com.felipe.lojadecamisas.entity.Cart;
import br.com.felipe.lojadecamisas.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CartService cartService;

    @PostMapping("/apply")
    public Cart applyCoupon(@RequestParam String code) {
        return cartService.applyCoupon(code);
    }
}