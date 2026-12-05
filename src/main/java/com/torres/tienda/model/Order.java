package com.torres.tienda.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Pedido de un cliente. La tabla se llama "orders" porque ORDER es palabra reservada en SQL (ORDER BY)
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // STRING guarda el texto ("PENDING"); con ORDINAL guardaría 0, 1, 2... y se rompería al reordenar el enum
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    // N:1 -> la clave ajena user_id está en la tabla orders
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    // 1:N -> las líneas van con el pedido: si se guarda o borra el pedido, se guardan o borran sus líneas (cascade),
    // y si se quita una línea de la lista se borra de la base de datos (orphanRemoval)
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    // Añade una línea y deja bien puestos los dos lados de la relación
    public void addItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }

    // El total no se guarda: se calcula sumando las líneas
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }
}
