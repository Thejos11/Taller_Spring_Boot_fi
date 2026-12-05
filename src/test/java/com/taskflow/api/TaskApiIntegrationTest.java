package com.taskflow.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthCheckIsPublicAndReturnsExpectedContract() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("TaskFlow API"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void statsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void statsReturnsAggregatedMetricsForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/v1/stats").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks").isNumber())
                .andExpect(jsonPath("$.completedTasks").isNumber())
                .andExpect(jsonPath("$.pendingTasks").isNumber())
                .andExpect(jsonPath("$.environment").value("Test"));
    }

    @Test
    void createTaskReturnsCreatedAndLocationHeader() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Preparar demo",
                                  "description": "Probar la API con datos reales"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Preparar demo"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void createTaskWithBlankTitleReturnsValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "Sin título"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Error de Validación"))
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void getUnknownTaskReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/999999").with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Recurso No Encontrado"));
    }

    @Test
    void taskSearchUsesSearchParameter() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Buscar por filtro",
                                  "description": "Tarea de prueba para búsqueda"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/tasks")
                        .param("search", "Buscar")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Buscar por filtro"));
    }

    @Test
    void corsPreflightAllowsConfiguredOriginAndCachesResponse() throws Exception {
        mockMvc.perform(options("/api/v1/tasks")
                        .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"));
    }
}
