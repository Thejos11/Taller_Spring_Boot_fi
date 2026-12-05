package com.taskflow.api.service;

import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.LoginResponseDTO;
import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.dto.UserResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    private static final Role DEFAULT_ROLE = Role.USER;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un nuevo usuario. La contraseña se almacena cifrada con BCrypt.
     * El rol público siempre es USER; los administradores se crean por bootstrap
     * o por un proceso interno, nunca desde el registro público.
     */
    @Transactional
    public UserResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException(
                    "El nombre de usuario ya está registrado: " + request.username());
        }

        User user = new User(
                request.username(),
                passwordEncoder.encode(request.password()),
                DEFAULT_ROLE);

        try {
            User savedUser = userRepository.save(user);
            return UserResponseDTO.fromEntity(savedUser);
        } catch (DataIntegrityViolationException ex) {
            // Protege contra dos registros simultáneos con el mismo username.
            throw new DuplicateResourceException(
                    "El nombre de usuario ya está registrado: " + request.username());
        }
    }

    /**
     * Pasos 2, 3 y 4 del flujo de emisión del pase VIP.
     */
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        // Paso 2: Spring Security verifica las credenciales contra la base de datos.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(), request.password()));

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + authentication.getName()));

        // Paso 3: se ensambla y firma el JWT con la clave secreta del servidor.
        String token = jwtService.generateToken(user);

        Instant expiresAt = jwtService.extractExpiration(token);

        // Paso 4: se entrega el token al cliente en la respuesta 200 OK.
        return new LoginResponseDTO(
                token,
                "Bearer",
                user.getUsername(),
                user.getRole(),
                expiresAt,
                jwtService.getExpirationSeconds());
    }
}
