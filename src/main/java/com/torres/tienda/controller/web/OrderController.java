package com.torres.tienda.controller.web;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.torres.tienda.dto.OrderForm;
import com.torres.tienda.model.AppUser;
import com.torres.tienda.model.Order;
import com.torres.tienda.model.OrderStatus;
import com.torres.tienda.service.OrderService;
import com.torres.tienda.service.ProductService;
import com.torres.tienda.service.UserService;

// Qué rol entra en cada ruta lo decide SecurityConfig.
// Que un CLIENTE solo vea y cancele SUS pedidos lo comprueba OrderService con OrderPolicy
@Controller
@RequestMapping("/pedidos")
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;

    public OrderController(OrderService orderService, ProductService productService, UserService userService) {
        this.orderService = orderService;
        this.productService = productService;
        this.userService = userService;
    }

    // Catálogo con un campo de cantidad por producto
    @GetMapping("/nuevo")
    public String newOrder(Model model) {
        model.addAttribute("products", productService.findAll());
        return "orders/new";
    }

    // Si falta stock o el pedido va vacío, salta una BusinessException y WebExceptionHandler
    // vuelve al formulario con el mensaje
    @PostMapping("/guardar")
    public String save(@ModelAttribute OrderForm orderForm, Principal principal,
            RedirectAttributes redirectAttributes) {
        Order order = orderService.create(currentUser(principal), orderForm.getQuantities());
        redirectAttributes.addFlashAttribute("success", "Pedido " + order.getId() + " realizado");
        return "redirect:/pedidos/" + order.getId();
    }

    @GetMapping("/mis")
    public String mine(Principal principal, Model model) {
        model.addAttribute("orders", orderService.findByUser(currentUser(principal)));
        return "orders/mine";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "orders/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("order", orderService.findForUser(id, currentUser(principal)));
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/detail";
    }

    @PostMapping("/{id}/estado")
    public String changeStatus(@PathVariable Long id, @RequestParam OrderStatus status,
            RedirectAttributes redirectAttributes) {
        orderService.changeStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Pedido " + id + " pasado a " + status.getLabel());
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/cancelar")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        orderService.cancel(id, currentUser(principal));
        redirectAttributes.addFlashAttribute("success", "Pedido " + id + " cancelado. Se ha devuelto el stock");
        return "redirect:/pedidos/" + id;
    }

    // El usuario que ha iniciado sesión (Principal solo trae su nombre)
    private AppUser currentUser(Principal principal) {
        return userService.findByUsername(principal.getName());
    }
}
