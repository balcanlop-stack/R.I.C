
package com.ric.ric.model.calificaciones;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Actividad {

    private Long idActividad;
    private String nombre;
    private String descripcion;
    private BigDecimal puntajeMaximo;
    private LocalDateTime fechaRegistro;
    private CriterioEvaluacion criterio;
    private boolean activa;

    public Actividad(
            String nombre,
            String descripcion,
            BigDecimal puntajeMaximo,
            LocalDateTime fechaRegistro,
            CriterioEvaluacion criterio
    ) {
        setNombre(nombre);
        setDescripcion(descripcion);
        setPuntajeMaximo(puntajeMaximo);
        setFechaRegistro(fechaRegistro);
        setCriterio(criterio);

        this.activa = true;
    }

    public Long getIdActividad() {
        return idActividad;
    }

    public void setIdActividad(Long idActividad) {
        if (idActividad != null && idActividad <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la actividad debe ser positivo."
            );
        }
        this.idActividad = idActividad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la actividad es obligatorio."
            );
        }
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPuntajeMaximo() {
        return puntajeMaximo;
    }

    public void setPuntajeMaximo(BigDecimal puntajeMaximo) {
        if (puntajeMaximo == null
                || puntajeMaximo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El puntaje máximo debe ser mayor que cero."
            );
        }
        this.puntajeMaximo = puntajeMaximo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException(
                    "La fecha de registro es obligatoria."
            );
        }
        this.fechaRegistro = fechaRegistro;
    }

    public CriterioEvaluacion getCriterio() {
        return criterio;
    }

    public void setCriterio(CriterioEvaluacion criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException(
                    "La actividad debe pertenecer a un criterio."
            );
        }
        this.criterio = criterio;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
