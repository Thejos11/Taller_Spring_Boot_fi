package com.taskflow.api.security;

import com.taskflow.api.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Devuelve respuestas 401 y 403 con el mismo contrato JSON de error de la API,
 * incluso cuando el fallo ocurre dentro de la cadena de filtros de Spring Security.
 */
@Component
public class RestSecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    public RestSecurityErrorHandler(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        writeError(response, request,
                HttpServletResponse.SC_UNAUTHORIZED,
                "No Autorizado",
                "Se requiere un token JWT válido para acceder a este recurso.");
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {

        writeError(response, request,
                HttpServletResponse.SC_FORBIDDEN,
                "Acceso Denegado",
                "No tienes permisos suficientes para acceder a este recurso.");
    }

    private void writeError(
            HttpServletResponse response,
            HttpServletRequest request,
            int status,
            String error,
            String message) throws IOException {

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ErrorResponseDTO body = new ErrorResponseDTO(
                status,
                error,
                message,
                request.getRequestURI());

        response.getWriter().write(jsonMapper.writeValueAsString(body));
    }
}
