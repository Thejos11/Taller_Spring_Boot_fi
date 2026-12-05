package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "Métricas agregadas de las tareas de TaskFlow")
@Data
@AllArgsConstructor
public class TaskStatsResponse {

    @Schema(description = "Cantidad total de tareas registradas", example = "12")
    private final int totalTasks;

    @Schema(description = "Cantidad de tareas completadas", example = "7")
    private final int completedTasks;

    @Schema(description = "Cantidad de tareas pendientes", example = "5")
    private final int pendingTasks;

    @Schema(description = "Entorno en el que se ejecuta la API", example = "Desarrollo Local (MySQL)")
    private String environment;

    @Schema(description = "Fecha y hora en la que se generaron las métricas", example = "2026-12-04T10:30:00")
    private final LocalDateTime generatedAt;

    public TaskStatsResponse(int total, int completed, int pending, String environment) {
        this.totalTasks = total;
        this.completedTasks = completed;
        this.pendingTasks = pending;
        this.environment = environment;
        this.generatedAt = LocalDateTime.now();
    }
}
