
package com.example.modulodecalificaciones.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Calificacion {

    private BigDecimal puntaje;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaModificacion;
    private Actividad actividad;
    private InscripcionAlumno inscripcionAlumno;
    private String profesorResponsable;

    public Calificacion(
            BigDecimal puntaje,
            Actividad actividad,
            InscripcionAlumno inscripcionAlumno,
            String profesorResponsable
    ) {
        setPuntaje(puntaje, actividad);
        setActividad(actividad);
        setInscripcionAlumno(inscripcionAlumno);
        setProfesorResponsable(profesorResponsable);

        this.fechaRegistro = LocalDateTime.now();
        this.fechaModificacion = null;
    }

    public BigDecimal getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(
            BigDecimal puntaje,
            Actividad actividad
    ) {
        // NULL representa una calificación pendiente.
        if (puntaje != null) {
            if (puntaje.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "La calificación no puede ser negativa."
                );
            }

            if (actividad == null
                    || puntaje.compareTo(
                    actividad.getPuntajeMaximo()
            ) > 0) {
                throw new IllegalArgumentException(
                        "La calificación no puede superar el puntaje máximo."
                );
            }
        }

        this.puntaje = puntaje;
        this.fechaModificacion = LocalDateTime.now();
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public Actividad getActividad() {
        return actividad;
    }

    public void setActividad(Actividad actividad) {
        if (actividad == null) {
            throw new IllegalArgumentException(
                    "La calificación debe pertenecer a una actividad."
            );
        }

        this.actividad = actividad;
    }

    public InscripcionAlumno getInscripcionAlumno() {
        return inscripcionAlumno;
    }

    public void setInscripcionAlumno(
            InscripcionAlumno inscripcionAlumno
    ) {
        if (inscripcionAlumno == null) {
            throw new IllegalArgumentException(
                    "La calificación debe pertenecer a una inscripción."
            );
        }

        this.inscripcionAlumno = inscripcionAlumno;
    }

    public String getProfesorResponsable() {
        return profesorResponsable;
    }

    public void setProfesorResponsable(String profesorResponsable) {
        if (profesorResponsable == null
                || profesorResponsable.isBlank()) {
            throw new IllegalArgumentException(
                    "El profesor responsable es obligatorio."
            );
        }

        this.profesorResponsable = profesorResponsable.trim();
    }
}
