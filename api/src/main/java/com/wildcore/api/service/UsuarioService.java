package com.wildcore.api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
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
            if (datos.getPasswordHash() != null) existente.setPasswordHash(datos.getPasswordHash());
            if (datos.getActivo() != null) existente.setActivo(datos.getActivo());
            if (datos.getRol() != null) existente.setRol(datos.getRol());
            resolverRol(existente);
            return usuarioRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            return false;
        }
        usuarioRepository.deleteById(id);
        return true;
    }

    private void resolverRol(Usuario usuario) {
        if (usuario.getRol() != null && usuario.getRol().getIdRol() != null) {
            Rol rol = rolRepository.findById(usuario.getRol().getIdRol())
                    .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado"));
            usuario.setRol(rol);
        }
    }
}
