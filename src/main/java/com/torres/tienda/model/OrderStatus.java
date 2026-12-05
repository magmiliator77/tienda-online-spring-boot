package com.torres.tienda.model;

// Estados por los que pasa un pedido
public enum OrderStatus {
    PENDING,    // recién hecho, todavía se puede cancelar
    CONFIRMED,  // aceptado por la tienda
    SHIPPED,    // enviado
    CANCELLED   // cancelado (se devuelve el stock)
}
