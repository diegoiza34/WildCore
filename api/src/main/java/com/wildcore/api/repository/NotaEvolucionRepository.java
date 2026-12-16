package com.wildcore.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.NotaEvolucion;

public interface NotaEvolucionRepository extends JpaRepository<NotaEvolucion, Integer> {

    List<NotaEvolucion> findByPacienteIdPacienteOrderByFechaHoraDesc(Integer idPaciente);
}
