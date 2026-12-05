package com.torres.tienda.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torres.tienda.exception.ResourceInUseException;
import com.torres.tienda.exception.ResourceNotFoundException;
import com.torres.tienda.model.Category;
import com.torres.tienda.repository.CategoryRepository;
import com.torres.tienda.repository.ProductRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    // Único sitio donde se busca una categoría por id: si no existe, lanza la excepción con su mensaje
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría " + id + " no encontrada"));
    }

    // id es null al crear; al editar se excluye la propia categoría
    public boolean isNameTaken(String name, Long id) {
        // Un nombre vacío ya lo rechaza @NotBlank
        if (name == null || name.isBlank()) {
            return false;
        }
        if (id == null) {
            return categoryRepository.existsByNameIgnoreCase(name);
        }
        return categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id);
    }

    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new ResourceInUseException("la categoría \"" + category.getName() + "\"");
        }
        categoryRepository.delete(category);
    }
}
