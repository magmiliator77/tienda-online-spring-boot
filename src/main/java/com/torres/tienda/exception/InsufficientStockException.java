package com.torres.tienda.exception;

// Se pide más cantidad de un producto de la que hay en stock
public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String productName, int requested, int available) {
        super("No hay stock suficiente de \"" + productName + "\": has pedido " + requested
                + " y solo quedan " + available);
    }
}
