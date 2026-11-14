package com.wildcore.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Especie;

public interface EspecieRepository extends JpaRepository<Especie, Integer> {
}
