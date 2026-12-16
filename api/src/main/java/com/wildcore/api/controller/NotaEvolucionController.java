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

import com.wildcore.api.entity.NotaEvolucion;
import com.wildcore.api.service.NotaEvolucionService;

@RestController
@RequestMapping("/api/notas-evolucion")
@CrossOrigin(origins = "*")
public class NotaEvolucionController {

    private final NotaEvolucionService notaEvolucionService;

    public NotaEvolucionController(NotaEvolucionService notaEvolucionService) {
        this.notaEvolucionService = notaEvolucionService;
    }

    @GetMapping
    public ResponseEntity<List<NotaEvolucion>> listarTodos(@RequestParam(required = false) Integer idPaciente) {
        List<NotaEvolucion> lista = (idPaciente != null)
                ? notaEvolucionService.listarPorPaciente(idPaciente)
                : notaEvolucionService.listarTodos();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotaEvolucion> obtenerPorId(@PathVariable Integer id) {
        return notaEvolucionService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody NotaEvolucion nota) {
        try {
            NotaEvolucion creada = notaEvolucionService.guardar(nota);
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody NotaEvolucion nota) {
        try {
            return notaEvolucionService.actualizar(id, nota)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!notaEvolucionService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
