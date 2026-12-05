package com.torres.tienda.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.torres.tienda.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByNameAsc();

    // Para no repetir nombres (la columna es unique): al crear y al editar
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
