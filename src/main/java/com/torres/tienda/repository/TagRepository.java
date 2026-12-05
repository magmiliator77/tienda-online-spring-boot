package com.torres.tienda.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.torres.tienda.model.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {

    List<Tag> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
