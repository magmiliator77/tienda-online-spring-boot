package com.torres.tienda.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Datos del formulario de registro. No se usa AppUser directamente porque aquí la contraseña
// llega en texto plano (y se valida su longitud) y en AppUser se guarda ya cifrada
@Getter
@Setter
public class RegistrationForm {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario tiene que tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no es válido")
    @Size(max = 120, message = "El email no puede tener más de 120 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 72, message = "La contraseña tiene que tener entre 6 y 72 caracteres")
    private String password;
}
