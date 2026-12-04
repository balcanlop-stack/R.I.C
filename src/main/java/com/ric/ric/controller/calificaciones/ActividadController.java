
package com.ric.ric.controller.calificaciones;

import com.ric.ric.model.calificaciones.Actividad;
import com.ric.ric.service.calificaciones.ValidacionCalificacionService;

public class ActividadController {

    private final ValidacionCalificacionService validador;

    public ActividadController() {
        this.validador = new ValidacionCalificacionService();
    }

    public void validarActividad(Actividad actividad) {
        validador.validarActividad(actividad);
    }
}
