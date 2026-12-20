
package com.example.apitaller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para registrar un nuevo usuario.
 */
public record RegisterRequest(

        // Email del usuario
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe ser válido")
        String email,

        // Contraseña del usuario
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password,

        // Repetición de la contraseña
        @NotBlank(message = "Debes repetir la contraseña")
        String password2

) {
}
