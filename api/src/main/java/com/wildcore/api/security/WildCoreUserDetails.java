package com.wildcore.api.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.wildcore.api.entity.Usuario;

public class WildCoreUserDetails implements UserDetails {

    private final Integer idUsuario;
    private final String correo;
    private final String passwordHash;
    private final String nombres;
    private final String apellidos;
    private final String rol;
    private final boolean activo;

    public WildCoreUserDetails(Usuario usuario) {
        this.idUsuario = usuario.getIdUsuario();
        this.correo = usuario.getCorreo();
        this.passwordHash = usuario.getPasswordHash();
        this.nombres = usuario.getNombres();
        this.apellidos = usuario.getApellidos();
        this.rol = normalizarRol(usuario.getRol() != null ? usuario.getRol().getNombre() : "");
        this.activo = Boolean.TRUE.equals(usuario.getActivo());
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getRol() {
        return rol;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (rol.isBlank()) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return activo;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }

    private static String normalizarRol(String nombreRol) {
        if (nombreRol == null) {
            return "";
        }
        String limpio = nombreRol.trim().toUpperCase();
        return limpio.startsWith("ROLE_") ? limpio.substring(5) : limpio;
    }
}
