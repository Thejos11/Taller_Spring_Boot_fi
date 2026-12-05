package com.taskflow.api.dto;

import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Datos públicos del usuario registrado (sin contraseña)")
public record UserResponseDTO(

        @Schema(description = "Identificador del usuario", example = "1")
        Long id,

        @Schema(description = "Nombre de usuario", example = "juan")
        String username,

        @Schema(description = "Rol asignado", example = "USER",
                allowableValues = {"USER", "ADMIN"})
        Role role,

        @Schema(description = "Fecha de creación de la cuenta", example = "2026-12-03T19:00:00")
        LocalDateTime createdAt
) {
    public static UserResponseDTO fromEntity(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getCreatedAt());
    }
}
