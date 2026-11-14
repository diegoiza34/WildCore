package com.wildcore.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Insumo;

public interface InsumoRepository extends JpaRepository<Insumo, Integer> {
}
