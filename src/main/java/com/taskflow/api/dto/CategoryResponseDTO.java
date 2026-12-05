package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con la información de una categoría")
public record CategoryResponseDTO(

        @Schema(description = "Identificador único de la categoría", example = "1")
        Long id,

        @Schema(description = "Nombre único de la categoría", example = "Trabajo")
        String name,

        @Schema(description = "Descripción de la categoría",
                example = "Proyectos laborales y entregables")
        String description
) {
}
