package com.torres.tienda.exception;

// Clase base de los errores de reglas de negocio (stock, borrados no permitidos...).
// Todas se gestionan en un único sitio (WebExceptionHandler), que muestra el mensaje al usuario
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
