package com.wildcore.api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wildcore.api.entity.Insumo;
import com.wildcore.api.service.InsumoService;

@RestController
@RequestMapping("/api/insumos")
@CrossOrigin(origins = "*")
public class InsumoController {

    private final InsumoService insumoService;

    public InsumoController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }

    @GetMapping
    public ResponseEntity<List<Insumo>> listarTodos() {
        return ResponseEntity.ok(insumoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Insumo> obtenerPorId(@PathVariable Integer id) {
        return insumoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/bajo-stock")
    public ResponseEntity<List<Insumo>> listarBajoStock() {
        return ResponseEntity.ok(insumoService.listarBajoStock());
    }

    @GetMapping("/por-vencer")
    public ResponseEntity<List<Insumo>> listarPorVencer(@RequestParam(defaultValue = "30") int dias) {
        return ResponseEntity.ok(insumoService.listarPorVencer(dias));
    }

    @PostMapping
    public ResponseEntity<Insumo> crear(@RequestBody Insumo insumo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(insumoService.guardar(insumo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Insumo> actualizar(@PathVariable Integer id, @RequestBody Insumo insumo) {
        return insumoService.actualizar(id, insumo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/descontar")
    public ResponseEntity<?> descontarStock(@PathVariable Integer id, @RequestParam Double cantidad) {
        try {
            return ResponseEntity.ok(insumoService.descontarStock(id, cantidad));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!insumoService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
