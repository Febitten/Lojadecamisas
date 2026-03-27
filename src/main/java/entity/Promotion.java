package br.com.felipe.lojadecamisas.entity;

import br.com.felipe.lojadecamisas.entity.Product;
import br.com.felipe.lojadecamisas.entity.Category;
import br.com.felipe.lojadecamisas.enums.PromotionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "promotion_seq")
    @SequenceGenerator(name = "promotion_seq", sequenceName = "promotion_seq", allocationSize = 1)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private PromotionType type;

    // valor da promoção
    // ex: 10% ou R$20 ou quantidade no "leve X pague Y"
    @Column(name = "value", nullable = false, precision = 10, scale = 2)
    private BigDecimal value;

    // usado para promoções tipo leve X pague Y
    @Column(name = "buy_quantity")
    private Integer buyQuantity;

    @Column(name = "pay_quantity")
    private Integer payQuantity;

    // validade
    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    // limite de uso
    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Column(name = "times_used")
    private Integer timesUsed;

    // ativa ou não
    @Column(name = "active")
    private Boolean active;

    // opcional: vincular a produto
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // opcional: vincular a categoria
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}