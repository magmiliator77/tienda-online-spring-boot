package com.torres.tienda.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.torres.tienda.dto.RegistrationForm;
import com.torres.tienda.service.UserService;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
            BindingResult result, RedirectAttributes redirectAttributes) {
        // Usuario y email únicos: el error se pinta junto a su campo, igual que los de @Valid
        if (!result.hasFieldErrors("username") && userService.usernameExists(form.getUsername().trim())) {
            result.rejectValue("username", "duplicate", "Ese nombre de usuario ya existe");
        }
        if (!result.hasFieldErrors("email") && userService.emailExists(form.getEmail().trim())) {
            result.rejectValue("email", "duplicate", "Ya hay una cuenta con ese email");
        }
        if (result.hasErrors()) {
            return "registro";
        }

        userService.register(form);
        redirectAttributes.addFlashAttribute("success", "Cuenta creada. Ya puedes iniciar sesión");
        return "redirect:/login";
    }

    // SecurityConfig manda aquí (accessDeniedPage) cuando un usuario con sesión no tiene permiso.
    // Es @RequestMapping (cualquier método) porque si lo que se deniega es un POST, se reenvía como POST
    @RequestMapping("/acceso-denegado")
    public String accessDenied() {
        return "error/403";
    }
}
