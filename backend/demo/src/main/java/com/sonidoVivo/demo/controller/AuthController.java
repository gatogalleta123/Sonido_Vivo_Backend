package com.sonidoVivo.demo.controller;

import com.sonidoVivo.demo.dto.AuthResponse;
import com.sonidoVivo.demo.dto.AuthUserResponse;
import com.sonidoVivo.demo.dto.LoginRequest;
import com.sonidoVivo.demo.model.Usuario;
import com.sonidoVivo.demo.service.JwtService;
import com.sonidoVivo.demo.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getCorreo() == null || request.getPassword() == null) {
            log.warn("[API] POST /auth/login - solicitud incompleta.");
            return ResponseEntity.badRequest().body("Correo y contraseña son obligatorios");
        }

        Usuario usuario = usuarioService.obtenerPorCorreo(request.getCorreo().trim())
            .orElse(null);

        if (usuario == null || !passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            log.warn("[API] POST /auth/login - credenciales rechazadas.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales inválidas");
        }

        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstado())) {
            log.warn("[API] POST /auth/login - acceso rechazado para cuenta inactiva (ID {}).", usuario.getId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Cuenta deshabilitada");
        }

        log.info("[API] POST /auth/login - autenticación correcta (usuario ID {}, rol {}).",
                usuario.getId(), usuario.getRol());
        return ResponseEntity.ok(AuthResponse.builder()
            .token(jwtService.generarToken(usuario))
            .tipo("Bearer")
            .rut(usuario.getRut())
            .nombre(usuario.getNombre())
            .apellidos(usuario.getApellidos())
            .correo(usuario.getCorreo())
            .rol(rolAcceso(usuario.getRol()))
            .rolOriginal(usuario.getRol())
            .build());
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> me(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return usuarioService.obtenerPorCorreo(authentication.getName())
            .filter(usuario -> "ACTIVO".equalsIgnoreCase(usuario.getEstado()))
            .map(usuario -> ResponseEntity.ok(resumenUsuario(usuario)))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    private AuthUserResponse resumenUsuario(Usuario usuario) {
        return AuthUserResponse.builder()
            .rut(usuario.getRut())
            .nombre(usuario.getNombre())
            .apellidos(usuario.getApellidos())
            .correo(usuario.getCorreo())
            .rol(rolAcceso(usuario.getRol()))
            .rolOriginal(usuario.getRol())
            .build();
    }

    private String rolAcceso(String rol) {
        return "ROLE_ADMINISTRADOR".equalsIgnoreCase(rol) || "ROLE_VENDEDOR".equalsIgnoreCase(rol)
            ? "ADMIN"
            : "USER";
    }
}
