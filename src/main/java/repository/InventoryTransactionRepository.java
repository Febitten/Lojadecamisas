package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.InventoryTransaction;
import br.com.felipe.lojadecamisas.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

    List<InventoryTransaction> findByProduct(Product product);
}