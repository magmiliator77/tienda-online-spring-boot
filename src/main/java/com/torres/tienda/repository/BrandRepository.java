package com.torres.tienda.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.torres.tienda.model.Brand;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    List<Brand> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
