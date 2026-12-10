package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.MensajeContacto;
import com.sonidoVivo.demo.repository.MensajeContactoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MensajeContactoServiceTests {

    @Mock
    private MensajeContactoRepository mensajeContactoRepository;

    @InjectMocks
    private MensajeContactoService mensajeContactoService;

    @Test
    void noGuardaMensajeConCorreoInvalido() {
        MensajeContacto mensaje = new MensajeContacto();
        mensaje.setNombre("Ana Pérez");
        mensaje.setCorreo("correo-invalido");
        mensaje.setAsunto("Consulta");
        mensaje.setMensaje("Quiero conocer disponibilidad.");

        assertThrows(IllegalArgumentException.class,
                () -> mensajeContactoService.guardarMensaje(mensaje));

        verify(mensajeContactoRepository, never()).save(any(MensajeContacto.class));
    }
}
