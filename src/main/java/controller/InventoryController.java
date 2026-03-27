package br.com.felipe.lojadecamisas.controller;

import br.com.felipe.lojadecamisas.entity.InventoryTransaction;
import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/{productId}/add")
    public Product addStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String reason
    ) {
        return inventoryService.addStock(productId, quantity, reason);
    }

    @PostMapping("/{productId}/remove")
    public Product removeStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String reason
    ) {
        return inventoryService.removeStock(productId, quantity, reason);
    }

    @PostMapping("/{productId}/adjust")
    public Product adjustStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String reason
    ) {
        return inventoryService.adjustStock(productId, quantity, reason);
    }

    @GetMapping("/{productId}")
    public List<InventoryTransaction> findByProduct(@PathVariable Long productId) {
        return inventoryService.findByProduct(productId);
    }
}