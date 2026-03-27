package br.com.felipe.lojadecamisas.controller;

import br.com.felipe.lojadecamisas.entity.Promotion;
import br.com.felipe.lojadecamisas.service.PromotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping
    public Promotion create(@RequestBody Promotion promotion) {
        return promotionService.save(promotion);
    }

    @GetMapping
    public List<Promotion> findAll() {
        return promotionService.findAll();
    }

    @GetMapping("/{id}")
    public Promotion findById(@PathVariable Long id) {
        return promotionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Promoção não encontrada."));
    }
}