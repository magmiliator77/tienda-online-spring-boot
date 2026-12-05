package com.torres.tienda.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.torres.tienda.model.Product;
import com.torres.tienda.service.BrandService;
import com.torres.tienda.service.CategoryService;
import com.torres.tienda.service.ProductService;
import com.torres.tienda.service.TagService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final TagService tagService;

    public ProductController(ProductService productService, CategoryService categoryService,
            BrandService brandService, TagService tagService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.tagService = tagService;
    }

    // GET /products?categoryId=2&q=café  (los dos parámetros son opcionales)
    @GetMapping
    public String list(@RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", productService.search(categoryId, null, q));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("q", q);
        return "products/list";
    }

    @GetMapping("/nuevo")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        addFormOptions(model);
        return "products/form";
    }

    @GetMapping("/editar/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        addFormOptions(model);
        return "products/form";
    }

    // Los <select> y las casillas mandan ids ("3"); Spring Data los convierte solo en la Category,
    // la Brand y las Tag correspondientes (DomainClassConverter), y un id vacío se queda en null
    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("product") Product product, BindingResult result, Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormOptions(model);
            return "products/form";
        }
        productService.save(product);
        redirectAttributes.addFlashAttribute("success", "Producto \"" + product.getName() + "\" guardado");
        return "redirect:/products";
    }

    @PostMapping("/eliminar/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Producto eliminado");
        return "redirect:/products";
    }

    // Opciones de los desplegables y casillas del formulario (se usan al mostrarlo y al volver con errores)
    private void addFormOptions(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("tags", tagService.findAll());
    }
}
