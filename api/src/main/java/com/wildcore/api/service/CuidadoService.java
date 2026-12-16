package com.wildcore.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Cuidado;
import com.wildcore.api.entity.Paciente;
import com.wildcore.api.entity.Tratamiento;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.CuidadoRepository;
import com.wildcore.api.repository.PacienteRepository;
import com.wildcore.api.repository.TratamientoRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class CuidadoService {

    private final CuidadoRepository cuidadoRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final TratamientoRepository tratamientoRepository;

    public CuidadoService(
            CuidadoRepository cuidadoRepository,
            PacienteRepository pacienteRepository,
            UsuarioRepository usuarioRepository,
            TratamientoRepository tratamientoRepository) {
        this.cuidadoRepository = cuidadoRepository;
        this.pacienteRepository = pacienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.tratamientoRepository = tratamientoRepository;
    }

    public List<Cuidado> listarTodos() {
        return cuidadoRepository.findAll();
    }

    public Optional<Cuidado> obtenerPorId(Integer id) {
        return cuidadoRepository.findById(id);
    }

    public List<Cuidado> listarPorPaciente(Integer idPaciente) {
        return cuidadoRepository.findByPacienteIdPacienteOrderByFechaHoraDesc(idPaciente);
    }

    @Transactional
    public Cuidado guardar(Cuidado cuidado) {
        if (cuidado.getFechaHora() == null) {
            cuidado.setFechaHora(LocalDateTime.now());
        }
        resolverRelaciones(cuidado);
        return cuidadoRepository.save(cuidado);
    }

    @Transactional
    public Optional<Cuidado> actualizar(Integer id, Cuidado datos) {
        return cuidadoRepository.findById(id).map(existente -> {
            if (datos.getTipo() != null) existente.setTipo(datos.getTipo());
            if (datos.getDescripcion() != null) existente.setDescripcion(datos.getDescripcion());
            if (datos.getFechaHora() != null) existente.setFechaHora(datos.getFechaHora());
            if (datos.getPaciente() != null) existente.setPaciente(datos.getPaciente());
            if (datos.getUsuario() != null) existente.setUsuario(datos.getUsuario());
            if (datos.getTratamiento() != null) existente.setTratamiento(datos.getTratamiento());
            resolverRelaciones(existente);
            return cuidadoRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!cuidadoRepository.existsById(id)) {
            return false;
        }
        cuidadoRepository.deleteById(id);
        return true;
    }

    private void resolverRelaciones(Cuidado cuidado) {
        if (cuidado.getPaciente() != null && cuidado.getPaciente().getIdPaciente() != null) {
            Paciente paciente = pacienteRepository.findById(cuidado.getPaciente().getIdPaciente())
                    .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
            cuidado.setPaciente(paciente);
        }
        if (cuidado.getUsuario() != null && cuidado.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(cuidado.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
            cuidado.setUsuario(usuario);
        }
        if (cuidado.getTratamiento() != null && cuidado.getTratamiento().getIdTratamiento() != null) {
            Tratamiento tratamiento = tratamientoRepository.findById(cuidado.getTratamiento().getIdTratamiento())
                    .orElseThrow(() -> new IllegalArgumentException("Tratamiento no encontrado"));
            cuidado.setTratamiento(tratamiento);
        }
    }
}
