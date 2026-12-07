
package com.ric.ric.controller.calificaciones;

import com.ric.ric.model.calificaciones.Actividad;
import com.ric.ric.model.calificaciones.Calificacion;
import com.ric.ric.model.calificaciones.InscripcionAlumno;
import com.ric.ric.service.calificaciones.CalificacionService;

import java.math.BigDecimal;

public class CalificacionController {

    private final CalificacionService calificacionService;

    public CalificacionController() {
        this.calificacionService = new CalificacionService();
    }

    // ================================================
    // REGISTRAR CALIFICACIÓN
    // ================================================

    public Calificacion registrarCalificacion(
            BigDecimal puntaje,
            Actividad actividad,
            InscripcionAlumno inscripcion,
            Long idUsuarioResponsable
    ) {

        return calificacionService.registrarCalificacion(
                puntaje,
                actividad,
                inscripcion,
                idUsuarioResponsable
        );
    }

    // ================================================
    // MODIFICAR CALIFICACIÓN
    // ================================================

    public void modificarCalificacion(
            Long idCalificacion,
            BigDecimal nuevoPuntaje,
            Long idUsuarioResponsable,
            String motivo
    ) {

        calificacionService.modificarCalificacion(
                idCalificacion,
                nuevoPuntaje,
                idUsuarioResponsable,
                motivo
        );
    }

    // ================================================
    // MODIFICAR UTILIZANDO EL OBJETO CALIFICACIÓN
    // ================================================

    public void modificarCalificacion(
            Calificacion calificacion,
            BigDecimal nuevoPuntaje,
            Long idUsuarioResponsable,
            String motivo
    ) {

        if (calificacion == null
                || calificacion.getIdCalificacion() == null) {

            throw new IllegalArgumentException(
                    "La calificación debe estar registrada."
            );
        }

        modificarCalificacion(
                calificacion.getIdCalificacion(),
                nuevoPuntaje,
                idUsuarioResponsable,
                motivo
        );
    }
}
