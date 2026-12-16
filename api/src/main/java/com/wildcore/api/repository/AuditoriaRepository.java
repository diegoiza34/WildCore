package com.wildcore.api.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Auditoria;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Integer> {

    List<Auditoria> findByTablaAfectadaOrderByFechaHoraDesc(String tablaAfectada);

    List<Auditoria> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime inicio, LocalDateTime fin);

    List<Auditoria> findAllByOrderByFechaHoraDesc();
}
