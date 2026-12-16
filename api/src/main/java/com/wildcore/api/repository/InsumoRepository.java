package com.wildcore.api.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Insumo;

public interface InsumoRepository extends JpaRepository<Insumo, Integer> {

    List<Insumo> findByFechaVencimientoBefore(LocalDate fecha);
}
