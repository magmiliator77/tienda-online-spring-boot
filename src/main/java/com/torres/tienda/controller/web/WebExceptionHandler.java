package com.torres.tienda.controller.web;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.torres.tienda.exception.BusinessException;
import com.torres.tienda.exception.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

// Gestión de errores de toda la web en un solo sitio: los controladores no necesitan try/catch
// y cada mensaje se escribe una sola vez, en la excepción que lo lanza
@ControllerAdvice(basePackages = "com.torres.tienda.controller.web")
public class WebExceptionHandler {

    // Algo que no existe (/products/editar/999) -> página 404 con el mensaje
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(ResourceNotFoundException exception, Model model) {
        model.addAttribute("errorMessage", exception.getMessage());
        return "error/404";
    }

    // Regla de negocio incumplida (sin stock, borrar una categoría con productos...):
    // se vuelve a la página anterior con el mensaje en rojo, en vez de un error 500
    @ExceptionHandler(BusinessException.class)
    public String businessError(BusinessException exception, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("error", exception.getMessage());
        String previousPage = request.getHeader("Referer");
        if (previousPage == null) {
            return "redirect:/";
        }
        return "redirect:" + previousPage;
    }
}
