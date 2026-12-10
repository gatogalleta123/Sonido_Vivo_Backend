package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.DetallePedido;
import com.sonidoVivo.demo.model.Pedido;
import com.sonidoVivo.demo.model.Producto;
import com.sonidoVivo.demo.repository.PedidoRepository;
import com.sonidoVivo.demo.repository.ProductoRepository;
import com.sonidoVivo.demo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public List<Pedido> obtenerTodos() {
        return pedidoRepository.findAll();
    }

    public Optional<Pedido> obtenerPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    public Optional<Pedido> obtenerPorNumeroOrden(String numeroOrden) {
        return pedidoRepository.findByNumeroOrden(numeroOrden);
    }

    public List<Pedido> obtenerPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Pedido crearPedido(Pedido pedido) {
        return crearPedido(pedido, null);
    }

    @Transactional
    public Pedido crearPedido(Pedido pedido, String correoUsuario) {
        validarDatosPedido(pedido);
        pedido.setNumeroOrden(generarNumeroOrden());
        pedido.setUsuario(correoUsuario == null
                ? null
                : usuarioRepository.findByCorreo(correoUsuario)
                        .orElseThrow(() -> new IllegalArgumentException("La cuenta asociada no existe.")));

        int subtotal = 0;
        for (DetallePedido item : pedido.getItems()) {
            if (item == null || item.getCantidad() == null || item.getCantidad() <= 0
                    || item.getCodigoProducto() == null || item.getCodigoProducto().isBlank()) {
                throw new IllegalArgumentException("Cada producto debe tener código y cantidad mayor a cero.");
            }

            Producto producto = productoRepository.findByCodigoForUpdate(item.getCodigoProducto().trim())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el producto con código: " + item.getCodigoProducto()));
            if (producto.getStock() < item.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para el producto: " + producto.getNombre());
            }

            int subtotalItem;
            try {
                subtotalItem = Math.multiplyExact(producto.getPrecio(), item.getCantidad());
                subtotal = Math.addExact(subtotal, subtotalItem);
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("El total del pedido excede el límite permitido.");
            }

            item.setPedido(pedido);
            item.setProducto(producto);
            item.setCodigoProducto(producto.getCodigo());
            item.setNombreProducto(producto.getNombre());
            item.setPrecioUnitario(producto.getPrecio());
            item.setSubtotal(subtotalItem);
            producto.setStock(producto.getStock() - item.getCantidad());
        }

        pedido.setSubtotal(subtotal);
        pedido.setCostoDespacho("retiro".equalsIgnoreCase(pedido.getMetodoDespacho()) ? 0 : 4990);
        try {
            pedido.setTotalFinal(Math.addExact(subtotal, pedido.getCostoDespacho()));
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("El total del pedido excede el límite permitido.");
        }
        pedido.setEstado("PENDIENTE");
        return pedidoRepository.save(pedido);
    }

    private String generarNumeroOrden() {
        return "SV-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 24).toUpperCase();
    }

    @Transactional
    public Pedido cambiarEstado(Long id, String nuevoEstado) {
        Pedido p = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con ID: " + id));
        String estado = nuevoEstado == null ? "" : nuevoEstado.trim().toUpperCase();
        if (!Set.of("PENDIENTE", "COMPLETADO", "CANCELADO").contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser PENDIENTE, COMPLETADO o CANCELADO.");
        }
        boolean estabaCancelado = "CANCELADO".equalsIgnoreCase(p.getEstado());
        boolean quedaCancelado = "CANCELADO".equals(estado);
        if (estabaCancelado != quedaCancelado && p.getItems() != null) {
            for (DetallePedido item : p.getItems()) {
                Producto producto = productoRepository.findByCodigoForUpdate(item.getCodigoProducto())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No existe el producto con código: " + item.getCodigoProducto()));
                if (quedaCancelado) {
                    try {
                        producto.setStock(Math.addExact(producto.getStock(), item.getCantidad()));
                    } catch (ArithmeticException e) {
                        throw new IllegalArgumentException("El stock del producto excede el límite permitido.");
                    }
                } else {
                    if (producto.getStock() < item.getCantidad()) {
                        throw new IllegalArgumentException(
                                "Stock insuficiente para reactivar el pedido: " + producto.getNombre());
                    }
                    producto.setStock(producto.getStock() - item.getCantidad());
                }
            }
        }
        p.setEstado(estado);
        return pedidoRepository.save(p);
    }

    private void validarDatosPedido(Pedido pedido) {
        if (pedido.getNombreCliente() == null || pedido.getNombreCliente().isBlank()
                || pedido.getApellidosCliente() == null || pedido.getApellidosCliente().isBlank()
                || pedido.getRutCliente() == null || pedido.getRutCliente().isBlank()
                || pedido.getCorreoCliente() == null || pedido.getCorreoCliente().isBlank()
                || pedido.getTelefonoCliente() == null || pedido.getTelefonoCliente().isBlank()
                || pedido.getRegionEnvio() == null || pedido.getRegionEnvio().isBlank()
                || pedido.getComunaEnvio() == null || pedido.getComunaEnvio().isBlank()
                || pedido.getDireccionEnvio() == null || pedido.getDireccionEnvio().isBlank()) {
            throw new IllegalArgumentException("Completa todos los datos obligatorios del cliente y despacho.");
        }
        if (pedido.getMetodoDespacho() == null || pedido.getMedioPago() == null
                || !Set.of("DOMICILIO", "RETIRO").contains(pedido.getMetodoDespacho().toUpperCase())
                || !Set.of("TARJETA", "TRANSFERENCIA").contains(pedido.getMedioPago().toUpperCase())) {
            throw new IllegalArgumentException("El método de despacho o medio de pago no es válido.");
        }
        if (pedido.getItems() == null || pedido.getItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe incluir al menos un producto.");
        }
    }
}
