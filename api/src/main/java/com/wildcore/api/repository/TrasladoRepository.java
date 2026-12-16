package com.wildcore.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Traslado;

public interface TrasladoRepository extends JpaRepository<Traslado, Integer> {

    List<Traslado> findByPacienteIdPacienteOrderByFechaHoraDesc(Integer idPaciente);
}
