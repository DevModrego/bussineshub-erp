package com.bussineshub.erp.controller;

import com.bussineshub.erp.dto.AuthResponse;
import com.bussineshub.erp.dto.LoginRequest;
import com.bussineshub.erp.dto.RegisterRequest;
import com.bussineshub.erp.dto.UserDTO;
import com.bussineshub.erp.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

/**
 * Controller para autenticación y registro de usuarios
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Autenticación", description = "Endpoints para login, registro y gestión de sesión")
public class AuthController {

    private final AuthService authService;

    /**
     * Endpoint para registrar un nuevo usuario
     * POST /api/auth/register
     */
    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario", description = "Crea una cuenta de usuario nueva en el sistema")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Intentando registrar usuario: {}", request.getUsername());
        AuthResponse response = authService.register(request);
        log.info("Usuario registrado exitosamente: {}", request.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint para iniciar sesión
     * POST /api/auth/login
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica al usuario y devuelve un token JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Intentando login para usuario: {}", request.getUsername());
        AuthResponse response = authService.login(request);
        log.info("Login exitoso para usuario: {}", request.getUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para obtener información del usuario actual
     * GET /api/auth/me
     */
    @GetMapping("/me")
    @Operation(
            summary = "Obtener usuario actual",
            description = "Devuelve la información del usuario autenticado",
            security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<UserDTO> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            log.error("No hay autenticación en el contexto");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = authentication.getName();
        log.info("Obteniendo información del usuario: {}", username);

        try {
            UserDTO user = authService.getCurrentUser(username);
            return ResponseEntity.ok(user);
        } catch (UsernameNotFoundException e) {
            log.error("Usuario no encontrado: {}", username);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint de prueba para verificar que la API está funcionando
     * GET /api/auth/test
     */
    @GetMapping("/test")
    @Operation(summary = "Test público", description = "Endpoint público para verificar que la API funciona")
    public ResponseEntity<String> test() {
        log.info("Test endpoint llamado");
        return ResponseEntity.ok("API funcionando correctamente ✓");
    }
}