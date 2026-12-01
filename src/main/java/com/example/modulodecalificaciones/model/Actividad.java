
package com.example.modulodecalificaciones.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Actividad {

    private String nombre;
    private String descripcion;
    private BigDecimal puntajeMaximo;
    private LocalDate fechaRegistro;
    private CriterioEvaluacion criterio;

    public Actividad(
            String nombre,
            String descripcion,
            BigDecimal puntajeMaximo,
            LocalDate fechaRegistro,
            CriterioEvaluacion criterio
    ) {
        setNombre(nombre);
        setDescripcion(descripcion);
        setPuntajeMaximo(puntajeMaximo);
        setFechaRegistro(fechaRegistro);
        setCriterio(criterio);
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

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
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
}
