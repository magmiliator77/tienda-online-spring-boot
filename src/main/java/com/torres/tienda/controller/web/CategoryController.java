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

import com.torres.tienda.model.Category;
import com.torres.tienda.service.CategoryService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories/list";
    }

    @GetMapping("/nuevo")
    public String create(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    // Si el id no existe, findById lanza ResourceNotFoundException y sale la página 404
    @GetMapping("/editar/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        return "categories/form";
    }

    // Sirve para crear (id vacío) y para editar (id en un campo oculto)
    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("category") Category category, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (categoryService.isNameTaken(category.getName(), category.getId())) {
            result.rejectValue("name", "duplicate", "Ya existe una categoría con ese nombre");
        }
        if (result.hasErrors()) {
            return "categories/form";
        }
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("success", "Categoría \"" + category.getName() + "\" guardada");
        return "redirect:/categories";
    }

    // Borrar siempre con POST: un GET lo podría lanzar un enlace o un buscador sin querer
    @PostMapping("/eliminar/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Categoría eliminada");
        return "redirect:/categories";
    }
}
