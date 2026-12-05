package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para registrar un nuevo usuario")
public record RegisterRequestDTO(

        @NotBlank(message = "El usuario no puede estar vacío")
        @Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
        @Schema(description = "Nombre de usuario único", example = "maria")
        String username,

        @NotBlank(message = "La contraseña no puede estar vacía")
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
        @Schema(description = "Contraseña en texto plano; el servidor la cifra con BCrypt",
                example = "secreto123")
        String password
) {
}
