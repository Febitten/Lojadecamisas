package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.Order;
import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByOrderEntityAndProduct(Order order, Product product);

    List<Review> findByProduct(Product product);
}