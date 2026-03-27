package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}