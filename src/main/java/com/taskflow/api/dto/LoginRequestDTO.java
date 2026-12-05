package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Credenciales enviadas por el cliente para iniciar sesión")
public record LoginRequestDTO(

        @NotBlank(message = "El usuario no puede estar vacío")
        @Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
        @Schema(description = "Nombre de usuario registrado", example = "jose")
        String username,

        @NotBlank(message = "La contraseña no puede estar vacía")
        @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
        @Schema(description = "Contraseña del usuario", example = "admin123")
        String password
) {
}
