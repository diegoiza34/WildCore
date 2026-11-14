package com.wildcore.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Paciente;

public interface PacienteRepository extends JpaRepository<Paciente, Integer> {
}
