package com.sonidoVivo.demo.service;

import com.sonidoVivo.demo.model.Usuario;
import com.sonidoVivo.demo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> obtenerPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    public Optional<Usuario> obtenerPorRut(String rut) {
        return usuarioRepository.findByRut(rut);
    }

    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {
        usuario.setRol("ROLE_CLIENTE");
        usuario.setEstado("ACTIVO");
        return guardarNuevoUsuario(usuario);
    }

    @Transactional
    public Usuario registrarUsuarioAdministrativo(Usuario usuario) {
        usuario.setRol(normalizarRol(usuario.getRol()));
        usuario.setEstado(normalizarEstado(usuario.getEstado()));
        return guardarNuevoUsuario(usuario);
    }

    private Usuario guardarNuevoUsuario(Usuario usuario) {
        validarDatosNuevoUsuario(usuario);
        usuario.setRut(usuario.getRut().trim());
        usuario.setCorreo(usuario.getCorreo().trim().toLowerCase());
        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException("El correo ya se encuentra registrado: " + usuario.getCorreo());
        }
        if (usuarioRepository.existsByRut(usuario.getRut())) {
            throw new IllegalArgumentException("El RUT ya se encuentra registrado: " + usuario.getRut());
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizarUsuario(Long id, Usuario usuarioActualizado) {
        if (usuarioActualizado.getNombre() == null || usuarioActualizado.getNombre().isBlank()
                || usuarioActualizado.getApellidos() == null || usuarioActualizado.getApellidos().isBlank()) {
            throw new IllegalArgumentException("El nombre y los apellidos son obligatorios.");
        }
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado con ID: " + id));

        if (usuarioActualizado.getCorreo() != null) {
            String correo = usuarioActualizado.getCorreo().trim().toLowerCase();
            if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || correo.length() > 150) {
                throw new IllegalArgumentException("Ingresa un correo válido (máximo 150 caracteres).");
            }
            if (usuarioRepository.existsByCorreoAndIdNot(correo, id)) {
                throw new IllegalArgumentException("El correo ya se encuentra registrado: " + correo);
            }
            usuario.setCorreo(correo);
        }

        usuario.setNombre(usuarioActualizado.getNombre());
        usuario.setApellidos(usuarioActualizado.getApellidos());
        usuario.setTelefono(usuarioActualizado.getTelefono());
        usuario.setRegion(usuarioActualizado.getRegion());
        usuario.setComuna(usuarioActualizado.getComuna());
        usuario.setDireccion(usuarioActualizado.getDireccion());

        if (usuarioActualizado.getRol() != null) {
            usuario.setRol(normalizarRol(usuarioActualizado.getRol()));
        }
        if (usuarioActualizado.getEstado() != null) {
            usuario.setEstado(normalizarEstado(usuarioActualizado.getEstado()));
        }

        return usuarioRepository.save(usuario);
    }

    private void validarDatosNuevoUsuario(Usuario usuario) {
        if (usuario.getRut() == null || usuario.getRut().isBlank()
                || usuario.getNombre() == null || usuario.getNombre().isBlank()
                || usuario.getNombre().trim().length() > 100
                || usuario.getApellidos() == null || usuario.getApellidos().isBlank()
                || usuario.getApellidos().trim().length() > 100
                || usuario.getCorreo() == null
                || !usuario.getCorreo().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || usuario.getCorreo().trim().length() > 150
                || usuario.getRut().trim().length() > 15) {
            throw new IllegalArgumentException("RUT, nombre, apellidos y correo son obligatorios.");
        }
        if (usuario.getPassword() == null || usuario.getPassword().length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
    }

    private String normalizarRol(String rol) {
        if (rol == null || rol.isBlank()) {
            throw new IllegalArgumentException("El rol es obligatorio.");
        }
        String normalizado = rol.trim().toUpperCase();
        if (!normalizado.startsWith("ROLE_")) {
            normalizado = "ROLE_" + normalizado;
        }
        if (!Set.of("ROLE_CLIENTE", "ROLE_VENDEDOR", "ROLE_ADMINISTRADOR").contains(normalizado)) {
            throw new IllegalArgumentException("El rol seleccionado no es válido.");
        }
        return normalizado;
    }

    private String normalizarEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        String normalizado = estado.trim().toUpperCase();
        if (!Set.of("ACTIVO", "INACTIVO").contains(normalizado)) {
            throw new IllegalArgumentException("El estado seleccionado no es válido.");
        }
        return normalizado;
    }

    @Transactional
    public void eliminarUsuario(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new NoSuchElementException("No se puede eliminar. Usuario no encontrado con ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}
