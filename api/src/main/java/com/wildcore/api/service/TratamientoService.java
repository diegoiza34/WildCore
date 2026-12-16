package com.wildcore.api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Insumo;
import com.wildcore.api.entity.Paciente;
import com.wildcore.api.entity.Tratamiento;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.PacienteRepository;
import com.wildcore.api.repository.TratamientoRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class TratamientoService {

    private final TratamientoRepository tratamientoRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final InsumoService insumoService;

    public TratamientoService(
            TratamientoRepository tratamientoRepository,
            PacienteRepository pacienteRepository,
            UsuarioRepository usuarioRepository,
            InsumoService insumoService) {
        this.tratamientoRepository = tratamientoRepository;
        this.pacienteRepository = pacienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.insumoService = insumoService;
    }

    @Transactional(readOnly = true)
    public List<Tratamiento> listarTodos() {
        List<Tratamiento> lista = tratamientoRepository.findAll();
        lista.forEach(this::inicializarRelaciones);
        return lista;
    }

    @Transactional(readOnly = true)
    public Optional<Tratamiento> obtenerPorId(Integer id) {
        Optional<Tratamiento> encontrado = tratamientoRepository.findById(id);
        encontrado.ifPresent(this::inicializarRelaciones);
        return encontrado;
    }

    @Transactional(readOnly = true)
    public List<Tratamiento> listarPorPaciente(Integer idPaciente) {
        List<Tratamiento> lista = tratamientoRepository.findByPacienteIdPaciente(idPaciente);
        lista.forEach(this::inicializarRelaciones);
        return lista;
    }

    @Transactional
    public Tratamiento guardar(Tratamiento tratamiento) {
        resolverRelaciones(tratamiento);

        Double cantidadADescontar = tratamiento.getCantidadDescontada();
        if (cantidadADescontar == null && tratamiento.getDosis() != null) {
            cantidadADescontar = tratamiento.getDosis();
            tratamiento.setCantidadDescontada(cantidadADescontar);
        }

        if (tratamiento.getInsumo() != null && cantidadADescontar != null && cantidadADescontar > 0) {
            Insumo insumoActualizado = insumoService.descontarStock(
                    tratamiento.getInsumo().getIdInsumo(),
                    cantidadADescontar);
            tratamiento.setInsumo(insumoActualizado);
        }

        if (tratamiento.getFechaInicio() == null) {
            tratamiento.setFechaInicio(LocalDate.now());
        }
        if (tratamiento.getEstado() == null || tratamiento.getEstado().isBlank()) {
            tratamiento.setEstado("ACTIVO");
        }

        return tratamientoRepository.save(tratamiento);
    }

    @Transactional
    public Optional<Tratamiento> actualizar(Integer id, Tratamiento datos) {
        return tratamientoRepository.findById(id).map(existente -> {
            if (datos.getDosis() != null) existente.setDosis(datos.getDosis());
            if (datos.getFrecuenciaHoras() != null) existente.setFrecuenciaHoras(datos.getFrecuenciaHoras());
            if (datos.getDuracionDias() != null) existente.setDuracionDias(datos.getDuracionDias());
            if (datos.getViaAdministracion() != null) existente.setViaAdministracion(datos.getViaAdministracion());
            if (datos.getCantidadDescontada() != null) existente.setCantidadDescontada(datos.getCantidadDescontada());
            if (datos.getIndicaciones() != null) existente.setIndicaciones(datos.getIndicaciones());
            if (datos.getFechaInicio() != null) existente.setFechaInicio(datos.getFechaInicio());
            if (datos.getEstado() != null) existente.setEstado(datos.getEstado());
            if (datos.getPaciente() != null) existente.setPaciente(datos.getPaciente());
            if (datos.getInsumo() != null) existente.setInsumo(datos.getInsumo());
            if (datos.getUsuario() != null) existente.setUsuario(datos.getUsuario());
            resolverRelaciones(existente);
            Tratamiento guardado = tratamientoRepository.save(existente);
            inicializarRelaciones(guardado);
            return guardado;
        });
    }

    public boolean eliminar(Integer id) {
        if (!tratamientoRepository.existsById(id)) {
            return false;
        }
        tratamientoRepository.deleteById(id);
        return true;
    }

    private void resolverRelaciones(Tratamiento tratamiento) {
        if (tratamiento.getPaciente() != null && tratamiento.getPaciente().getIdPaciente() != null) {
            Paciente paciente = pacienteRepository.findById(tratamiento.getPaciente().getIdPaciente())
                    .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
            tratamiento.setPaciente(paciente);
        }
        if (tratamiento.getInsumo() != null && tratamiento.getInsumo().getIdInsumo() != null) {
            Insumo insumo = insumoService.obtenerPorId(tratamiento.getInsumo().getIdInsumo())
                    .orElseThrow(() -> new IllegalArgumentException("Insumo no encontrado"));
            tratamiento.setInsumo(insumo);
        }
        if (tratamiento.getUsuario() != null && tratamiento.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(tratamiento.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
            tratamiento.setUsuario(usuario);
        }
    }

    private void inicializarRelaciones(Tratamiento tratamiento) {
        if (tratamiento.getPaciente() != null) {
            tratamiento.setPaciente((Paciente) Hibernate.unproxy(tratamiento.getPaciente()));
        }
        if (tratamiento.getInsumo() != null) {
            tratamiento.setInsumo((Insumo) Hibernate.unproxy(tratamiento.getInsumo()));
        }
        if (tratamiento.getUsuario() != null) {
            tratamiento.setUsuario((Usuario) Hibernate.unproxy(tratamiento.getUsuario()));
        }
    }
}
