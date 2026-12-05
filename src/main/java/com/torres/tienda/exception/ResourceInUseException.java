package com.torres.tienda.exception;

// No se puede borrar una categoría, marca o etiqueta que todavía tiene productos
public class ResourceInUseException extends BusinessException {

    public ResourceInUseException(String what) {
        super("No se puede eliminar " + what + " porque tiene productos asociados");
    }
}
