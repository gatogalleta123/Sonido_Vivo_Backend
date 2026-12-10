package com.sonidoVivo.demo.controller;

import com.sonidoVivo.demo.model.Pedido;
import com.sonidoVivo.demo.service.PedidoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private static final Logger log = LoggerFactory.getLogger(PedidoController.class);

    private final PedidoService pedidoService;

    // GET /api/pedidos
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public ResponseEntity<List<Pedido>> obtenerTodos() {
        List<Pedido> pedidos = pedidoService.obtenerTodos();
        log.info("[API] GET /api/pedidos - {} pedido(s).", pedidos.size());
        return ResponseEntity.ok(pedidos);
    }

    // GET /api/pedidos/{id}
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> obtenerPorId(@PathVariable Long id) {
        return pedidoService.obtenerPorId(id)
                .map(pedido -> {
                    log.info("[API] GET /api/pedidos/{} - pedido encontrado.", id);
                    return ResponseEntity.ok(pedido);
                })
                .orElseGet(() -> {
                    log.warn("[API] GET /api/pedidos/{} - pedido no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // GET /api/pedidos/orden/{numeroOrden} (Para ConfirmacionCompra.jsx)
    @GetMapping("/orden/{numeroOrden}")
    public ResponseEntity<Pedido> obtenerPorNumeroOrden(
            @PathVariable String numeroOrden,
            Authentication authentication) {
        boolean personal = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMINISTRADOR".equals(authority.getAuthority())
                        || "ROLE_VENDEDOR".equals(authority.getAuthority()));
        if (!personal && !numeroOrden.matches("SV-[A-F0-9]{24}")) {
            return ResponseEntity.notFound().build();
        }
        return pedidoService.obtenerPorNumeroOrden(numeroOrden)
                .map(pedido -> {
                    log.info("[API] GET /api/pedidos/orden/{} - pedido encontrado.", numeroOrden);
                    return ResponseEntity.ok(pedido);
                })
                .orElseGet(() -> {
                    log.warn("[API] GET /api/pedidos/orden/{} - pedido no encontrado.", numeroOrden);
                    return ResponseEntity.notFound().build();
                });
    }

    // POST /api/pedidos (Procesar Checkout)
    @PostMapping
    public ResponseEntity<?> crearPedido(@RequestBody Pedido pedido, Authentication authentication) {
        try {
            Pedido nuevo = pedidoService.crearPedido(
                    pedido,
                    authentication == null ? null : authentication.getName());
            log.info("[API] POST /api/pedidos - pedido {} procesado por ${} ({} item(s)).",
                    nuevo.getNumeroOrden(), nuevo.getTotalFinal(), nuevo.getItems().size());
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            log.warn("[API] POST /api/pedidos - pedido rechazado: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PATCH /api/pedidos/{id}/estado (Actualizar estado: COMPLETADO, PENDIENTE,
    // CANCELADO)
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String nuevoEstado = payload.get("estado");
            Pedido actualizado = pedidoService.cambiarEstado(id, nuevoEstado);
            log.info("[API] PATCH /api/pedidos/{}/estado - nuevo estado: {}.", id, actualizado.getEstado());
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            log.warn("[API] PATCH /api/pedidos/{}/estado - operación rechazada: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
