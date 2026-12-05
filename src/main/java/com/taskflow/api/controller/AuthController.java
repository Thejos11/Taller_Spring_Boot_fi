package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.LoginResponseDTO;
import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.dto.UserResponseDTO;
import com.taskflow.api.service.AuthService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/auth", "/api/auth"})
@Tag(name = "Autenticación", description = "Emisión del pase VIP (JWT) para los clientes de TaskFlow")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(
            summary = "Registrar un nuevo usuario",
            description = "Crea la cuenta con la contraseña cifrada mediante BCrypt. El rol asignado es USER.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente",
                    content = @Content(schema = @Schema(implementation = UserResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "El nombre de usuario ya existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        UserResponseDTO createdUser = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @Operation(
            summary = "Iniciar sesión y emitir un JWT",
            description = "Valida las credenciales contra la base de datos y devuelve un JWT firmado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credenciales válidas: JWT emitido",
                    content = @Content(schema = @Schema(implementation = LoginResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Variante para clientes que envían las credenciales como formulario
     * (application/x-www-form-urlencoded o multipart/form-data) en lugar de JSON.
     */
    @Hidden
    @PostMapping(
            value = "/login",
            consumes = {
                    MediaType.APPLICATION_FORM_URLENCODED_VALUE,
                    MediaType.MULTIPART_FORM_DATA_VALUE
            })
    public ResponseEntity<LoginResponseDTO> loginForm(
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String password) {
        return ResponseEntity.ok(authService.login(new LoginRequestDTO(username, password)));
    }
}
