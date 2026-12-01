
package com.example.modulodecalificaciones.controller;

import com.example.modulodecalificaciones.model.Calificacion;
import com.example.modulodecalificaciones.model.CriterioEvaluacion;
import com.example.modulodecalificaciones.model.InscripcionAlumno;
import com.example.modulodecalificaciones.service.CalculoCalificacionService;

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
