package br.com.felipe.lojadecamisas.service;

import br.com.felipe.lojadecamisas.entity.Cart;
import br.com.felipe.lojadecamisas.entity.CartItem;
import br.com.felipe.lojadecamisas.entity.Order;
import br.com.felipe.lojadecamisas.entity.OrderItem;
import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.enums.CartStatus;
import br.com.felipe.lojadecamisas.enums.OrderStatus;
import br.com.felipe.lojadecamisas.repository.CartRepository;
import br.com.felipe.lojadecamisas.repository.OrderItemRepository;
import br.com.felipe.lojadecamisas.repository.OrderRepository;
import br.com.felipe.lojadecamisas.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public Order checkout() {

        Cart cart = cartRepository.findByStatus(CartStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Nenhum carrinho ativo encontrado."));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("O carrinho está vazio.");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Estoque insuficiente para o produto: " + product.getName());
            }

            BigDecimal itemTotal = cartItem.getPriceSnapshot()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            total = total.add(itemTotal);
        }

        Order order = new Order();
        order.setDiscount(BigDecimal.ZERO);
        order.setFreight(BigDecimal.ZERO);
        order.setTotal(total);
        order.setStatus(OrderStatus.CREATED);

        Order savedOrder = orderRepository.save(order);

        ArrayList<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceSnapshot(cartItem.getPriceSnapshot());

            OrderItem savedItem = orderItemRepository.save(orderItem);
            orderItems.add(savedItem);

            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        savedOrder.setItems(orderItems);
        Order finalOrder = orderRepository.save(savedOrder);

        cart.setStatus(CartStatus.CHECKED_OUT);
        cartRepository.save(cart);

        return finalOrder;
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public Order cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado."));

        if (order.getStatus() != OrderStatus.CREATED && order.getStatus() != OrderStatus.PAID) {
            throw new RuntimeException("Só é possível cancelar pedidos com status CREATED ou PAID.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}