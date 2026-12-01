
package com.example.modulodecalificaciones.model;

import java.math.BigDecimal;

public class CriterioEvaluacion {

    private String nombre;
    private BigDecimal ponderacion;

    public CriterioEvaluacion(String nombre, BigDecimal ponderacion) {
        setNombre(nombre);
        setPonderacion(ponderacion);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del criterio es obligatorio."
            );
        }

        this.nombre = nombre.trim();
    }

    public BigDecimal getPonderacion() {
        return ponderacion;
    }

    public void setPonderacion(BigDecimal ponderacion) {
        if (ponderacion == null
                || ponderacion.compareTo(BigDecimal.ZERO) < 0
                || ponderacion.compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "La ponderación debe estar entre 0 y 100."
            );
        }

        this.ponderacion = ponderacion;
    }
}
