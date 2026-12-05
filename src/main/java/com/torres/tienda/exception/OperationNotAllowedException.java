package com.torres.tienda.exception;

// Operación que las reglas de negocio no permiten: cancelar un pedido que ya no está PENDING,
// hacer un pedido vacío, que un administrador se desactive a sí mismo...
public class OperationNotAllowedException extends BusinessException {

    public OperationNotAllowedException(String message) {
        super(message);
    }
}
