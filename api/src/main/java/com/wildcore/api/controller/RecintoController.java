package com.wildcore.api.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RestController;

import com.wildcore.api.entity.Recinto;
import com.wildcore.api.service.RecintoService;

@RestController
@RequestMapping("/api/recintos")
@CrossOrigin(origins = "*")
public class RecintoController {

    private final RecintoService recintoService;

    public RecintoController(RecintoService recintoService) {
        this.recintoService = recintoService;
    }

    @GetMapping
    public ResponseEntity<List<Recinto>> listarTodos() {
        return ResponseEntity.ok(recintoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recinto> obtenerPorId(@PathVariable Integer id) {
        return recintoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Recinto> crear(@RequestBody Recinto recinto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recintoService.guardar(recinto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recinto> actualizar(@PathVariable Integer id, @RequestBody Recinto recinto) {
        return recintoService.actualizar(id, recinto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!recintoService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
