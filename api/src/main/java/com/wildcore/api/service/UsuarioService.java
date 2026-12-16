package com.wildcore.api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Rol;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.RolRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    @Transactional
    public Usuario guardar(Usuario usuario) {
        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }
        if (usuario.getFechaRegistro() == null) {
            usuario.setFechaRegistro(LocalDate.now());
        }
        if (usuario.getPasswordHash() != null && !usuario.getPasswordHash().isBlank()) {
            usuario.setPasswordHash(cifrarSiEsNecesario(usuario.getPasswordHash()));
        }
        resolverRol(usuario);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Optional<Usuario> actualizar(Integer id, Usuario datos) {
        return usuarioRepository.findById(id).map(existente -> {
            if (datos.getCedula() != null) existente.setCedula(datos.getCedula());
            if (datos.getNombres() != null) existente.setNombres(datos.getNombres());
            if (datos.getApellidos() != null) existente.setApellidos(datos.getApellidos());
            if (datos.getCorreo() != null) existente.setCorreo(datos.getCorreo());
            if (datos.getTelefono() != null) existente.setTelefono(datos.getTelefono());
            if (datos.getPasswordHash() != null && !datos.getPasswordHash().isBlank()) {
                existente.setPasswordHash(cifrarSiEsNecesario(datos.getPasswordHash()));
            }
            if (datos.getActivo() != null) existente.setActivo(datos.getActivo());
            if (datos.getRol() != null) existente.setRol(datos.getRol());
            resolverRol(existente);
            return usuarioRepository.save(existente);
        });
    }

    @Transactional
    public boolean eliminar(Integer id) {
        return usuarioRepository.findById(id).map(usuario -> {
            usuario.setActivo(false);
            usuarioRepository.save(usuario);
            return true;
        }).orElse(false);
    }

    private String cifrarSiEsNecesario(String password) {
        if (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$")) {
            return password;
        }
        return passwordEncoder.encode(password);
    }

    private void resolverRol(Usuario usuario) {
        if (usuario.getRol() != null && usuario.getRol().getIdRol() != null) {
            Rol rol = rolRepository.findById(usuario.getRol().getIdRol())
                    .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));
            usuario.setRol(rol);
        }
    }
}
