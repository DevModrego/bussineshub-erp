package com.bussineshub.erp.security;

import com.bussineshub.erp.service.AuthService;
import com.bussineshub.erp.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que intercepta todas las peticiones para validar el token JWT
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final AuthService authService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String requestPath = request.getServletPath();
        final String requestURI = request.getRequestURI();
        log.info("========================================");
        log.info("JWT FILTER EJECUTANDOSE");
        log.info("Path: {}", requestPath);
        log.info("URI: {}", requestURI);
        log.info("========================================");

        // Obtener el header Authorization
        final String authHeader = request.getHeader("Authorization");
        log.info("Header Authorization: {}", authHeader != null ? ("Presente - " + authHeader.substring(0, Math.min(30, authHeader.length())) + "...") : "AUSENTE");

        final String jwt;
        final String username;

        // Si no hay token o no empieza con "Bearer ", continuar sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("No se encontro token JWT valido en la peticion");
            filterChain.doFilter(request, response);
            return;
        }

        // Extraer el token (quitar "Bearer ")
        jwt = authHeader.substring(7);
        log.info("Token JWT extraido (primeros 20 chars): {}...", jwt.substring(0, Math.min(20, jwt.length())));

        try {
            // Extraer username del token
            username = jwtService.extractUsername(jwt);
            log.info("Username extraido del token: '{}'", username);

            // Si hay username y no está autenticado aún
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                log.info("Cargando detalles del usuario: {}", username);

                // Cargar los detalles del usuario
                UserDetails userDetails = authService.loadUserByUsername(username);
                log.info("Usuario cargado: {}, Autoridades: {}", userDetails.getUsername(), userDetails.getAuthorities());

                // Validar el token
                if (jwtService.validateToken(jwt, userDetails)) {
                    log.info("Token valido para usuario: {}", username);

                    // Crear el token de autenticación
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Establecer la autenticación en el contexto de seguridad
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.info("AUTENTICACION ESTABLECIDA EXITOSAMENTE para: {}", username);
                } else {
                    log.warn("Token invalido para usuario: {}", username);
                }
            } else {
                if (username == null) {
                    log.error("Username es null despues de extraer del token");
                } else {
                    log.info("Usuario ya autenticado en el contexto: {}", username);
                }
            }
        } catch (Exception e) {
            log.error("Error procesando token JWT: {}", e.getMessage(), e);
        }

        log.info("======== Continuando con la cadena de filtros ========");
        // Continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }
}