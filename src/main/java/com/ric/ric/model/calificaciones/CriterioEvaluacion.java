
package com.ric.ric.model.calificaciones;

import java.math.BigDecimal;

public class CriterioEvaluacion {

    private Long idCriterio;
    private Long idConfiguracion;
    private String nombre;
    private BigDecimal ponderacion;
    private String descripcion;

    // Constructor compatible con el código anterior.
    public CriterioEvaluacion(String nombre, BigDecimal ponderacion) {
        this(null, null, nombre, ponderacion, null);
    }

    // Constructor para crear un criterio asociado a una configuración.
    public CriterioEvaluacion(
            Long idConfiguracion,
            String nombre,
            BigDecimal ponderacion,
            String descripcion
    ) {
        this(null, idConfiguracion, nombre, ponderacion, descripcion);
    }

    // Constructor para recuperar un criterio existente de la base de datos.
    public CriterioEvaluacion(
            Long idCriterio,
            Long idConfiguracion,
            String nombre,
            BigDecimal ponderacion,
            String descripcion
    ) {
        setIdCriterio(idCriterio);
        setIdConfiguracion(idConfiguracion);
        setNombre(nombre);
        setPonderacion(ponderacion);
        setDescripcion(descripcion);
    }

    public Long getIdCriterio() {
        return idCriterio;
    }

    public void setIdCriterio(Long idCriterio) {
        if (idCriterio != null && idCriterio <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del criterio debe ser positivo."
            );
        }
        this.idCriterio = idCriterio;
    }

    public Long getIdConfiguracion() {
        return idConfiguracion;
    }

    public void setIdConfiguracion(Long idConfiguracion) {
        if (idConfiguracion != null && idConfiguracion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de configuración debe ser positivo."
            );
        }
        this.idConfiguracion = idConfiguracion;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion != null && descripcion.length() > 255) {
            throw new IllegalArgumentException(
                    "La descripción no puede superar los 255 caracteres."
            );
        }
        this.descripcion = descripcion;
    }
}
