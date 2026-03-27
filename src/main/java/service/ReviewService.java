package br.com.felipe.lojadecamisas.service;

import br.com.felipe.lojadecamisas.entity.Order;
import br.com.felipe.lojadecamisas.entity.OrderItem;
import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.entity.Review;
import br.com.felipe.lojadecamisas.repository.OrderRepository;
import br.com.felipe.lojadecamisas.repository.ProductRepository;
import br.com.felipe.lojadecamisas.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public Review createReview(Long orderId, Long productId, Integer rating, String comment) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new RuntimeException("A nota deve estar entre 1 e 5.");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado."));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        boolean productExistsInOrder = false;

        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                if (item.getProduct().getId().equals(productId)) {
                    productExistsInOrder = true;
                    break;
                }
            }
        }

        if (!productExistsInOrder) {
            throw new RuntimeException("Esse produto não pertence a esse pedido.");
        }

        if (reviewRepository.findByOrderEntityAndProduct(order, product).isPresent()) {
            throw new RuntimeException("Já existe avaliação para esse produto nesse pedido.");
        }

        Review review = new Review();
        review.setOrderEntity(order);
        review.setProduct(product);
        review.setRating(rating);
        review.setComment(comment);

        Review savedReview = reviewRepository.save(review);

        updateProductAverageRating(product);

        return savedReview;
    }

    public List<Review> findByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        return reviewRepository.findByProduct(product);
    }

    private void updateProductAverageRating(Product product) {
        List<Review> reviews = reviewRepository.findByProduct(product);

        if (reviews.isEmpty()) {
            product.setAverageRating(0.0);
        } else {
            double sum = 0;

            for (Review review : reviews) {
                sum += review.getRating();
            }

            double average = sum / reviews.size();
            product.setAverageRating(average);
        }

        productRepository.save(product);
    }
}