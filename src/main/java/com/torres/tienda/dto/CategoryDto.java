package com.torres.tienda.dto;

import com.torres.tienda.model.Category;

// Lo que el API devuelve de una categoría. Se usa un record en vez de la entidad para elegir los campos
// y para no serializar la lista de productos (Category -> products -> category -> ... bucle infinito)
public record CategoryDto(Long id, String name, String description) {

    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getId(), category.getName(), category.getDescription());
    }
}
