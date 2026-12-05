package com.torres.tienda.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.torres.tienda.dto.BrandDto;
import com.torres.tienda.service.BrandService;

@RestController
@RequestMapping("/api/brands")
public class BrandApiController {

    private final BrandService brandService;

    public BrandApiController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    public List<BrandDto> list() {
        return brandService.findAll().stream().map(BrandDto::from).toList();
    }
}
