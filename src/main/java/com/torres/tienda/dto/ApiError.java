package com.torres.tienda.dto;

// Cuerpo JSON de los errores del API, por ejemplo {"status": 404, "error": "Producto 99 no encontrado"}
public record ApiError(int status, String error) {
}
