package com.torres.tienda.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Rol de usuario: ADMIN, GESTOR o CLIENTE (tabla role)
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Se guarda sin el prefijo "ROLE_"; Spring Security se lo añade al cargar el usuario
    @Column(nullable = false, unique = true, length = 20)
    private String name;

    // N:N -> el lado propietario es AppUser.roles (tabla user_role)
    @ManyToMany(mappedBy = "roles")
    private Set<AppUser> users = new HashSet<>();

    public Role(String name) {
        this.name = name;
    }
}
