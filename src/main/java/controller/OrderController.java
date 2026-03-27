package br.com.felipe.lojadecamisas.controller;

import br.com.felipe.lojadecamisas.entity.Order;
import br.com.felipe.lojadecamisas.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Order checkout() {
        return orderService.checkout();
    }

    @GetMapping("/{id}")
    public Order findById(@PathVariable Long id) {
        return orderService.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado."));
    }

    @PostMapping("/{id}/cancel")
    public Order cancelOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }
}