package com.wildcore.api.service;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.wildcore.api.entity.Especie;
import com.wildcore.api.repository.EspecieRepository;

@Service
public class EspecieService {

    // Aquí "inyectamos" el repositorio que acabas de crear para poder usarlo
    @Autowired
    private EspecieRepository especieRepository;

    // Regla 1: Buscar todas las especies registradas
    public List<Especie> buscarTodas() {
        return especieRepository.findAll();
    }

    // Regla 2: Guardar una nueva especie
    public Especie guardarEspecie(Especie especie) {
        // Aquí en el futuro podríamos validar que el nombre no esté vacío antes de guardar
        return especieRepository.save(especie);
    }
}