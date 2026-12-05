package com.torres.tienda.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.torres.tienda.dto.CategoryDto;
import com.torres.tienda.dto.ProductDto;
import com.torres.tienda.service.CategoryService;
import com.torres.tienda.service.ProductService;

@RestController
@RequestMapping("/api/categories")
public class CategoryApiController {

    private final CategoryService categoryService;
    private final ProductService productService;

    public CategoryApiController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @GetMapping
    public List<CategoryDto> list() {
        return categoryService.findAll().stream().map(CategoryDto::from).toList();
    }

    @GetMapping("/{id}")
    public CategoryDto detail(@PathVariable Long id) {
        return CategoryDto.from(categoryService.findById(id));
    }

    // Si la categoría no existe da 404 (no una lista vacía)
    @GetMapping("/{id}/products")
    public List<ProductDto> products(@PathVariable Long id) {
        return productService.findByCategory(id).stream().map(ProductDto::from).toList();
    }
}
