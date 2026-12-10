package com.sonidoVivo.demo.controller;

import com.sonidoVivo.demo.model.MensajeContacto;
import com.sonidoVivo.demo.service.MensajeContactoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacto")
@RequiredArgsConstructor
public class MensajeContactoController {

    private static final Logger log = LoggerFactory.getLogger(MensajeContactoController.class);

    private final MensajeContactoService mensajeContactoService;

    // GET /api/contacto
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public ResponseEntity<List<MensajeContacto>> obtenerTodos() {
        List<MensajeContacto> mensajes = mensajeContactoService.obtenerTodos();
        log.info("[API] GET /api/contacto - {} mensaje(s).", mensajes.size());
        return ResponseEntity.ok(mensajes);
    }

    // POST /api/contacto (Enviar mensaje)
    @PostMapping
    public ResponseEntity<?> guardarMensaje(@RequestBody MensajeContacto mensaje) {
        try {
            MensajeContacto nuevo = mensajeContactoService.guardarMensaje(mensaje);
            log.info("[API] POST /api/contacto - mensaje guardado (ID {}).", nuevo.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (IllegalArgumentException e) {
            log.warn("[API] POST /api/contacto - mensaje rechazado por datos inválidos.");
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PATCH /api/contacto/{id}/leido
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/leido")
    public ResponseEntity<?> marcarComoLeido(@PathVariable Long id) {
        try {
            MensajeContacto actualizado = mensajeContactoService.marcarComoLeido(id);
            log.info("[API] PATCH /api/contacto/{}/leido - mensaje marcado como leído.", id);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            log.warn("[API] PATCH /api/contacto/{}/leido - operación rechazada.", id);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE /api/contacto/{id}
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarMensaje(@PathVariable Long id) {
        try {
            mensajeContactoService.eliminarMensaje(id);
            log.info("[API] DELETE /api/contacto/{} - mensaje eliminado.", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("[API] DELETE /api/contacto/{} - operación rechazada.", id);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
