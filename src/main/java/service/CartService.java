package br.com.felipe.lojadecamisas.service;

import br.com.felipe.lojadecamisas.entity.Cart;
import br.com.felipe.lojadecamisas.entity.CartItem;
import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.entity.Promotion;
import br.com.felipe.lojadecamisas.enums.CartStatus;
import br.com.felipe.lojadecamisas.enums.PromotionType;
import br.com.felipe.lojadecamisas.repository.CartItemRepository;
import br.com.felipe.lojadecamisas.repository.CartRepository;
import br.com.felipe.lojadecamisas.repository.ProductRepository;
import br.com.felipe.lojadecamisas.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final PromotionRepository promotionRepository;

    public Cart getActiveCart() {
        return cartRepository.findByStatus(CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setStatus(CartStatus.ACTIVE);
                    cart.setTotal(BigDecimal.ZERO);
                    cart.setItems(new ArrayList<>());
                    return cartRepository.save(cart);
                });
    }

    public Cart addItem(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("A quantidade deve ser maior que zero.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        if (product.getStockQuantity() <= 0) {
            throw new RuntimeException("Produto sem estoque disponível.");
        }

        if (quantity > product.getStockQuantity()) {
            throw new RuntimeException("Quantidade solicitada maior que o estoque disponível.");
        }

        Cart cart = getActiveCart();

        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(quantity);
        cartItem.setPriceSnapshot(product.getPrice());

        cartItemRepository.save(cartItem);

        recalculateTotal(cart);

        return cartRepository.findById(cart.getId())
                .orElseThrow(() -> new RuntimeException("Carrinho não encontrado."));
    }

    public Cart updateItem(Long itemId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("A quantidade deve ser maior que zero.");
        }

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item do carrinho não encontrado."));

        Product product = cartItem.getProduct();

        if (product.getStockQuantity() > 0 && quantity > product.getStockQuantity()) {
            throw new RuntimeException("Quantidade solicitada maior que o estoque disponível.");
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        recalculateTotal(cartItem.getCart());

        return cartRepository.findById(cartItem.getCart().getId())
                .orElseThrow(() -> new RuntimeException("Carrinho não encontrado."));
    }

    public Cart removeItem(Long itemId) {
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item do carrinho não encontrado."));

        Cart cart = cartItem.getCart();

        cartItemRepository.deleteById(itemId);

        recalculateTotal(cart);

        return cartRepository.findById(cart.getId())
                .orElseThrow(() -> new RuntimeException("Carrinho não encontrado."));
    }

    public Cart applyCoupon(String code) {
        if (code == null || code.isBlank()) {
            throw new RuntimeException("O código do cupom é obrigatório.");
        }

        Cart cart = getActiveCart();

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("O carrinho está vazio.");
        }

        List<Promotion> coupons = promotionRepository.findByNameAndActiveTrue(code);

        if (coupons.isEmpty()) {
            throw new RuntimeException("Cupom não encontrado ou inativo.");
        }

        Promotion coupon = coupons.get(0); // pega o primeiro válido

        LocalDateTime now = LocalDateTime.now();

        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) {
            throw new RuntimeException("Cupom ainda não está válido.");
        }

        if (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil())) {
            throw new RuntimeException("Cupom expirado.");
        }

        if (coupon.getUsageLimit() != null && coupon.getTimesUsed() != null
                && coupon.getTimesUsed() >= coupon.getUsageLimit()) {
            throw new RuntimeException("Cupom sem usos disponíveis.");
        }

        if (!isCouponApplicable(cart, coupon)) {
            throw new RuntimeException("Cupom sem relação com os produtos do carrinho.");
        }

        cart.setAppliedCoupon(coupon);
        cartRepository.save(cart);

        recalculateTotal(cart);

        return cartRepository.findById(cart.getId())
                .orElseThrow(() -> new RuntimeException("Carrinho não encontrado."));
    }

    private boolean isCouponApplicable(Cart cart, Promotion coupon) {
        if (coupon.getProduct() == null && coupon.getCategory() == null) {
            return true;
        }

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            return false;
        }

        for (CartItem item : cart.getItems()) {
            if (coupon.getProduct() != null
                    && item.getProduct().getId().equals(coupon.getProduct().getId())) {
                return true;
            }

            if (coupon.getCategory() != null
                    && item.getProduct().getCategory() != null
                    && item.getProduct().getCategory().getId().equals(coupon.getCategory().getId())) {
                return true;
            }
        }

        return false;
    }

    private void recalculateTotal(Cart cart) {
        Cart managedCart = cartRepository.findById(cart.getId())
                .orElseThrow(() -> new RuntimeException("Carrinho não encontrado."));

        BigDecimal total = BigDecimal.ZERO;
        List<BigDecimal> eligibleUnitPrices = new ArrayList<>();

        if (managedCart.getItems() != null) {
            for (CartItem item : managedCart.getItems()) {
                BigDecimal itemTotal = item.getPriceSnapshot()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));
                total = total.add(itemTotal);

                for (int i = 0; i < item.getQuantity(); i++) {
                    eligibleUnitPrices.add(item.getPriceSnapshot());
                }
            }
        }

        LocalDateTime now = LocalDateTime.now();

        List<Promotion> activeBuyXGetYPromotions =
                promotionRepository.findByActiveTrueAndTypeAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
                        PromotionType.BUY_X_GET_Y,
                        now,
                        now
                );

        if (!activeBuyXGetYPromotions.isEmpty()) {
            Promotion promotion = activeBuyXGetYPromotions.get(0);

            Integer buyQuantity = promotion.getBuyQuantity();
            Integer payQuantity = promotion.getPayQuantity();

            if (buyQuantity != null && payQuantity != null && buyQuantity > payQuantity) {
                int freeItemsPerGroup = buyQuantity - payQuantity;
                int numberOfGroups = eligibleUnitPrices.size() / buyQuantity;
                int totalFreeItems = numberOfGroups * freeItemsPerGroup;

                eligibleUnitPrices.sort(Comparator.naturalOrder());

                BigDecimal buyXGetYDiscount = BigDecimal.ZERO;

                for (int i = 0; i < totalFreeItems && i < eligibleUnitPrices.size(); i++) {
                    buyXGetYDiscount = buyXGetYDiscount.add(eligibleUnitPrices.get(i));
                }

                total = total.subtract(buyXGetYDiscount);
            }
        }

        if (managedCart.getAppliedCoupon() != null) {
            Promotion coupon = managedCart.getAppliedCoupon();

            if (coupon.getType() == PromotionType.PERCENTAGE) {
                BigDecimal discount = total.multiply(coupon.getValue())
                        .divide(BigDecimal.valueOf(100));
                total = total.subtract(discount);
            }

            if (coupon.getType() == PromotionType.FIXED) {
                total = total.subtract(coupon.getValue());
            }
        }

        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        managedCart.setTotal(total);
        cartRepository.save(managedCart);
    }
}