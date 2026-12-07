
package com.ric.ric.controller.calificaciones;

import com.ric.ric.model.calificaciones.Calificacion;
import com.ric.ric.model.calificaciones.CriterioEvaluacion;
import com.ric.ric.model.calificaciones.InscripcionAlumno;
import com.ric.ric.service.calificaciones.CalculoCalificacionService;

import java.math.BigDecimal;
import java.util.List;

public class ConsultaCalificacionesController {

    private final CalculoCalificacionService calculoService;

    public ConsultaCalificacionesController() {
        this.calculoService = new CalculoCalificacionService();
    }

    public BigDecimal consultarPromedioCriterio(
            CriterioEvaluacion criterio,
            InscripcionAlumno inscripcion,
            List<Calificacion> calificaciones
    ) {
        return calculoService.calcularPromedioCriterio(
                criterio,
                inscripcion,
                calificaciones
        );
    }
}
