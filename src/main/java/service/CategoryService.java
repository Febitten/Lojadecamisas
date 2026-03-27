package br.com.felipe.lojadecamisas.service;

import br.com.felipe.lojadecamisas.entity.Category;
import br.com.felipe.lojadecamisas.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public Category save(Category category) {
        validateDuplicateCategory(category);
        return categoryRepository.save(category);
    }

    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }

    public Category update(Long id, Category category) {
        Optional<Category> categoryOptional = categoryRepository.findById(id);

        if (categoryOptional.isEmpty()) {
            throw new RuntimeException("Categoria não encontrada.");
        }

        Category existingCategory = categoryOptional.get();

        boolean duplicateExists;

        if (category.getParent() == null) {
            Optional<Category> found = categoryRepository.findByNameAndParentIsNull(category.getName());
            duplicateExists = found.isPresent() && !found.get().getId().equals(id);
        } else {
            Optional<Category> found = categoryRepository.findByNameAndParent_Id(
                    category.getName(),
                    category.getParent().getId()
            );
            duplicateExists = found.isPresent() && !found.get().getId().equals(id);
        }

        if (duplicateExists) {
            throw new RuntimeException("Já existe uma categoria com esse nome neste nível.");
        }

        existingCategory.setName(category.getName());
        existingCategory.setParent(category.getParent());

        return categoryRepository.save(existingCategory);
    }

    private void validateDuplicateCategory(Category category) {
        if (category.getParent() == null) {
            Optional<Category> existingCategory = categoryRepository.findByNameAndParentIsNull(category.getName());

            if (existingCategory.isPresent()) {
                throw new RuntimeException("Já existe uma categoria com esse nome neste nível.");
            }
        } else {
            Optional<Category> existingCategory = categoryRepository.findByNameAndParent_Id(
                    category.getName(),
                    category.getParent().getId()
            );

            if (existingCategory.isPresent()) {
                throw new RuntimeException("Já existe uma categoria com esse nome neste nível.");
            }
        }
    }
}