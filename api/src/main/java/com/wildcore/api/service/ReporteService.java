package com.wildcore.api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Reporte;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.ReporteRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class ReporteService {

    private final ReporteRepository reporteRepository;
    private final UsuarioRepository usuarioRepository;

    public ReporteService(ReporteRepository reporteRepository, UsuarioRepository usuarioRepository) {
        this.reporteRepository = reporteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Reporte> listarTodos() {
        return reporteRepository.findAll();
    }

    public Optional<Reporte> obtenerPorId(Integer id) {
        return reporteRepository.findById(id);
    }

    public Optional<Reporte> buscarPorCodigoSeguimiento(String codigoSeguimiento) {
        return reporteRepository.findByCodigoSeguimiento(codigoSeguimiento);
    }

    public List<Reporte> listarPorEstado(String estado) {
        return reporteRepository.findByEstado(estado);
    }

    @Transactional
    public Reporte guardar(Reporte reporte) {
        if (reporte.getCodigoSeguimiento() == null || reporte.getCodigoSeguimiento().isBlank()) {
            reporte.setCodigoSeguimiento(generarCodigoSeguimientoUnico());
        }
        if (reporte.getFechaReporte() == null) {
            reporte.setFechaReporte(LocalDate.now());
        }
        if (reporte.getEstado() == null || reporte.getEstado().isBlank()) {
            reporte.setEstado("PENDIENTE");
        }
        if (reporte.getEsAnonimo() == null) {
            reporte.setEsAnonimo(false);
        }
        resolverUsuarios(reporte);
        return reporteRepository.save(reporte);
    }

    @Transactional
    public Optional<Reporte> actualizar(Integer id, Reporte datos) {
        return reporteRepository.findById(id).map(existente -> {
            if (datos.getTipo() != null) existente.setTipo(datos.getTipo());
            if (datos.getDescripcion() != null) existente.setDescripcion(datos.getDescripcion());
            if (datos.getFotoUrl() != null) existente.setFotoUrl(datos.getFotoUrl());
            if (datos.getReferenciaUbicacion() != null) existente.setReferenciaUbicacion(datos.getReferenciaUbicacion());
            if (datos.getEsAnonimo() != null) existente.setEsAnonimo(datos.getEsAnonimo());
            if (datos.getContactoNombre() != null) existente.setContactoNombre(datos.getContactoNombre());
            if (datos.getContactoTelefono() != null) existente.setContactoTelefono(datos.getContactoTelefono());
            if (datos.getPrioridad() != null) existente.setPrioridad(datos.getPrioridad());
            if (datos.getEstado() != null) existente.setEstado(datos.getEstado());
            if (datos.getFechaClasificacion() != null) existente.setFechaClasificacion(datos.getFechaClasificacion());
            if (datos.getFechaCaptura() != null) existente.setFechaCaptura(datos.getFechaCaptura());
            if (datos.getEstadoInicialAnimal() != null) existente.setEstadoInicialAnimal(datos.getEstadoInicialAnimal());
            if (datos.getUsuarioAdmin() != null) {
                existente.setUsuarioAdmin(datos.getUsuarioAdmin());
            }
            if (datos.getUsuarioRescatista() != null) {
                existente.setUsuarioRescatista(datos.getUsuarioRescatista());
            }
            resolverUsuarios(existente);
            return reporteRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!reporteRepository.existsById(id)) {
            return false;
        }
        reporteRepository.deleteById(id);
        return true;
    }

    private String generarCodigoSeguimientoUnico() {
        String year = String.valueOf(LocalDate.now().getYear());
        String codigo;
        do {
            String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            codigo = "WC-" + year + "-" + sufijo;
        } while (reporteRepository.existsByCodigoSeguimiento(codigo));
        return codigo;
    }

    private void resolverUsuarios(Reporte reporte) {
        if (reporte.getUsuarioAdmin() != null && reporte.getUsuarioAdmin().getIdUsuario() != null) {
            Usuario admin = usuarioRepository.findById(reporte.getUsuarioAdmin().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario administrador no encontrado"));
            reporte.setUsuarioAdmin(admin);
        }
        if (reporte.getUsuarioRescatista() != null && reporte.getUsuarioRescatista().getIdUsuario() != null) {
            Usuario rescatista = usuarioRepository.findById(reporte.getUsuarioRescatista().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario rescatista no encontrado"));
            reporte.setUsuarioRescatista(rescatista);
        }
    }
}
