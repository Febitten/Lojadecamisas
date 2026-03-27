package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.Cart;
import br.com.felipe.lojadecamisas.enums.CartStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByStatus(CartStatus status);
}