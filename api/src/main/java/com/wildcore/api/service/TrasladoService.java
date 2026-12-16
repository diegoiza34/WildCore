package com.wildcore.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Paciente;
import com.wildcore.api.entity.Recinto;
import com.wildcore.api.entity.Traslado;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.PacienteRepository;
import com.wildcore.api.repository.RecintoRepository;
import com.wildcore.api.repository.TrasladoRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class TrasladoService {

    private final TrasladoRepository trasladoRepository;
    private final PacienteRepository pacienteRepository;
    private final RecintoRepository recintoRepository;
    private final UsuarioRepository usuarioRepository;

    public TrasladoService(
            TrasladoRepository trasladoRepository,
            PacienteRepository pacienteRepository,
            RecintoRepository recintoRepository,
            UsuarioRepository usuarioRepository) {
        this.trasladoRepository = trasladoRepository;
        this.pacienteRepository = pacienteRepository;
        this.recintoRepository = recintoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Traslado> listarTodos() {
        return trasladoRepository.findAll();
    }

    public Optional<Traslado> obtenerPorId(Integer id) {
        return trasladoRepository.findById(id);
    }

    public List<Traslado> listarPorPaciente(Integer idPaciente) {
        return trasladoRepository.findByPacienteIdPacienteOrderByFechaHoraDesc(idPaciente);
    }

    @Transactional
    public Traslado guardar(Traslado traslado) {
        if (traslado.getFechaHora() == null) {
            traslado.setFechaHora(LocalDateTime.now());
        }
        resolverRelaciones(traslado);

        if (traslado.getPaciente() != null && traslado.getRecinto() != null) {
            Paciente paciente = traslado.getPaciente();
            paciente.setRecinto(traslado.getRecinto());
            pacienteRepository.save(paciente);
        }

        return trasladoRepository.save(traslado);
    }

    @Transactional
    public Optional<Traslado> actualizar(Integer id, Traslado datos) {
        return trasladoRepository.findById(id).map(existente -> {
            if (datos.getFechaHora() != null) existente.setFechaHora(datos.getFechaHora());
            if (datos.getMotivo() != null) existente.setMotivo(datos.getMotivo());
            if (datos.getPaciente() != null) existente.setPaciente(datos.getPaciente());
            if (datos.getRecinto() != null) existente.setRecinto(datos.getRecinto());
            if (datos.getUsuario() != null) existente.setUsuario(datos.getUsuario());
            resolverRelaciones(existente);
            return trasladoRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!trasladoRepository.existsById(id)) {
            return false;
        }
        trasladoRepository.deleteById(id);
        return true;
    }

    private void resolverRelaciones(Traslado traslado) {
        if (traslado.getPaciente() != null && traslado.getPaciente().getIdPaciente() != null) {
            Paciente paciente = pacienteRepository.findById(traslado.getPaciente().getIdPaciente())
                    .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
            traslado.setPaciente(paciente);
        }
        if (traslado.getRecinto() != null && traslado.getRecinto().getIdRecinto() != null) {
            Recinto recinto = recintoRepository.findById(traslado.getRecinto().getIdRecinto())
                    .orElseThrow(() -> new IllegalArgumentException("Recinto no encontrado"));
            traslado.setRecinto(recinto);
        }
        if (traslado.getUsuario() != null && traslado.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(traslado.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
            traslado.setUsuario(usuario);
        }
    }
}
