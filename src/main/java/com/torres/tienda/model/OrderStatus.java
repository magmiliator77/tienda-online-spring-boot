package com.torres.tienda.model;

// Estados por los que pasa un pedido. En la base de datos se guarda el nombre (PENDING...)
// y en las vistas se enseña el texto en español (label)
public enum OrderStatus {
    PENDING("Pendiente"),     // recién hecho, todavía se puede cancelar
    CONFIRMED("Confirmado"),  // aceptado por la tienda
    SHIPPED("Enviado"),       // enviado
    CANCELLED("Cancelado");   // cancelado (se devuelve el stock)

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
