package com.wildcore.api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Insumo;
import com.wildcore.api.repository.InsumoRepository;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;

    public InsumoService(InsumoRepository insumoRepository) {
        this.insumoRepository = insumoRepository;
    }

    public List<Insumo> listarTodos() {
        return insumoRepository.findAll();
    }

    public Optional<Insumo> obtenerPorId(Integer id) {
        return insumoRepository.findById(id);
    }

    public List<Insumo> listarBajoStock() {
        return insumoRepository.findAll().stream()
                .filter(i -> i.getStockActual() != null && i.getStockMinimo() != null
                        && i.getStockActual() <= i.getStockMinimo())
                .toList();
    }

    public List<Insumo> listarPorVencer(int dias) {
        return insumoRepository.findByFechaVencimientoBefore(LocalDate.now().plusDays(dias));
    }

    public Insumo guardar(Insumo insumo) {
        if (insumo.getStockActual() == null) {
            insumo.setStockActual(0.0);
        }
        if (insumo.getStockMinimo() == null) {
            insumo.setStockMinimo(0.0);
        }
        return insumoRepository.save(insumo);
    }

    public Optional<Insumo> actualizar(Integer id, Insumo datos) {
        return insumoRepository.findById(id).map(existente -> {
            if (datos.getNombre() != null) existente.setNombre(datos.getNombre());
            if (datos.getTipo() != null) existente.setTipo(datos.getTipo());
            if (datos.getUnidadMedida() != null) existente.setUnidadMedida(datos.getUnidadMedida());
            if (datos.getStockActual() != null) existente.setStockActual(datos.getStockActual());
            if (datos.getStockMinimo() != null) existente.setStockMinimo(datos.getStockMinimo());
            if (datos.getFechaVencimiento() != null) existente.setFechaVencimiento(datos.getFechaVencimiento());
            if (datos.getDiasAvisoVencimiento() != null) existente.setDiasAvisoVencimiento(datos.getDiasAvisoVencimiento());
            if (datos.getLote() != null) existente.setLote(datos.getLote());
            return insumoRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!insumoRepository.existsById(id)) {
            return false;
        }
        insumoRepository.deleteById(id);
        return true;
    }

    @Transactional
    public Insumo descontarStock(Integer idInsumo, Double cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor a cero");
        }
        Insumo insumo = insumoRepository.findById(idInsumo)
                .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado con ID: " + idInsumo));

        double stockActual = insumo.getStockActual() != null ? insumo.getStockActual() : 0.0;
        if (stockActual < cantidad) {
            throw new IllegalStateException("Stock insuficiente para '" + insumo.getNombre()
                    + "'. Disponible: " + stockActual + ", requerido: " + cantidad);
        }
        insumo.setStockActual(stockActual - cantidad);
        return insumoRepository.save(insumo);
    }
}
