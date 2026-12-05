package com.torres.tienda.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.torres.tienda.model.Brand;
import com.torres.tienda.service.BrandService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/brands")
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("brands", brandService.findAll());
        return "brands/list";
    }

    @GetMapping("/nuevo")
    public String create(Model model) {
        model.addAttribute("brand", new Brand());
        return "brands/form";
    }

    @GetMapping("/editar/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("brand", brandService.findById(id));
        return "brands/form";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("brand") Brand brand, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (brandService.isNameTaken(brand.getName(), brand.getId())) {
            result.rejectValue("name", "duplicate", "Ya existe una marca con ese nombre");
        }
        if (result.hasErrors()) {
            return "brands/form";
        }
        brandService.save(brand);
        redirectAttributes.addFlashAttribute("success", "Marca \"" + brand.getName() + "\" guardada");
        return "redirect:/brands";
    }

    @PostMapping("/eliminar/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        brandService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Marca eliminada");
        return "redirect:/brands";
    }
}
