package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}