package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Objeto de transferencia de datos para la creación de una categoría")
public record CategoryRequestDTO(

        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        @Size(max = 50, message = "El nombre de la categoría no puede superar los 50 caracteres")
        @Schema(description = "Nombre único de la categoría", example = "Trabajo")
        String name,

        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        @Schema(description = "Detalle de la categoría", example = "Tareas relacionadas con el trabajo")
        String description
) {
}
