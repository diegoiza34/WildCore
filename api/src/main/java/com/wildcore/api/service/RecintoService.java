package com.wildcore.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.wildcore.api.entity.Recinto;
import com.wildcore.api.repository.RecintoRepository;

@Service
public class RecintoService {

    private final RecintoRepository recintoRepository;

    public RecintoService(RecintoRepository recintoRepository) {
        this.recintoRepository = recintoRepository;
    }

    public List<Recinto> listarTodos() {
        return recintoRepository.findAll();
    }

    public Optional<Recinto> obtenerPorId(Integer id) {
        return recintoRepository.findById(id);
    }

    public Recinto guardar(Recinto recinto) {
        if (recinto.getEstado() == null || recinto.getEstado().isBlank()) {
            recinto.setEstado("DISPONIBLE");
        }
        return recintoRepository.save(recinto);
    }

    public Optional<Recinto> actualizar(Integer id, Recinto datos) {
        return recintoRepository.findById(id).map(existente -> {
            if (datos.getNombre() != null) existente.setNombre(datos.getNombre());
            if (datos.getTipo() != null) existente.setTipo(datos.getTipo());
            if (datos.getCapacidadMaxima() != null) existente.setCapacidadMaxima(datos.getCapacidadMaxima());
            if (datos.getEstado() != null) existente.setEstado(datos.getEstado());
            return recintoRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!recintoRepository.existsById(id)) {
            return false;
        }
        recintoRepository.deleteById(id);
        return true;
    }
}
