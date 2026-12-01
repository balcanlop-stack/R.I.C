
package com.example.modulodecalificaciones.controller;

import com.example.modulodecalificaciones.model.Actividad;
import com.example.modulodecalificaciones.model.Calificacion;
import com.example.modulodecalificaciones.model.InscripcionAlumno;
import com.example.modulodecalificaciones.service.CalificacionService;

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
