package com.ric.ric.model.periodos;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class HistorialPeriodo {

    public enum TipoMovimiento {
        CREACION,
        MODIFICACION_NOMBRE,
        MODIFICACION_FECHAS,
        ACTIVACION_AUTOMATICA,
        VENCIMIENTO_CAPTURA,
        CIERRE,
        REAPERTURA,
        ELIMINACION
    }

    public enum OrigenMovimiento {
        DIRECTOR,
        SISTEMA
    }

    private int idHistorialPeriodo;
    private int idPeriodo;

    private TipoMovimiento tipoMovimiento;

    private String nombreAnterior;
    private String nombreNuevo;

    private LocalDate fechaInicioAnterior;
    private LocalDate fechaInicioNueva;

    private LocalDate fechaFinAnterior;
    private LocalDate fechaFinNueva;

    private LocalDate fechaLimiteAnterior;
    private LocalDate fechaLimiteNueva;

    private Integer versionFechaLimite;

    private PeriodoEscolar.Estado estadoAnterior;
    private PeriodoEscolar.Estado estadoNuevo;

    private String motivo;
    private LocalDateTime fechaModificacion;

    private Integer idUsuarioResponsable;
    private OrigenMovimiento origenMovimiento;

    public HistorialPeriodo() {
    }

    public int getIdHistorialPeriodo() {
        return idHistorialPeriodo;
    }

    public void setIdHistorialPeriodo(int idHistorialPeriodo) {
        this.idHistorialPeriodo = idHistorialPeriodo;
    }

    public int getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(int idPeriodo) {
        this.idPeriodo = idPeriodo;
    }

    public TipoMovimiento getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(TipoMovimiento tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public String getNombreAnterior() {
        return nombreAnterior;
    }

    public void setNombreAnterior(String nombreAnterior) {
        this.nombreAnterior = nombreAnterior;
    }

    public String getNombreNuevo() {
        return nombreNuevo;
    }

    public void setNombreNuevo(String nombreNuevo) {
        this.nombreNuevo = nombreNuevo;
    }

    public LocalDate getFechaInicioAnterior() {
        return fechaInicioAnterior;
    }

    public void setFechaInicioAnterior(LocalDate fechaInicioAnterior) {
        this.fechaInicioAnterior = fechaInicioAnterior;
    }

    public LocalDate getFechaInicioNueva() {
        return fechaInicioNueva;
    }

    public void setFechaInicioNueva(LocalDate fechaInicioNueva) {
        this.fechaInicioNueva = fechaInicioNueva;
    }

    public LocalDate getFechaFinAnterior() {
        return fechaFinAnterior;
    }

    public void setFechaFinAnterior(LocalDate fechaFinAnterior) {
        this.fechaFinAnterior = fechaFinAnterior;
    }

    public LocalDate getFechaFinNueva() {
        return fechaFinNueva;
    }

    public void setFechaFinNueva(LocalDate fechaFinNueva) {
        this.fechaFinNueva = fechaFinNueva;
    }

    public LocalDate getFechaLimiteAnterior() {
        return fechaLimiteAnterior;
    }

    public void setFechaLimiteAnterior(LocalDate fechaLimiteAnterior) {
        this.fechaLimiteAnterior = fechaLimiteAnterior;
    }

    public LocalDate getFechaLimiteNueva() {
        return fechaLimiteNueva;
    }

    public void setFechaLimiteNueva(LocalDate fechaLimiteNueva) {
        this.fechaLimiteNueva = fechaLimiteNueva;
    }

    public Integer getVersionFechaLimite() {
        return versionFechaLimite;
    }

    public void setVersionFechaLimite(Integer versionFechaLimite) {
        this.versionFechaLimite = versionFechaLimite;
    }

    public PeriodoEscolar.Estado getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(PeriodoEscolar.Estado estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public PeriodoEscolar.Estado getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(PeriodoEscolar.Estado estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public Integer getIdUsuarioResponsable() {
        return idUsuarioResponsable;
    }

    public void setIdUsuarioResponsable(Integer idUsuarioResponsable) {
        this.idUsuarioResponsable = idUsuarioResponsable;
    }

    public OrigenMovimiento getOrigenMovimiento() {
        return origenMovimiento;
    }

    public void setOrigenMovimiento(OrigenMovimiento origenMovimiento) {
        this.origenMovimiento = origenMovimiento;
    }
}