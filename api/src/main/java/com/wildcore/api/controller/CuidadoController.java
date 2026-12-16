package com.wildcore.api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wildcore.api.entity.Cuidado;
import com.wildcore.api.service.CuidadoService;

@RestController
@RequestMapping("/api/cuidados")
@CrossOrigin(origins = "*")
public class CuidadoController {

    private final CuidadoService cuidadoService;

    public CuidadoController(CuidadoService cuidadoService) {
        this.cuidadoService = cuidadoService;
    }

    @GetMapping
    public ResponseEntity<List<Cuidado>> listarTodos(@RequestParam(required = false) Integer idPaciente) {
        List<Cuidado> lista = (idPaciente != null)
                ? cuidadoService.listarPorPaciente(idPaciente)
                : cuidadoService.listarTodos();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cuidado> obtenerPorId(@PathVariable Integer id) {
        return cuidadoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Cuidado cuidado) {
        try {
            Cuidado creado = cuidadoService.guardar(cuidado);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Cuidado cuidado) {
        try {
            return cuidadoService.actualizar(id, cuidado)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!cuidadoService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
