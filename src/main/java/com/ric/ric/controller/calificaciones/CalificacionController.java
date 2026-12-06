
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

    public Calificacion registrarCalificacion(
            BigDecimal puntaje,
            Actividad actividad,
            InscripcionAlumno inscripcion,
            String profesorResponsable
    ) {
        return calificacionService.registrarCalificacion(
                puntaje,
                actividad,
                inscripcion,
                profesorResponsable
        );
    }

    public void modificarCalificacion(
            Calificacion calificacion,
            BigDecimal nuevoPuntaje
    ) {
        calificacionService.modificarCalificacion(
                calificacion,
                nuevoPuntaje
        );
    }
}
