package com.sonidoVivo.demo.controller;

import com.sonidoVivo.demo.model.Producto;
import com.sonidoVivo.demo.service.ProductoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private static final Logger log = LoggerFactory.getLogger(ProductoController.class);

    private final ProductoService productoService;

    // GET /api/productos (Soporta búsqueda por término opcional)
    @GetMapping
    public ResponseEntity<List<Producto>> obtenerTodos(@RequestParam(required = false) String busqueda) {
        List<Producto> productos;
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            productos = productoService.buscarPorTermino(busqueda);
        } else {
            productos = productoService.obtenerTodos();
        }
        log.info("[API] GET /api/productos - {} resultado(s).", productos.size());
        return ResponseEntity.ok(productos);
    }

    // GET /api/productos/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return productoService.obtenerPorId(id)
                .map(producto -> {
                    log.info("[API] GET /api/productos/{} - producto encontrado.", id);
                    return ResponseEntity.ok(producto);
                })
                .orElseGet(() -> {
                    log.warn("[API] GET /api/productos/{} - producto no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // GET /api/productos/codigo/{codigo} (Para DetalleProducto.jsx)
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<Producto> obtenerPorCodigo(@PathVariable String codigo) {
        return productoService.obtenerPorCodigo(codigo)
                .map(producto -> {
                    log.info("[API] GET /api/productos/codigo/{} - producto encontrado.", codigo);
                    return ResponseEntity.ok(producto);
                })
                .orElseGet(() -> {
                    log.warn("[API] GET /api/productos/codigo/{} - producto no encontrado.", codigo);
                    return ResponseEntity.notFound().build();
                });
    }

    // GET /api/productos/categoria/{categoriaId}
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<Producto>> obtenerPorCategoria(@PathVariable Long categoriaId) {
        List<Producto> productos = productoService.obtenerPorCategoria(categoriaId);
        log.info("[API] GET /api/productos/categoria/{} - {} resultado(s).", categoriaId, productos.size());
        return ResponseEntity.ok(productos);
    }

    // POST /api/productos
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<?> crearProducto(@RequestBody Producto producto) {
        try {
            Producto nuevo = productoService.guardarProducto(producto);
            log.info("[API] POST /api/productos - producto {} creado.", nuevo.getCodigo());
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            log.warn("[API] POST /api/productos - operación rechazada: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PUT /api/productos/{id}
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        try {
            Producto actualizado = productoService.actualizarProducto(id, producto);
            log.info("[API] PUT /api/productos/{} - producto actualizado.", id);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            log.warn("[API] PUT /api/productos/{} - operación rechazada: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE /api/productos/{id}
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        try {
            productoService.eliminarProducto(id);
            log.info("[API] DELETE /api/productos/{} - producto eliminado.", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("[API] DELETE /api/productos/{} - operación rechazada: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
