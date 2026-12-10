package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.Producto;
import com.sonidoVivo.demo.repository.CategoriaRepository;
import com.sonidoVivo.demo.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> obtenerPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Optional<Producto> obtenerPorCodigo(String codigo) {
        return productoRepository.findByCodigo(codigo);
    }

    public List<Producto> obtenerPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }

    public List<Producto> buscarPorTermino(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return productoRepository.findAll();
        }
        return productoRepository.findByNombreContainingIgnoreCaseOrMarcaContainingIgnoreCase(termino, termino);
    }

    @Transactional
    public Producto guardarProducto(Producto producto) {
        validarProducto(producto);
        producto.setCodigo(producto.getCodigo().trim().toUpperCase());
        if (producto.getId() == null && productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un producto registrado con el código: " + producto.getCodigo());
        }
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizarProducto(Long id, Producto det) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

        validarProducto(det);
        String codigo = det.getCodigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new IllegalArgumentException("Ya existe un producto registrado con el código: " + codigo);
        }
        p.setCodigo(codigo);
        p.setNombre(det.getNombre());
        p.setMarca(det.getMarca());
        p.setModelo(det.getModelo());
        p.setPrecio(det.getPrecio());
        p.setStock(det.getStock());
        p.setStockCritico(det.getStockCritico());
        p.setDescripcion(det.getDescripcion());
        p.setImagen(det.getImagen());
        if (det.getCategoria() != null) {
            p.setCategoria(det.getCategoria());
        }

        return productoRepository.save(p);
    }

    private void validarProducto(Producto producto) {
        if (producto.getCodigo() == null || producto.getCodigo().isBlank()
                || producto.getCodigo().trim().length() > 20
                || producto.getNombre() == null || producto.getNombre().isBlank()
                || producto.getNombre().trim().length() > 150
                || producto.getPrecio() == null || producto.getPrecio() <= 0
                || producto.getStock() == null || producto.getStock() < 0
                || producto.getStockCritico() == null || producto.getStockCritico() < 0
                || producto.getCategoria() == null || producto.getCategoria().getId() == null
                || !categoriaRepository.existsById(producto.getCategoria().getId())) {
            throw new IllegalArgumentException(
                    "Código, nombre, categoría existente, precio positivo y stock válido son obligatorios.");
        }
    }

    @Transactional
    public void eliminarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado con ID: " + id);
        }
        productoRepository.deleteById(id);
    }
}
