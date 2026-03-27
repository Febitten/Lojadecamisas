package br.com.felipe.lojadecamisas.controller;

import br.com.felipe.lojadecamisas.entity.Review;
import br.com.felipe.lojadecamisas.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public Review createReview(@RequestParam Long orderId,
                               @RequestParam Long productId,
                               @RequestParam Integer rating,
                               @RequestParam(required = false) String comment) {
        return reviewService.createReview(orderId, productId, rating, comment);
    }

    @GetMapping("/product/{productId}")
    public List<Review> findByProduct(@PathVariable Long productId) {
        return reviewService.findByProduct(productId);
    }
}