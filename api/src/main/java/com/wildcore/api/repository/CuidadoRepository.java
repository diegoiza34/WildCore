package com.wildcore.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Cuidado;

public interface CuidadoRepository extends JpaRepository<Cuidado, Integer> {

    List<Cuidado> findByPacienteIdPacienteOrderByFechaHoraDesc(Integer idPaciente);
}
