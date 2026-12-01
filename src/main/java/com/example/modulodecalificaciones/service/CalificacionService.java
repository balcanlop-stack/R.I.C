package com.example.modulodecalificaciones.service;

import com.example.modulodecalificaciones.model.Actividad;
import com.example.modulodecalificaciones.model.Calificacion;
import com.example.modulodecalificaciones.model.InscripcionAlumno;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CalificacionService {

    private final ValidacionCalificacionService validador;

    public CalificacionService() {
        this.validador = new ValidacionCalificacionService();
    }

    public Calificacion registrarCalificacion(
            BigDecimal puntaje,
            Actividad actividad,
            InscripcionAlumno inscripcion,
            String profesorResponsable
    ) {
        validador.validarActividad(actividad);
        validador.validarPuntaje(puntaje, actividad);

        if (inscripcion == null) {
            throw new IllegalArgumentException(
                    "La inscripción del alumno es obligatoria."
            );
        }

        if (profesorResponsable == null
                || profesorResponsable.isBlank()) {
            throw new IllegalArgumentException(
                    "El profesor responsable es obligatorio."
            );
        }

        return new Calificacion(
                puntaje,
                actividad,
                inscripcion,
                profesorResponsable
        );
    }

    /**
     * Modifica una calificación existente.
     * La captura de la modificación histórica debe registrarse
     * mediante HistorialCalificacionService.
     */
    public void modificarCalificacion(
            Calificacion calificacion,
            BigDecimal nuevoPuntaje
    ) {
        validador.validarCalificacion(calificacion);

        validador.validarPuntaje(
                nuevoPuntaje,
                calificacion.getActividad()
        );

        calificacion.setPuntaje(
                nuevoPuntaje,
                calificacion.getActividad()
        );
    }

    public LocalDateTime obtenerFechaUltimaModificacion(
            Calificacion calificacion
    ) {
        if (calificacion == null) {
            throw new IllegalArgumentException(
                    "La calificación es obligatoria."
            );
        }

        return calificacion.getFechaModificacion();
    }
}