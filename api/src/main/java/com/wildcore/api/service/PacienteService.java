package com.wildcore.api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Especie;
import com.wildcore.api.entity.Paciente;
import com.wildcore.api.entity.Recinto;
import com.wildcore.api.entity.Reporte;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.EspecieRepository;
import com.wildcore.api.repository.PacienteRepository;
import com.wildcore.api.repository.RecintoRepository;
import com.wildcore.api.repository.ReporteRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final ReporteRepository reporteRepository;
    private final EspecieRepository especieRepository;
    private final RecintoRepository recintoRepository;
    private final UsuarioRepository usuarioRepository;

    public PacienteService(
            PacienteRepository pacienteRepository,
            ReporteRepository reporteRepository,
            EspecieRepository especieRepository,
            RecintoRepository recintoRepository,
            UsuarioRepository usuarioRepository) {
        this.pacienteRepository = pacienteRepository;
        this.reporteRepository = reporteRepository;
        this.especieRepository = especieRepository;
        this.recintoRepository = recintoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    public Optional<Paciente> obtenerPorId(Integer id) {
        return pacienteRepository.findById(id);
    }

    public List<Paciente> listarPorEstado(String estado) {
        return pacienteRepository.findByEstado(estado);
    }

    @Transactional
    public Paciente guardar(Paciente paciente) {
        if (paciente.getCodigoHistoria() == null || paciente.getCodigoHistoria().isBlank()) {
            paciente.setCodigoHistoria(generarCodigoHistoriaUnico());
        }
        if (paciente.getFechaIngreso() == null) {
            paciente.setFechaIngreso(LocalDate.now());
        }
        if (paciente.getEstado() == null || paciente.getEstado().isBlank()) {
            paciente.setEstado("EN_TRATAMIENTO");
        }
        resolverRelaciones(paciente);
        return pacienteRepository.save(paciente);
    }

    @Transactional
    public Optional<Paciente> actualizar(Integer id, Paciente datos) {
        return pacienteRepository.findById(id).map(existente -> {
            if (datos.getCodigoHistoria() != null) existente.setCodigoHistoria(datos.getCodigoHistoria());
            if (datos.getNombreAsignado() != null) existente.setNombreAsignado(datos.getNombreAsignado());
            if (datos.getSexo() != null) existente.setSexo(datos.getSexo());
            if (datos.getEdadEstimada() != null) existente.setEdadEstimada(datos.getEdadEstimada());
            if (datos.getPesoIngresoKg() != null) existente.setPesoIngresoKg(datos.getPesoIngresoKg());
            if (datos.getProcedencia() != null) existente.setProcedencia(datos.getProcedencia());
            if (datos.getDetalleProcedencia() != null) existente.setDetalleProcedencia(datos.getDetalleProcedencia());
            if (datos.getDiagnosticoInicial() != null) existente.setDiagnosticoInicial(datos.getDiagnosticoInicial());
            if (datos.getFechaIngreso() != null) existente.setFechaIngreso(datos.getFechaIngreso());
            if (datos.getEstado() != null) existente.setEstado(datos.getEstado());
            if (datos.getFechaDesenlace() != null) existente.setFechaDesenlace(datos.getFechaDesenlace());
            if (datos.getDictamen() != null) existente.setDictamen(datos.getDictamen());
            if (datos.getSitioLiberacion() != null) existente.setSitioLiberacion(datos.getSitioLiberacion());
            if (datos.getCausaDeceso() != null) existente.setCausaDeceso(datos.getCausaDeceso());
            if (datos.getReporte() != null) existente.setReporte(datos.getReporte());
            if (datos.getEspecie() != null) existente.setEspecie(datos.getEspecie());
            if (datos.getRecinto() != null) existente.setRecinto(datos.getRecinto());
            if (datos.getUsuario() != null) existente.setUsuario(datos.getUsuario());
            resolverRelaciones(existente);
            return pacienteRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!pacienteRepository.existsById(id)) {
            return false;
        }
        pacienteRepository.deleteById(id);
        return true;
    }

    private String generarCodigoHistoriaUnico() {
        String year = String.valueOf(LocalDate.now().getYear());
        String codigo;
        do {
            String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            codigo = "HC-" + year + "-" + sufijo;
        } while (pacienteRepository.existsByCodigoHistoria(codigo));
        return codigo;
    }

    private void resolverRelaciones(Paciente paciente) {
        if (paciente.getReporte() != null && paciente.getReporte().getIdReporte() != null) {
            Reporte reporte = reporteRepository.findById(paciente.getReporte().getIdReporte())
                    .orElseThrow(() -> new IllegalArgumentException("Reporte no encontrado"));
            paciente.setReporte(reporte);
        }
        if (paciente.getEspecie() != null && paciente.getEspecie().getIdEspecie() != null) {
            Especie especie = especieRepository.findById(paciente.getEspecie().getIdEspecie())
                    .orElseThrow(() -> new IllegalArgumentException("Especie no encontrada"));
            paciente.setEspecie(especie);
        }
        if (paciente.getRecinto() != null && paciente.getRecinto().getIdRecinto() != null) {
            Recinto recinto = recintoRepository.findById(paciente.getRecinto().getIdRecinto())
                    .orElseThrow(() -> new IllegalArgumentException("Recinto no encontrado"));
            paciente.setRecinto(recinto);
        }
        if (paciente.getUsuario() != null && paciente.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(paciente.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
            paciente.setUsuario(usuario);
        }
    }
}
