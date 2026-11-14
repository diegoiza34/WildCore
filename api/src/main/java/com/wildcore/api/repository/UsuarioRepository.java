package com.wildcore.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
}
