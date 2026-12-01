
package com.example.modulodecalificaciones.controller;

import com.example.modulodecalificaciones.model.Actividad;
import com.example.modulodecalificaciones.service.ValidacionCalificacionService;

public class ActividadController {

    private final ValidacionCalificacionService validador;

    public ActividadController() {
        this.validador = new ValidacionCalificacionService();
    }

    public void validarActividad(Actividad actividad) {
        validador.validarActividad(actividad);
    }
}
