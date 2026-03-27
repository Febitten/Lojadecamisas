package br.com.felipe.lojadecamisas.service;

import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Product save(Product product) {

        Optional<Product> existing = productRepository.findBySku(product.getSku());

        if (existing.isPresent()) {
            throw new RuntimeException("Já existe um produto com esse SKU.");
        }

        if (product.getStockQuantity() < 0) {
            throw new RuntimeException("Estoque não pode ser negativo.");
        }

        return productRepository.save(product);
    }

    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    public Product update(Long id, Product product) {

        Optional<Product> optionalProduct = productRepository.findById(id);

        if (optionalProduct.isEmpty()) {
            throw new RuntimeException("Produto não encontrado.");
        }

        Product existingProduct = optionalProduct.get();

        if (product.getStockQuantity() < 0) {
            throw new RuntimeException("Estoque não pode ser negativo.");
        }

        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setSku(product.getSku());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setCostPrice(product.getCostPrice());
        existingProduct.setStockQuantity(product.getStockQuantity());
        existingProduct.setActive(product.getActive());
        existingProduct.setCategory(product.getCategory());

        return productRepository.save(existingProduct);
    }
}