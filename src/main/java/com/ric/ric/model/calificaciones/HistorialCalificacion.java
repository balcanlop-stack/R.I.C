
package com.ric.ric.model.calificaciones;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HistorialCalificacion {

    private Long idHistorial;
    private Long idCalificacion;
    private Long idUsuario;
    private BigDecimal valorAnterior;
    private BigDecimal valorNuevo;
    private String motivo;
    private LocalDateTime fechaModificacion;

    public HistorialCalificacion(
            Long idCalificacion,
            Long idUsuario,
            BigDecimal valorAnterior,
            BigDecimal valorNuevo,
            String motivo
    ) {
        setIdCalificacion(idCalificacion);
        setIdUsuario(idUsuario);
        setValorAnterior(valorAnterior);
        setValorNuevo(valorNuevo);
        setMotivo(motivo);
        this.fechaModificacion = LocalDateTime.now();
    }

    public Long getIdHistorial() {
        return idHistorial;
    }

    public void setIdHistorial(Long idHistorial) {
        if (idHistorial != null && idHistorial <= 0) {
            throw new IllegalArgumentException(
                    "El ID del historial debe ser positivo."
            );
        }
        this.idHistorial = idHistorial;
    }

    public Long getIdCalificacion() {
        return idCalificacion;
    }

    public void setIdCalificacion(Long idCalificacion) {
        if (idCalificacion == null || idCalificacion <= 0) {
            throw new IllegalArgumentException(
                    "El ID de la calificación es obligatorio."
            );
        }
        this.idCalificacion = idCalificacion;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El ID del usuario es obligatorio."
            );
        }
        this.idUsuario = idUsuario;
    }

    public BigDecimal getValorAnterior() {
        return valorAnterior;
    }

    public void setValorAnterior(BigDecimal valorAnterior) {
        this.valorAnterior = valorAnterior;
    }

    public BigDecimal getValorNuevo() {
        return valorNuevo;
    }

    public void setValorNuevo(BigDecimal valorNuevo) {
        this.valorNuevo = valorNuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio."
            );
        }

        if (motivo.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "El motivo no puede superar los 255 caracteres."
            );
        }

        this.motivo = motivo.trim();
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        if (fechaModificacion == null) {
            throw new IllegalArgumentException(
                    "La fecha de modificación es obligatoria."
            );
        }
        this.fechaModificacion = fechaModificacion;
    }
}
