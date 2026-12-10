package com.sonidoVivo.demo.controller;

import com.sonidoVivo.demo.model.Usuario;
import com.sonidoVivo.demo.service.UsuarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    private final UsuarioService usuarioService;

    // GET /api/usuarios
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public ResponseEntity<List<Usuario>> obtenerTodos() {
        List<Usuario> usuarios = usuarioService.obtenerTodos();
        log.info("[API] GET /api/usuarios - {} usuario(s).", usuarios.size());
        return ResponseEntity.ok(usuarios);
    }

    // GET /api/usuarios/{id}
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        return usuarioService.obtenerPorId(id)
                .map(usuario -> {
                    log.info("[API] GET /api/usuarios/{} - usuario encontrado.", id);
                    return ResponseEntity.ok(usuario);
                })
                .orElseGet(() -> {
                    log.warn("[API] GET /api/usuarios/{} - usuario no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // POST /api/usuarios (Registro público)
    @PostMapping
    public ResponseEntity<?> registrarUsuario(@RequestBody Usuario usuario) {
        try {
            Usuario nuevo = usuarioService.registrarUsuario(usuario);
            log.info("[API] POST /api/usuarios - nuevo cliente registrado (ID {}).", nuevo.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (IllegalArgumentException e) {
            log.warn("[API] POST /api/usuarios - registro rechazado por datos inválidos o duplicados.");
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/admin")
    public ResponseEntity<?> crearUsuarioAdministrativo(
            @RequestBody Usuario usuario,
            Authentication authentication) {
        if (esVendedor(authentication) && solicitaRolAdministrador(usuario.getRol())) {
            log.warn("[API] POST /api/usuarios/admin - intento de crear administrador rechazado para vendedor.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Un vendedor no puede crear administradores.");
        }

        try {
            Usuario nuevo = usuarioService.registrarUsuarioAdministrativo(usuario);
            log.info("[API] POST /api/usuarios/admin - usuario administrativo creado (ID {}, rol {}).",
                    nuevo.getId(), nuevo.getRol());
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (IllegalArgumentException e) {
            log.warn("[API] POST /api/usuarios/admin - operación rechazada por datos inválidos.");
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PUT /api/usuarios/{id}
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(
            @PathVariable Long id,
            @RequestBody Usuario usuarioActualizado,
            Authentication authentication) {
        if (esVendedor(authentication)) {
            Usuario usuarioActual = usuarioService.obtenerPorId(id).orElse(null);
            boolean modificaRolAdmin = solicitaRolAdministrador(usuarioActualizado.getRol());
            if (modificaRolAdmin || (usuarioActual != null
                    && "ROLE_ADMINISTRADOR".equalsIgnoreCase(usuarioActual.getRol()))) {
                log.warn("[API] PUT /api/usuarios/{} - modificación de cuenta administrativa rechazada.", id);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Un vendedor no puede administrar cuentas de administrador.");
            }
        }

        try {
            Usuario actualizado = usuarioService.actualizarUsuario(id, usuarioActualizado);
            log.info("[API] PUT /api/usuarios/{} - usuario actualizado.", id);
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException e) {
            log.warn("[API] PUT /api/usuarios/{} - actualización rechazada por datos inválidos o duplicados.", id);
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (NoSuchElementException e) {
            log.warn("[API] PUT /api/usuarios/{} - usuario no encontrado.", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // DELETE /api/usuarios/{id}
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        try {
            usuarioService.eliminarUsuario(id);
            log.info("[API] DELETE /api/usuarios/{} - usuario eliminado.", id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            log.warn("[API] DELETE /api/usuarios/{} - usuario no encontrado.", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    private boolean esVendedor(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_VENDEDOR".equals(authority.getAuthority()));
    }

    private boolean solicitaRolAdministrador(String rol) {
        if (rol == null) return false;
        String normalizado = rol.trim().toUpperCase();
        if (!normalizado.startsWith("ROLE_")) {
            normalizado = "ROLE_" + normalizado;
        }
        return "ROLE_ADMINISTRADOR".equals(normalizado);
    }
}
