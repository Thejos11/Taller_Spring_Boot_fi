package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskStatsResponse;
import com.taskflow.api.service.TaskStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
@Tag(name = "Estadísticas", description = "Métricas agregadas de las tareas de TaskFlow")
public class StatsController {

    private final TaskStatsService taskStatsService;

    public StatsController(TaskStatsService taskStatsService) {
        this.taskStatsService = taskStatsService;
    }

    @Operation(
            summary = "Obtener estadísticas de tareas",
            description = "Devuelve el total de tareas, las completadas, las pendientes y el entorno actual.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estadísticas calculadas correctamente",
                    content = @Content(schema = @Schema(implementation = TaskStatsResponse.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping
    public ResponseEntity<TaskStatsResponse> getStats() {
        return ResponseEntity.ok(taskStatsService.calculateStats());
    }
}
