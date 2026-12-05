package com.torres.tienda.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.torres.tienda.model.Product;

// Problema N+1: category, brand y tags son LAZY, así que al pintar una lista de productos
// Hibernate haría 1 consulta para los productos + 1 por cada categoría, marca y etiquetas de cada uno.
// Con @EntityGraph le decimos que los traiga en la misma consulta con JOINs.
public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findAllByOrderByNameAsc();

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findByCategoryIdOrderByNameAsc(Long categoryId);

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findByBrandIdOrderByNameAsc(Long brandId);

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    List<Product> findByNameContainingIgnoreCaseOrderByNameAsc(String text);

    @EntityGraph(attributePaths = {"category", "brand", "tags"})
    Optional<Product> findWithRelationsById(Long id);

    // Para no dejar borrar categorías, marcas o etiquetas que se están usando
    boolean existsByCategoryId(Long categoryId);

    boolean existsByBrandId(Long brandId);

    boolean existsByTagsId(Long tagId);
}
