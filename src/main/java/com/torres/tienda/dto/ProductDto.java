package com.torres.tienda.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.torres.tienda.model.Product;
import com.torres.tienda.model.Tag;

// Producto con su categoría, su marca y sus etiquetas ya resueltas (sin las líneas de pedido)
public record ProductDto(Long id, String name, String description, BigDecimal price, Integer stock,
        CategoryDto category, BrandDto brand, List<TagDto> tags) {

    public static ProductDto from(Product product) {
        List<TagDto> tags = new ArrayList<>();
        for (Tag tag : product.getTags()) {
            tags.add(TagDto.from(tag));
        }
        return new ProductDto(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStock(),
                CategoryDto.from(product.getCategory()), BrandDto.from(product.getBrand()), tags);
    }
}
