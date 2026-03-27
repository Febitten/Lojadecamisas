package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}