package com.torres.tienda.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Producto de la tienda (tabla product)
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede tener más de 150 caracteres")
    @Column(nullable = false, length = 150)
    private String name;

    // Puede ser nulo
    @Size(max = 1000, message = "La descripción no puede tener más de 1000 caracteres")
    @Column(length = 1000)
    private String description;

    // BigDecimal y no Double: con dinero no se puede perder precisión
    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio tiene que ser mayor que 0")
    @Digits(integer = 8, fraction = 2, message = "El precio admite como mucho 2 decimales")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(nullable = false)
    private Integer stock;

    // N:1 -> la clave ajena category_id está en la tabla product (Product es el propietario)
    @NotNull(message = "La categoría es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NotNull(message = "La marca es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    // N:N -> tabla intermedia product_tag (product_id, tag_id). Product es el propietario
    @ManyToMany
    @JoinTable(
            name = "product_tag",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

    // 1:N -> líneas de pedido en las que aparece este producto
    @OneToMany(mappedBy = "product")
    private List<OrderItem> orderItems = new ArrayList<>();

    // Para marcar las casillas de etiquetas en el formulario. Se compara por id porque las etiquetas
    // del producto y las de la lista completa se cargan en consultas distintas (son objetos distintos)
    public boolean hasTag(Long tagId) {
        for (Tag tag : tags) {
            if (tag.getId().equals(tagId)) {
                return true;
            }
        }
        return false;
    }
}
