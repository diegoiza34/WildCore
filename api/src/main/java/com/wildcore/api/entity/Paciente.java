package com.wildcore.api.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "paciente")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPaciente;

    @ManyToOne
    @JoinColumn(name = "id_reporte")
    private Reporte reporte;

    @ManyToOne
    @JoinColumn(name = "id_especie")
    private Especie especie;

    @ManyToOne
    @JoinColumn(name = "id_recinto")
    private Recinto recinto;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    private String codigoHistoria;
    private String nombreAsignado;
    private String sexo;
    private String edadEstimada;
    private Double pesoIngresoKg;
    private String procedencia;
    private String detalleProcedencia;
    private String diagnosticoInicial;
    private LocalDate fechaIngreso;
    private String estado;
    private LocalDate fechaDesenlace;
    private String dictamen;
    private String sitioLiberacion;
    private String causaDeceso;

    public Paciente() {
    }

    public Integer getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(Integer idPaciente) {
        this.idPaciente = idPaciente;
    }

    public Reporte getReporte() {
        return reporte;
    }

    public void setReporte(Reporte reporte) {
        this.reporte = reporte;
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public Recinto getRecinto() {
        return recinto;
    }

    public void setRecinto(Recinto recinto) {
        this.recinto = recinto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getCodigoHistoria() {
        return codigoHistoria;
    }

    public void setCodigoHistoria(String codigoHistoria) {
        this.codigoHistoria = codigoHistoria;
    }

    public String getNombreAsignado() {
        return nombreAsignado;
    }

    public void setNombreAsignado(String nombreAsignado) {
        this.nombreAsignado = nombreAsignado;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getEdadEstimada() {
        return edadEstimada;
    }

    public void setEdadEstimada(String edadEstimada) {
        this.edadEstimada = edadEstimada;
    }

    public Double getPesoIngresoKg() {
        return pesoIngresoKg;
    }

    public void setPesoIngresoKg(Double pesoIngresoKg) {
        this.pesoIngresoKg = pesoIngresoKg;
    }

    public String getProcedencia() {
        return procedencia;
    }

    public void setProcedencia(String procedencia) {
        this.procedencia = procedencia;
    }

    public String getDetalleProcedencia() {
        return detalleProcedencia;
    }

    public void setDetalleProcedencia(String detalleProcedencia) {
        this.detalleProcedencia = detalleProcedencia;
    }

    public String getDiagnosticoInicial() {
        return diagnosticoInicial;
    }

    public void setDiagnosticoInicial(String diagnosticoInicial) {
        this.diagnosticoInicial = diagnosticoInicial;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaDesenlace() {
        return fechaDesenlace;
    }

    public void setFechaDesenlace(LocalDate fechaDesenlace) {
        this.fechaDesenlace = fechaDesenlace;
    }

    public String getDictamen() {
        return dictamen;
    }

    public void setDictamen(String dictamen) {
        this.dictamen = dictamen;
    }

    public String getSitioLiberacion() {
        return sitioLiberacion;
    }

    public void setSitioLiberacion(String sitioLiberacion) {
        this.sitioLiberacion = sitioLiberacion;
    }

    public String getCausaDeceso() {
        return causaDeceso;
    }

    public void setCausaDeceso(String causaDeceso) {
        this.causaDeceso = causaDeceso;
    }
}
