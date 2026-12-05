package com.torres.tienda.exception;

// Se lanza cuando se pide algo que no existe (equivale al findOrFail de Laravel).
// La web la convierte en la página 404 y el API en un JSON con status 404
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
