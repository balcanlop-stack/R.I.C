
package com.ric.ric.model.calificaciones;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Calificacion {

    private Long idCalificacion;
    private BigDecimal puntaje;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaModificacion;
    private Actividad actividad;
    private InscripcionAlumno inscripcionAlumno;
    private Long idUsuarioResponsable;

    public Calificacion(
            BigDecimal puntaje,
            Actividad actividad,
            InscripcionAlumno inscripcionAlumno,
            Long idUsuarioResponsable
    ) {
        setActividad(actividad);
        setInscripcionAlumno(inscripcionAlumno);
        setIdUsuarioResponsable(idUsuarioResponsable);

        this.idCalificacion = null;
        this.fechaRegistro = LocalDateTime.now();
        this.fechaModificacion = null;

        setPuntaje(puntaje, actividad);

        // Una calificación nueva todavía no tiene modificaciones.
        this.fechaModificacion = null;
    }

    public Long getIdCalificacion() {
        return idCalificacion;
    }

    public void setIdCalificacion(Long idCalificacion) {
        if (idCalificacion != null && idCalificacion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de calificación debe ser positivo."
            );
        }

        this.idCalificacion = idCalificacion;
    }

    public BigDecimal getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(
            BigDecimal puntaje,
            Actividad actividad
    ) {
        if (actividad == null) {
            throw new IllegalArgumentException(
                    "La actividad es obligatoria."
            );
        }

        if (puntaje != null) {

            if (puntaje.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "El puntaje no puede ser negativo."
                );
            }

            if (puntaje.compareTo(actividad.getPuntajeMaximo()) > 0) {
                throw new IllegalArgumentException(
                        "El puntaje no puede superar el máximo de la actividad."
                );
            }
        }

        this.puntaje = puntaje;
        this.fechaModificacion = LocalDateTime.now();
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

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(
            LocalDateTime fechaModificacion
    ) {
        this.fechaModificacion = fechaModificacion;
    }

    public Actividad getActividad() {
        return actividad;
    }

    public void setActividad(Actividad actividad) {
        if (actividad == null) {
            throw new IllegalArgumentException(
                    "La actividad es obligatoria."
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
                    "La inscripción del alumno es obligatoria."
            );
        }

        this.inscripcionAlumno = inscripcionAlumno;
    }

    public Long getIdUsuarioResponsable() {
        return idUsuarioResponsable;
    }

    public void setIdUsuarioResponsable(Long idUsuarioResponsable) {
        if (idUsuarioResponsable == null || idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException(
                    "El usuario responsable debe tener un ID válido."
            );
        }

        this.idUsuarioResponsable = idUsuarioResponsable;
    }
}
