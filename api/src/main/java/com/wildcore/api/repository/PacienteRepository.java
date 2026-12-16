package com.wildcore.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Paciente;

public interface PacienteRepository extends JpaRepository<Paciente, Integer> {

    Optional<Paciente> findByCodigoHistoria(String codigoHistoria);

    boolean existsByCodigoHistoria(String codigoHistoria);

    List<Paciente> findByEstado(String estado);
}
