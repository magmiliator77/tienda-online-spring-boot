package com.torres.tienda.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Usuario de la aplicación. Se llama AppUser porque "user" es palabra reservada en muchas bases de datos
@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario tiene que tener entre 3 y 50 caracteres")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no es válido")
    @Size(max = 120, message = "El email no puede tener más de 120 caracteres")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // Se guarda cifrada con BCrypt (60 caracteres), nunca en texto plano
    @Column(nullable = false, length = 100)
    private String password;

    // Un usuario desactivado no puede iniciar sesión
    @Column(nullable = false)
    private boolean enabled = true;

    // N:N -> tabla intermedia user_role (user_id, role_id).
    // LAZY (lo normal en N:N): con EAGER, al listar pedidos se cargaban los roles de cada cliente con una
    // consulta por cliente (N+1) aunque no se usan. Donde sí hacen falta se piden con @EntityGraph
    @ManyToMany
    @JoinTable(
            name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    // 1:N -> la clave ajena está en Order.user
    @OneToMany(mappedBy = "user")
    private List<Order> orders = new ArrayList<>();

    public boolean hasRole(String roleName) {
        for (Role role : roles) {
            if (role.getName().equals(roleName)) {
                return true;
            }
        }
        return false;
    }
}
