package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.Usuario;
import com.sonidoVivo.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTests {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void altaAdministrativaNormalizaRolYGuardaPasswordCodificada() {
        Usuario entrada = usuarioValido();
        entrada.setRol("vendedor");
        entrada.setEstado("activo");
        when(usuarioRepository.existsByCorreo("ana@example.cl")).thenReturn(false);
        when(usuarioRepository.existsByRut("123456785")).thenReturn(false);
        when(passwordEncoder.encode("clave123")).thenReturn("hash-bcrypt");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario creado = usuarioService.registrarUsuarioAdministrativo(entrada);

        assertEquals("ROLE_VENDEDOR", creado.getRol());
        assertEquals("ACTIVO", creado.getEstado());
        assertEquals("hash-bcrypt", creado.getPassword());
        verify(usuarioRepository).save(creado);
    }

    @Test
    void registroPublicoNoPermiteElegirUnRolPrivilegiado() {
        Usuario entrada = usuarioValido();
        entrada.setRol("ROLE_ADMINISTRADOR");
        entrada.setEstado("INACTIVO");
        when(usuarioRepository.existsByCorreo("ana@example.cl")).thenReturn(false);
        when(usuarioRepository.existsByRut("123456785")).thenReturn(false);
        when(passwordEncoder.encode("clave123")).thenReturn("hash-bcrypt");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario creado = usuarioService.registrarUsuario(entrada);

        assertEquals("ROLE_CLIENTE", creado.getRol());
        assertEquals("ACTIVO", creado.getEstado());
    }

    @Test
    void altaAdministrativaRechazaPasswordsCortas() {
        Usuario entrada = usuarioValido();
        entrada.setPassword("123");

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuarioAdministrativo(entrada));
    }

    @Test
    void registroRechazaCorreoInvalido() {
        Usuario entrada = usuarioValido();
        entrada.setCorreo("correo-invalido");

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(entrada));
    }

    private Usuario usuarioValido() {
        Usuario usuario = new Usuario();
        usuario.setRut("123456785");
        usuario.setNombre("Ana");
        usuario.setApellidos("Pérez");
        usuario.setCorreo("ana@example.cl");
        usuario.setPassword("clave123");
        return usuario;
    }
}
