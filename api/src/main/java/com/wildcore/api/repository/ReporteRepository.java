package com.wildcore.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Reporte;

public interface ReporteRepository extends JpaRepository<Reporte, Integer> {

    Optional<Reporte> findByCodigoSeguimiento(String codigoSeguimiento);

    boolean existsByCodigoSeguimiento(String codigoSeguimiento);

    List<Reporte> findByEstado(String estado);
}
