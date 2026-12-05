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

import com.torres.tienda.model.Tag;
import com.torres.tienda.service.TagService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    @GetMapping("/nuevo")
    public String create(Model model) {
        model.addAttribute("tag", new Tag());
        return "tags/form";
    }

    @GetMapping("/editar/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("tag", tagService.findById(id));
        return "tags/form";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("tag") Tag tag, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (tagService.isNameTaken(tag.getName(), tag.getId())) {
            result.rejectValue("name", "duplicate", "Ya existe una etiqueta con ese nombre");
        }
        if (result.hasErrors()) {
            return "tags/form";
        }
        tagService.save(tag);
        redirectAttributes.addFlashAttribute("success", "Etiqueta \"" + tag.getName() + "\" guardada");
        return "redirect:/tags";
    }

    @PostMapping("/eliminar/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tagService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Etiqueta eliminada");
        return "redirect:/tags";
    }
}
