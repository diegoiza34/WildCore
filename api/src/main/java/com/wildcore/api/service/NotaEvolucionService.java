package com.wildcore.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.NotaEvolucion;
import com.wildcore.api.entity.Paciente;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.NotaEvolucionRepository;
import com.wildcore.api.repository.PacienteRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class NotaEvolucionService {

    private final NotaEvolucionRepository notaEvolucionRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;

    public NotaEvolucionService(
            NotaEvolucionRepository notaEvolucionRepository,
            PacienteRepository pacienteRepository,
            UsuarioRepository usuarioRepository) {
        this.notaEvolucionRepository = notaEvolucionRepository;
        this.pacienteRepository = pacienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<NotaEvolucion> listarTodos() {
        return notaEvolucionRepository.findAll();
    }

    public Optional<NotaEvolucion> obtenerPorId(Integer id) {
        return notaEvolucionRepository.findById(id);
    }

    public List<NotaEvolucion> listarPorPaciente(Integer idPaciente) {
        return notaEvolucionRepository.findByPacienteIdPacienteOrderByFechaHoraDesc(idPaciente);
    }

    @Transactional
    public NotaEvolucion guardar(NotaEvolucion nota) {
        if (nota.getFechaHora() == null) {
            nota.setFechaHora(LocalDateTime.now());
        }
        resolverRelaciones(nota);
        return notaEvolucionRepository.save(nota);
    }

    @Transactional
    public Optional<NotaEvolucion> actualizar(Integer id, NotaEvolucion datos) {
        return notaEvolucionRepository.findById(id).map(existente -> {
            if (datos.getFechaHora() != null) existente.setFechaHora(datos.getFechaHora());
            if (datos.getPesoKg() != null) existente.setPesoKg(datos.getPesoKg());
            if (datos.getTemperatura() != null) existente.setTemperatura(datos.getTemperatura());
            if (datos.getDescripcion() != null) existente.setDescripcion(datos.getDescripcion());
            if (datos.getTipo() != null) existente.setTipo(datos.getTipo());
            if (datos.getPaciente() != null) existente.setPaciente(datos.getPaciente());
            if (datos.getUsuario() != null) existente.setUsuario(datos.getUsuario());
            resolverRelaciones(existente);
            return notaEvolucionRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!notaEvolucionRepository.existsById(id)) {
            return false;
        }
        notaEvolucionRepository.deleteById(id);
        return true;
    }

    private void resolverRelaciones(NotaEvolucion nota) {
        if (nota.getPaciente() != null && nota.getPaciente().getIdPaciente() != null) {
            Paciente paciente = pacienteRepository.findById(nota.getPaciente().getIdPaciente())
                    .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
            nota.setPaciente(paciente);
        }
        if (nota.getUsuario() != null && nota.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(nota.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
            nota.setUsuario(usuario);
        }
    }
}
