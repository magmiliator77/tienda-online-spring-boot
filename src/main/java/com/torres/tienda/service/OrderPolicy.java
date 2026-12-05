package com.torres.tienda.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.torres.tienda.model.AppUser;
import com.torres.tienda.model.Order;

// Equivale a una Policy de Laravel: en un solo sitio se decide quién puede ver o cancelar un pedido.
// Con los roles no basta, porque un CLIENTE solo puede tocar SUS pedidos: hay que mirar el dueño.
@Component
public class OrderPolicy {

    // GESTOR y ADMIN pueden con todos los pedidos; un CLIENTE solo con los suyos
    public boolean canAccess(AppUser user, Order order) {
        if (user.hasRole("ADMIN") || user.hasRole("GESTOR")) {
            return true;
        }
        return order.getUser().getId().equals(user.getId());
    }

    // Spring Security convierte AccessDeniedException en la página 403 (acceso denegado)
    public void checkAccess(AppUser user, Order order) {
        if (!canAccess(user, order)) {
            throw new AccessDeniedException("El pedido " + order.getId() + " es de otro cliente");
        }
    }
}
