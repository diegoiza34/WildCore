package com.wildcore.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.wildcore.api.entity.Rol;
import com.wildcore.api.repository.RolRepository;

@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public List<Rol> listarTodos() {
        return rolRepository.findAll();
    }

    public Optional<Rol> obtenerPorId(Integer id) {
        return rolRepository.findById(id);
    }

    public Rol guardar(Rol rol) {
        return rolRepository.save(rol);
    }

    public Optional<Rol> actualizar(Integer id, Rol datos) {
        return rolRepository.findById(id).map(existente -> {
            if (datos.getNombre() != null) existente.setNombre(datos.getNombre());
            if (datos.getDescripcion() != null) existente.setDescripcion(datos.getDescripcion());
            return rolRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!rolRepository.existsById(id)) {
            return false;
        }
        rolRepository.deleteById(id);
        return true;
    }
}
