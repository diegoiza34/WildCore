package com.wildcore.api.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class WildCoreUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public WildCoreUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));
        return new WildCoreUserDetails(usuario);
    }
}
