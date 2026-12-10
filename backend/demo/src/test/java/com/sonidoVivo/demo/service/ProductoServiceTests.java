package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.Categoria;
import com.sonidoVivo.demo.model.Producto;
import com.sonidoVivo.demo.repository.CategoriaRepository;
import com.sonidoVivo.demo.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTests {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void guardarProductoNormalizaCodigoYVerificaCategoria() {
        Producto producto = producto("ga001", 129990, 5);
        when(categoriaRepository.existsById(3L)).thenReturn(true);
        when(productoRepository.existsByCodigo("GA001")).thenReturn(false);
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Producto guardado = productoService.guardarProducto(producto);

        assertEquals("GA001", guardado.getCodigo());
        verify(productoRepository).save(producto);
    }

    @Test
    void guardarProductoRechazaPrecioNoPositivo() {
        Producto producto = producto("GA001", 0, 5);

        assertThrows(IllegalArgumentException.class, () -> productoService.guardarProducto(producto));

        verify(productoRepository, never()).save(any(Producto.class));
    }

    private Producto producto(String codigo, int precio, int stock) {
        Categoria categoria = new Categoria();
        categoria.setId(3L);
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre("Guitarra");
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setStockCritico(1);
        producto.setCategoria(categoria);
        return producto;
    }
}
