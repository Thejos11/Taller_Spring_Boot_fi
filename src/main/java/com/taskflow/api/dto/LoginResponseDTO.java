package com.taskflow.api.dto;

import com.taskflow.api.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Pase VIP (JWT) emitido por el servidor tras validar las credenciales")
public record LoginResponseDTO(

        @Schema(description = "JSON Web Token firmado con la clave secreta del servidor")
        String token,

        @Schema(description = "Esquema de autenticación que debe usarse en la cabecera Authorization",
                example = "Bearer")
        String tokenType,

        @Schema(description = "Usuario autenticado", example = "jose")
        String username,

        @Schema(description = "Rol asignado al usuario", example = "ADMIN",
                allowableValues = {"USER", "ADMIN"})
        Role role,

        @Schema(description = "Fecha y hora exacta en la que expira el token (UTC)",
                example = "2026-12-03T20:00:00Z")
        Instant expiresAt,

        @Schema(description = "Vigencia del token en segundos", example = "3600")
        long expiresInSeconds
) {
}
