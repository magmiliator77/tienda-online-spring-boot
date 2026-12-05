package com.torres.tienda.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torres.tienda.exception.ResourceInUseException;
import com.torres.tienda.exception.ResourceNotFoundException;
import com.torres.tienda.model.Brand;
import com.torres.tienda.repository.BrandRepository;
import com.torres.tienda.repository.ProductRepository;

@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    public BrandService(BrandRepository brandRepository, ProductRepository productRepository) {
        this.brandRepository = brandRepository;
        this.productRepository = productRepository;
    }

    public List<Brand> findAll() {
        return brandRepository.findAllByOrderByNameAsc();
    }

    public Brand findById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marca " + id + " no encontrada"));
    }

    public boolean isNameTaken(String name, Long id) {
        if (name == null || name.isBlank()) {
            return false;
        }
        if (id == null) {
            return brandRepository.existsByNameIgnoreCase(name);
        }
        return brandRepository.existsByNameIgnoreCaseAndIdNot(name, id);
    }

    public Brand save(Brand brand) {
        return brandRepository.save(brand);
    }

    @Transactional
    public void delete(Long id) {
        Brand brand = findById(id);
        if (productRepository.existsByBrandId(id)) {
            throw new ResourceInUseException("la marca \"" + brand.getName() + "\"");
        }
        brandRepository.delete(brand);
    }
}
