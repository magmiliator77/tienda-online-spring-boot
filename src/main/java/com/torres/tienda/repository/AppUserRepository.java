package com.torres.tienda.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.torres.tienda.model.AppUser;

// Los roles son LAZY: los métodos que los necesitan los traen en la misma consulta con @EntityGraph
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // Login y usuario actual: hacen falta los roles
    @EntityGraph(attributePaths = "roles")
    Optional<AppUser> findByUsername(String username);

    // Formulario de roles del administrador
    @EntityGraph(attributePaths = "roles")
    Optional<AppUser> findWithRolesById(Long id);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Lista de usuarios con sus roles en una sola consulta (sin el JOIN serían 1 + N consultas)
    @EntityGraph(attributePaths = "roles")
    List<AppUser> findAllByOrderByUsernameAsc();
}
