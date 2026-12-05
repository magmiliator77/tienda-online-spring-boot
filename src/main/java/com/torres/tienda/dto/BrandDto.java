package com.torres.tienda.dto;

import com.torres.tienda.model.Brand;

public record BrandDto(Long id, String name, String country) {

    public static BrandDto from(Brand brand) {
        return new BrandDto(brand.getId(), brand.getName(), brand.getCountry());
    }
}
