package com.torres.tienda.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;

// Formulario de nuevo pedido: un campo "quantities[idProducto]" por cada producto del catálogo.
// Spring lo rellena como un mapa: id del producto -> cantidad
@Getter
@Setter
public class OrderForm {

    private Map<Long, Integer> quantities = new HashMap<>();
}
