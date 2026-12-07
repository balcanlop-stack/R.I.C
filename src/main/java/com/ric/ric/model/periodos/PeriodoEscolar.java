package com.ric.ric.model.periodos;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PeriodoEscolar {

    public enum Estado {
        PLANIFICADO,
        PROGRAMADO,
        ABIERTO,
        CERRADO,
        ELIMINADO
    }

    private Integer idPeriodo;
    private Integer idNivel;
    private Integer idCiclo;
    private Integer numeroPeriodo;
    private String nombre;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalDate fechaLimiteCaptura;

    private Integer versionFechaLimite;
    private Estado estado;

    private LocalDateTime fechaCreacion;
    private Integer idUsuarioCreacion;

    public PeriodoEscolar() {
        this.versionFechaLimite = 1;
        this.estado = Estado.PLANIFICADO;
    }

    public boolean isCerrado() {
        return estado == Estado.CERRADO;
    }

    public boolean isEliminado() {
        return estado == Estado.ELIMINADO;
    }

    public boolean contieneFecha(LocalDate fecha) {

        if (fecha == null
                || fechaInicio == null
                || fechaFin == null) {
            return false;
        }

        return !fecha.isBefore(fechaInicio)
                && !fecha.isAfter(fechaFin);
    }

    public boolean tieneFechasCompletas() {
        return fechaInicio != null
                && fechaFin != null
                && fechaLimiteCaptura != null;
    }

    // Getters y setters

    public Integer getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(Integer idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public Integer getIdNivel() {
        return idNivel;
    }

    public void setIdNivel(Integer idNivel) {
        this.idNivel = idNivel;
    }

    public Integer getIdCiclo() {
        return idCiclo;
    }

    public void setIdCiclo(Integer idCiclo) {
        this.idCiclo = idCiclo;
    }

    public Integer getNumeroPeriodo() {
        return numeroPeriodo;
    }

    public void setNumeroPeriodo(Integer numeroPeriodo) {
        this.numeroPeriodo = numeroPeriodo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public LocalDate getFechaLimiteCaptura() {
        return fechaLimiteCaptura;
    }

    public void setFechaLimiteCaptura(LocalDate fechaLimiteCaptura) {
        this.fechaLimiteCaptura = fechaLimiteCaptura;
    }

    public Integer getVersionFechaLimite() {
        return versionFechaLimite;
    }

    public void setVersionFechaLimite(Integer versionFechaLimite) {
        this.versionFechaLimite = versionFechaLimite;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Integer getIdUsuarioCreacion() {
        return idUsuarioCreacion;
    }

    public void setIdUsuarioCreacion(Integer idUsuarioCreacion) {
        this.idUsuarioCreacion = idUsuarioCreacion;
    }
}