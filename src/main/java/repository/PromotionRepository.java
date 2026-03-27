package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.Promotion;
import br.com.felipe.lojadecamisas.enums.PromotionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    List<Promotion> findByActiveTrueAndTypeAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
            PromotionType type,
            LocalDateTime now1,
            LocalDateTime now2
    );

    List<Promotion> findByNameAndActiveTrue(String name);
}