package com.torres.tienda.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.torres.tienda.dto.ApiError;
import com.torres.tienda.exception.ResourceNotFoundException;

// Errores del API en JSON. basePackages hace que solo afecte a los controladores del API;
// la web tiene su propio gestor (WebExceptionHandler) que devuelve páginas HTML
@RestControllerAdvice(basePackages = "com.torres.tienda.controller.api")
public class ApiExceptionHandler {

    // GET /api/products/99 -> 404 {"status": 404, "error": "Producto 99 no encontrado"}
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError notFound(ResourceNotFoundException exception) {
        return new ApiError(404, exception.getMessage());
    }

    // GET /api/products/abc o ?categoryId=abc -> 400 en vez de un error 500
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError badParameter(MethodArgumentTypeMismatchException exception) {
        return new ApiError(400, "El valor \"" + exception.getValue() + "\" no es válido para " + exception.getName());
    }
}
