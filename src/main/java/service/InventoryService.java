package br.com.felipe.lojadecamisas.service;

import br.com.felipe.lojadecamisas.entity.InventoryTransaction;
import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.enums.InventoryTransactionType;
import br.com.felipe.lojadecamisas.repository.InventoryTransactionRepository;
import br.com.felipe.lojadecamisas.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;

    public Product addStock(Long productId, Integer quantity, String reason) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("A quantidade de entrada deve ser maior que zero.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        product.setStockQuantity(product.getStockQuantity() + quantity);
        Product updatedProduct = productRepository.save(product);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(updatedProduct);
        transaction.setType(InventoryTransactionType.ENTRY);
        transaction.setQuantity(quantity);
        transaction.setReason(reason);

        inventoryTransactionRepository.save(transaction);

        return updatedProduct;
    }

    public Product removeStock(Long productId, Integer quantity, String reason) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("A quantidade de saída deve ser maior que zero.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Estoque insuficiente para realizar a saída.");
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        Product updatedProduct = productRepository.save(product);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(updatedProduct);
        transaction.setType(InventoryTransactionType.EXIT);
        transaction.setQuantity(quantity);
        transaction.setReason(reason);

        inventoryTransactionRepository.save(transaction);

        return updatedProduct;
    }

    public Product adjustStock(Long productId, Integer quantity, String reason) {
        if (quantity == null || quantity < 0) {
            throw new RuntimeException("A quantidade ajustada não pode ser negativa.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        product.setStockQuantity(quantity);
        Product updatedProduct = productRepository.save(product);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(updatedProduct);
        transaction.setType(InventoryTransactionType.ADJUST);
        transaction.setQuantity(quantity);
        transaction.setReason(reason);

        inventoryTransactionRepository.save(transaction);

        return updatedProduct;
    }

    public List<InventoryTransaction> findByProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        return inventoryTransactionRepository.findByProduct(product);
    }
}