package com.torres.tienda.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torres.tienda.exception.OperationNotAllowedException;
import com.torres.tienda.exception.ResourceNotFoundException;
import com.torres.tienda.model.Product;
import com.torres.tienda.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public List<Product> findAll() {
        return productRepository.findAllByOrderByNameAsc();
    }

    public Product findById(Long id) {
        return productRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto " + id + " no encontrado"));
    }

    // Productos de una categoría. Si la categoría no existe, salta el 404 de categoría
    public List<Product> findByCategory(Long categoryId) {
        categoryService.findById(categoryId);
        return productRepository.findByCategoryIdOrderByNameAsc(categoryId);
    }

    // Filtros opcionales (los que vengan a null no se aplican). La consulta a la base de datos
    // se hace con el filtro más concreto que haya y el resto se comprueba aquí
    public List<Product> search(Long categoryId, Long brandId, String text) {
        boolean hasText = text != null && !text.isBlank();
        List<Product> products;
        if (hasText) {
            products = productRepository.findByNameContainingIgnoreCaseOrderByNameAsc(text.trim());
        } else if (categoryId != null) {
            products = productRepository.findByCategoryIdOrderByNameAsc(categoryId);
        } else if (brandId != null) {
            products = productRepository.findByBrandIdOrderByNameAsc(brandId);
        } else {
            return findAll();
        }

        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            boolean categoryOk = categoryId == null || product.getCategory().getId().equals(categoryId);
            boolean brandOk = brandId == null || product.getBrand().getId().equals(brandId);
            if (categoryOk && brandOk) {
                result.add(product);
            }
        }
        return result;
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    // Un producto que ya está en algún pedido no se borra: el pedido se quedaría sin su línea
    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        if (!product.getOrderItems().isEmpty()) {
            throw new OperationNotAllowedException("No se puede eliminar el producto \"" + product.getName()
                    + "\" porque aparece en algún pedido");
        }
        productRepository.delete(product);
    }
}
