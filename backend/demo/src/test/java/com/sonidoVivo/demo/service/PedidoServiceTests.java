package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.DetallePedido;
import com.sonidoVivo.demo.model.Pedido;
import com.sonidoVivo.demo.model.Producto;
import com.sonidoVivo.demo.repository.PedidoRepository;
import com.sonidoVivo.demo.repository.ProductoRepository;
import com.sonidoVivo.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTests {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void crearPedidoUsaPrecioActualEnlazaDetalleYDescuentaStock() {
        Producto producto = producto("GA001", "Guitarra", 10000, 5);
        Pedido pedido = pedido("retiro", 2);
        when(productoRepository.findByCodigoForUpdate("GA001")).thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido creado = pedidoService.crearPedido(pedido);

        DetallePedido detalle = creado.getItems().get(0);
        assertEquals(3, producto.getStock());
        assertEquals(producto, detalle.getProducto());
        assertEquals("Guitarra", detalle.getNombreProducto());
        assertEquals(10000, detalle.getPrecioUnitario());
        assertEquals(20000, detalle.getSubtotal());
        assertEquals(20000, creado.getSubtotal());
        assertEquals(0, creado.getCostoDespacho());
        assertEquals(20000, creado.getTotalFinal());
        assertEquals("PENDIENTE", creado.getEstado());
        org.junit.jupiter.api.Assertions.assertTrue(creado.getNumeroOrden().matches("SV-[A-F0-9]{24}"));
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void crearPedidoNoAceptaUsuarioEnviadoPorClienteAnonimo() {
        Pedido pedido = pedido("retiro", 1);
        pedido.setUsuario(new com.sonidoVivo.demo.model.Usuario());
        Producto producto = producto("GA001", "Guitarra", 10000, 2);
        when(productoRepository.findByCodigoForUpdate("GA001")).thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido creado = pedidoService.crearPedido(pedido);

        assertEquals(null, creado.getUsuario());
    }

    @Test
    void crearPedidoRechazaStockInsuficienteSinGuardarLaOrden() {
        Producto producto = producto("GA001", "Guitarra", 10000, 1);
        when(productoRepository.findByCodigoForUpdate("GA001")).thenReturn(Optional.of(producto));

        assertThrows(IllegalArgumentException.class, () -> pedidoService.crearPedido(pedido("domicilio", 2)));
        assertEquals(1, producto.getStock());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void cancelarPedidoDevuelveStockUnaSolaVez() {
        Producto producto = producto("GA001", "Guitarra", 10000, 3);
        Pedido pedido = pedido("retiro", 2);
        pedido.setId(7L);
        pedido.setEstado("PENDIENTE");
        when(pedidoRepository.findById(7L)).thenReturn(Optional.of(pedido));
        when(productoRepository.findByCodigoForUpdate("GA001")).thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        pedidoService.cambiarEstado(7L, "CANCELADO");
        pedidoService.cambiarEstado(7L, "CANCELADO");

        assertEquals(5, producto.getStock());
        assertEquals("CANCELADO", pedido.getEstado());
    }

    private Pedido pedido(String despacho, int cantidad) {
        DetallePedido item = new DetallePedido();
        item.setCodigoProducto("GA001");
        item.setNombreProducto("Nombre enviado por el cliente");
        item.setPrecioUnitario(1);
        item.setCantidad(cantidad);
        item.setSubtotal(1);

        Pedido pedido = new Pedido();
        pedido.setNumeroOrden("SV-12345");
        pedido.setNombreCliente("Ana");
        pedido.setApellidosCliente("Pérez");
        pedido.setRutCliente("123456785");
        pedido.setCorreoCliente("ana@example.cl");
        pedido.setTelefonoCliente("912345678");
        pedido.setRegionEnvio("Metropolitana");
        pedido.setComunaEnvio("Providencia");
        pedido.setDireccionEnvio("Av. Providencia 123");
        pedido.setMetodoDespacho(despacho);
        pedido.setMedioPago("tarjeta");
        pedido.setItems(List.of(item));
        return pedido;
    }

    private Producto producto(String codigo, String nombre, int precio, int stock) {
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setPrecio(precio);
        producto.setStock(stock);
        return producto;
    }
}
