
package com.example.modulodecalificaciones.model;

import java.time.LocalDate;

public class InscripcionAlumno {

    private Long id;
    private Long idAlumno;
    private Long idGrupo;
    private LocalDate fechaAsignacion;
    private LocalDate fechaRetiro;
    private boolean activa;

    public InscripcionAlumno(
            Long id,
            Long idAlumno,
            Long idGrupo,
            LocalDate fechaAsignacion,
            LocalDate fechaRetiro,
            boolean activa
    ) {
        setId(id);
        setIdAlumno(idAlumno);
        setIdGrupo(idGrupo);
        setFechaAsignacion(fechaAsignacion);
        setFechaRetiro(fechaRetiro);
        setActiva(activa);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de inscripción debe ser positivo."
            );
        }
        this.id = id;
    }

    public Long getIdAlumno() {
        return idAlumno;
    }

    public void setIdAlumno(Long idAlumno) {
        if (idAlumno == null || idAlumno <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del alumno es obligatorio."
            );
        }
        this.idAlumno = idAlumno;
    }

    public Long getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Long idGrupo) {
        if (idGrupo == null || idGrupo <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del grupo es obligatorio."
            );
        }
        this.idGrupo = idGrupo;
    }

    public LocalDate getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDate fechaAsignacion) {
        if (fechaAsignacion == null) {
            throw new IllegalArgumentException(
                    "La fecha de asignación es obligatoria."
            );
        }
        this.fechaAsignacion = fechaAsignacion;
    }

    public LocalDate getFechaRetiro() {
        return fechaRetiro;
    }

    public void setFechaRetiro(LocalDate fechaRetiro) {
        if (fechaRetiro != null
                && fechaAsignacion != null
                && fechaRetiro.isBefore(fechaAsignacion)) {
            throw new IllegalArgumentException(
                    "La fecha de retiro no puede ser anterior "
                            + "a la fecha de asignación."
            );
        }
        this.fechaRetiro = fechaRetiro;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public boolean perteneceAlGrupo(Long idGrupo) {
        return this.idGrupo.equals(idGrupo);
    }
}
