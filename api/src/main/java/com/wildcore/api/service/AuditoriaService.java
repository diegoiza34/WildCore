package com.wildcore.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wildcore.api.entity.Auditoria;
import com.wildcore.api.entity.Usuario;
import com.wildcore.api.repository.AuditoriaRepository;
import com.wildcore.api.repository.UsuarioRepository;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Auditoria> listarTodos() {
        return auditoriaRepository.findAllByOrderByFechaHoraDesc();
    }

    public Optional<Auditoria> obtenerPorId(Integer id) {
        return auditoriaRepository.findById(id);
    }

    public List<Auditoria> listarPorTabla(String tablaAfectada) {
        return auditoriaRepository.findByTablaAfectadaOrderByFechaHoraDesc(tablaAfectada);
    }

    public List<Auditoria> listarPorRangoFechas(LocalDateTime inicio, LocalDateTime fin) {
        return auditoriaRepository.findByFechaHoraBetweenOrderByFechaHoraDesc(inicio, fin);
    }

    @Transactional
    public Auditoria registrarAccion(
            String tablaAfectada,
            Integer idRegistro,
            String accion,
            String datosAnteriores,
            String datosNuevos,
            Usuario usuario,
            String ipOrigen) {
        Auditoria auditoria = new Auditoria();
        auditoria.setTablaAfectada(tablaAfectada);
        auditoria.setIdRegistro(idRegistro);
        auditoria.setAccion(accion);
        auditoria.setDatosAnteriores(datosAnteriores);
        auditoria.setDatosNuevos(datosNuevos);
        auditoria.setUsuario(usuario);
        auditoria.setIpOrigen(ipOrigen);
        auditoria.setFechaHora(LocalDateTime.now());
        resolverUsuario(auditoria);
        return auditoriaRepository.save(auditoria);
    }

    @Transactional
    public Auditoria guardar(Auditoria auditoria) {
        if (auditoria.getFechaHora() == null) {
            auditoria.setFechaHora(LocalDateTime.now());
        }
        resolverUsuario(auditoria);
        return auditoriaRepository.save(auditoria);
    }

    @Transactional
    public Optional<Auditoria> actualizar(Integer id, Auditoria datos) {
        return auditoriaRepository.findById(id).map(existente -> {
            if (datos.getTablaAfectada() != null) existente.setTablaAfectada(datos.getTablaAfectada());
            if (datos.getIdRegistro() != null) existente.setIdRegistro(datos.getIdRegistro());
            if (datos.getAccion() != null) existente.setAccion(datos.getAccion());
            if (datos.getDatosAnteriores() != null) existente.setDatosAnteriores(datos.getDatosAnteriores());
            if (datos.getDatosNuevos() != null) existente.setDatosNuevos(datos.getDatosNuevos());
            if (datos.getFechaHora() != null) existente.setFechaHora(datos.getFechaHora());
            if (datos.getIpOrigen() != null) existente.setIpOrigen(datos.getIpOrigen());
            if (datos.getUsuario() != null) existente.setUsuario(datos.getUsuario());
            resolverUsuario(existente);
            return auditoriaRepository.save(existente);
        });
    }

    public boolean eliminar(Integer id) {
        if (!auditoriaRepository.existsById(id)) {
            return false;
        }
        auditoriaRepository.deleteById(id);
        return true;
    }

    private void resolverUsuario(Auditoria auditoria) {
        if (auditoria.getUsuario() != null && auditoria.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(auditoria.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
            auditoria.setUsuario(usuario);
        }
    }
}
