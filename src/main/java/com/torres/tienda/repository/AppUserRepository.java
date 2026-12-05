package com.torres.tienda.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.torres.tienda.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Los roles son EAGER, pero en un findAll() normal se cargarían con una consulta por usuario (N+1).
    // Con @EntityGraph vienen todos en la misma consulta
    @EntityGraph(attributePaths = "roles")
    List<AppUser> findAllByOrderByUsernameAsc();
}
