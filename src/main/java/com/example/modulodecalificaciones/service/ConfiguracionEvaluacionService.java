package com.example.modulodecalificaciones.service;

import com.example.modulodecalificaciones.model.CriterioEvaluacion;
import com.example.modulodecalificaciones.model.ConfiguracionEvaluacion;

import java.math.BigDecimal;
import java.util.List;

public class ConfiguracionEvaluacionService {

    private static final BigDecimal TOTAL_PONDERACION =
            new BigDecimal("100");

    public void validarPonderaciones(
            List<CriterioEvaluacion> criterios
    ) {
        if (criterios == null || criterios.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un criterio de evaluación."
            );
        }

        BigDecimal suma = BigDecimal.ZERO;

        for (CriterioEvaluacion criterio : criterios) {
            if (criterio == null) {
                throw new IllegalArgumentException(
                        "La configuración contiene un criterio inválido."
                );
            }

            suma = suma.add(criterio.getPonderacion());
        }

        if (suma.compareTo(TOTAL_PONDERACION) != 0) {
            throw new IllegalArgumentException(
                    "Las ponderaciones deben sumar exactamente 100%. "
                            + "Suma actual: " + suma + "%"
            );
        }
    }

    public void validarConfiguracion(
            ConfiguracionEvaluacion configuracion
    ) {
        if (configuracion == null) {
            throw new IllegalArgumentException(
                    "La configuración de evaluación es obligatoria."
            );
        }

        validarPonderaciones(configuracion.getCriterios());
    }
}