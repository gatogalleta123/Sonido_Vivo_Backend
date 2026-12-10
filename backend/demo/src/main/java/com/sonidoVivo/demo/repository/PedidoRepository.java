package com.sonidoVivo.demo.repository;

import com.sonidoVivo.demo.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByNumeroOrden(String numeroOrden);

    List<Pedido> findByUsuarioId(Long usuarioId);

    List<Pedido> findByRutCliente(String rutCliente);

    List<Pedido> findByEstado(String estado);
}
