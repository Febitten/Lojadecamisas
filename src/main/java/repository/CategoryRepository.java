package br.com.felipe.lojadecamisas.repository;

import br.com.felipe.lojadecamisas.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByNameAndParent_Id(String name, Long parentId);

    Optional<Category> findByNameAndParentIsNull(String name);
}