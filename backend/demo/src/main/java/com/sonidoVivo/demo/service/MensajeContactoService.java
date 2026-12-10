package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.MensajeContacto;
import com.sonidoVivo.demo.repository.MensajeContactoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MensajeContactoService {

    private final MensajeContactoRepository mensajeContactoRepository;

    public List<MensajeContacto> obtenerTodos() {
        return mensajeContactoRepository.findAll();
    }

    public Optional<MensajeContacto> obtenerPorId(Long id) {
        return mensajeContactoRepository.findById(id);
    }

    @Transactional
    public MensajeContacto guardarMensaje(MensajeContacto mensaje) {
        if (mensaje.getNombre() == null || mensaje.getNombre().isBlank()
                || mensaje.getNombre().trim().length() > 100
                || mensaje.getCorreo() == null
                || !mensaje.getCorreo().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || mensaje.getCorreo().trim().length() > 150
                || mensaje.getAsunto() == null || mensaje.getAsunto().isBlank()
                || mensaje.getAsunto().trim().length() > 150
                || mensaje.getMensaje() == null || mensaje.getMensaje().isBlank()) {
            throw new IllegalArgumentException(
                    "Nombre, correo válido, asunto y mensaje son obligatorios y deben respetar sus límites.");
        }
        mensaje.setNombre(mensaje.getNombre().trim());
        mensaje.setCorreo(mensaje.getCorreo().trim().toLowerCase());
        mensaje.setAsunto(mensaje.getAsunto().trim());
        mensaje.setMensaje(mensaje.getMensaje().trim());
        return mensajeContactoRepository.save(mensaje);
    }

    @Transactional
    public MensajeContacto marcarComoLeido(Long id) {
        MensajeContacto msg = mensajeContactoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mensaje no encontrado con ID: " + id));
        msg.setLeido(true);
        return mensajeContactoRepository.save(msg);
    }

    @Transactional
    public void eliminarMensaje(Long id) {
        if (!mensajeContactoRepository.existsById(id)) {
            throw new RuntimeException("Mensaje no encontrado con ID: " + id);
        }
        mensajeContactoRepository.deleteById(id);
    }
}
