package com.wildcore.api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wildcore.api.entity.Especie;
import com.wildcore.api.service.EspecieService;

// Le dice a Spring que esta clase responderá a internet con datos JSON
@RestController
// Esta será la URL de internet para acceder a este recepcionista
@RequestMapping("/api/especies")
public class EspecieController {

    @Autowired
    private EspecieService especieService;

    // GET: El frontend lo usa para pedir/leer información
    @GetMapping
    public List<Especie> listarEspecies() {
        return especieService.buscarTodas();
    }

    // POST: El frontend lo usa para enviar/crear nueva información
    @PostMapping
    public Especie crearEspecie(@RequestBody Especie especie) {
        return especieService.guardarEspecie(especie);
    }
}
