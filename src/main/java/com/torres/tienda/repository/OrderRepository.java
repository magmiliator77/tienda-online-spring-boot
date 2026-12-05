package com.torres.tienda.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.torres.tienda.model.AppUser;
import com.torres.tienda.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Mis pedidos: se traen las líneas porque la vista muestra el total de cada pedido
    @EntityGraph(attributePaths = "items")
    List<Order> findByUserOrderByCreatedAtDesc(AppUser user);

    // Todos los pedidos con su cliente y sus líneas en una sola consulta (JOIN FETCH evita el N+1).
    // "distinct" para que no salga un pedido repetido por cada una de sus líneas
    @Query("select distinct o from Order o join fetch o.user left join fetch o.items order by o.createdAt desc")
    List<Order> findAllWithUserAndItems();

    // Detalle: pedido + cliente + líneas + producto de cada línea
    @Query("select o from Order o join fetch o.user left join fetch o.items i left join fetch i.product where o.id = :id")
    Optional<Order> findDetailById(Long id);
}
