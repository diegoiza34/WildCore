package com.wildcore.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wildcore.api.entity.Tratamiento;

public interface TratamientoRepository extends JpaRepository<Tratamiento, Integer> {

    List<Tratamiento> findByPacienteIdPaciente(Integer idPaciente);
}
