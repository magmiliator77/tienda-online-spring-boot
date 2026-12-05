package com.torres.tienda.controller.web;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.torres.tienda.model.AppUser;
import com.torres.tienda.service.UserService;

// Todo /admin/** es solo para ADMIN (SecurityConfig)
@Controller
@RequestMapping("/admin/usuarios")
public class UserAdminController {

    private final UserService userService;

    public UserAdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    @GetMapping("/editar/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        model.addAttribute("roles", userService.findAllRoles());
        return "admin/users/form";
    }

    // roleIds no llega si no se marca ninguna casilla (por eso required = false); el servicio lo rechaza
    @PostMapping("/guardar")
    public String saveRoles(@RequestParam Long id, @RequestParam(required = false) List<Long> roleIds,
            Principal principal, RedirectAttributes redirectAttributes) {
        userService.updateRoles(id, roleIds, currentUser(principal));
        redirectAttributes.addFlashAttribute("success", "Roles guardados");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/activar")
    public String toggleEnabled(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        AppUser user = userService.toggleEnabled(id, currentUser(principal));
        String state = "desactivada";
        if (user.isEnabled()) {
            state = "activada";
        }
        redirectAttributes.addFlashAttribute("success", "Cuenta de " + user.getUsername() + " " + state);
        return "redirect:/admin/usuarios";
    }

    private AppUser currentUser(Principal principal) {
        return userService.findByUsername(principal.getName());
    }
}
