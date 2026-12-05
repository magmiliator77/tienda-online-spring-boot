package com.torres.tienda.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.torres.tienda.dto.ProductDto;
import com.torres.tienda.service.ProductService;

// API de solo lectura: solo hay @GetMapping, así que POST, PUT, PATCH o DELETE responden 405.
// Usa el mismo ProductService que la web: la lógica no se duplica
@RestController
@RequestMapping("/api/products")
public class ProductApiController {

    private final ProductService productService;

    public ProductApiController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products?categoryId=1&brandId=2&q=texto (filtros opcionales y combinables)
    @GetMapping
    public List<ProductDto> list(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId, @RequestParam(required = false) String q) {
        return productService.search(categoryId, brandId, q).stream().map(ProductDto::from).toList();
    }

    // Si no existe, ResourceNotFoundException -> ApiExceptionHandler responde 404 en JSON
    @GetMapping("/{id}")
    public ProductDto detail(@PathVariable Long id) {
        return ProductDto.from(productService.findById(id));
    }
}
