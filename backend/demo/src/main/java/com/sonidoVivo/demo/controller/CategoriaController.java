package com.sonidoVivo.demo.controller;

import com.sonidoVivo.demo.model.Categoria;
import com.sonidoVivo.demo.service.CategoriaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private static final Logger log = LoggerFactory.getLogger(CategoriaController.class);

    private final CategoriaService categoriaService;

    // GET /api/categorias
    @GetMapping
    public ResponseEntity<List<Categoria>> obtenerTodas() {
        List<Categoria> categorias = categoriaService.obtenerTodas();
        log.info("[API] GET /api/categorias - {} categoría(s).", categorias.size());
        return ResponseEntity.ok(categorias);
    }

    // GET /api/categorias/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> obtenerPorId(@PathVariable Long id) {
        return categoriaService.obtenerPorId(id)
                .map(categoria -> {
                    log.info("[API] GET /api/categorias/{} - categoría encontrada.", id);
                    return ResponseEntity.ok(categoria);
                })
                .orElseGet(() -> {
                    log.warn("[API] GET /api/categorias/{} - categoría no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // POST /api/categorias
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<?> crearCategoria(@RequestBody Categoria categoria) {
        try {
            Categoria nueva = categoriaService.guardarCategoria(categoria);
            log.info("[API] POST /api/categorias - categoría '{}' creada (ID {}).",
                    nueva.getNombre(), nueva.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
        } catch (RuntimeException e) {
            log.warn("[API] POST /api/categorias - operación rechazada: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCategoria(@PathVariable Long id, @RequestBody Categoria categoria) {
        try {
            Categoria actualizada = categoriaService.actualizarCategoria(id, categoria);
            log.info("[API] PUT /api/categorias/{} - categoría actualizada.", id);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            log.warn("[API] PUT /api/categorias/{} - operación rechazada: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE /api/categorias/{id}
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarCategoria(@PathVariable Long id) {
        try {
            categoriaService.eliminarCategoria(id);
            log.info("[API] DELETE /api/categorias/{} - categoría eliminada.", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("[API] DELETE /api/categorias/{} - operación rechazada: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}