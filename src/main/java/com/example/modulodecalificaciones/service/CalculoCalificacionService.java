package com.example.modulodecalificaciones.service;

import com.example.modulodecalificaciones.model.Actividad;
import com.example.modulodecalificaciones.model.Calificacion;
import com.example.modulodecalificaciones.model.CriterioEvaluacion;
import com.example.modulodecalificaciones.model.InscripcionAlumno;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public class CalculoCalificacionService {

    private static final BigDecimal CIEN =
            new BigDecimal("100");

    private static final int ESCALA_INTERNA = 10;

    /**
     * Calcula el promedio porcentual de las actividades calificadas
     * que pertenecen al criterio y a la inscripción indicados.
     *
     * Devuelve null si no existen calificaciones registradas.
     */
    public BigDecimal calcularPromedioCriterio(
            CriterioEvaluacion criterio,
            InscripcionAlumno inscripcion,
            List<Calificacion> calificaciones
    ) {
        if (criterio == null || inscripcion == null
                || calificaciones == null) {
            throw new IllegalArgumentException(
                    "Los datos para calcular el criterio son obligatorios."
            );
        }

        BigDecimal sumaPorcentajes = BigDecimal.ZERO;
        int actividadesCalificadas = 0;

        for (Calificacion calificacion : calificaciones) {

            if (calificacion == null
                    || calificacion.getPuntaje() == null) {
                continue;
            }

            if (!mismaInscripcion(
                    calificacion.getInscripcionAlumno(), inscripcion)) {
                continue;
            }

            Actividad actividad = calificacion.getActividad();

            if (actividad == null
                    || actividad.getCriterio() != criterio) {
                continue;
            }

            BigDecimal porcentaje = calificacion.getPuntaje()
                    .multiply(CIEN)
                    .divide(
                            actividad.getPuntajeMaximo(),
                            ESCALA_INTERNA,
                            RoundingMode.HALF_UP
                    );

            sumaPorcentajes = sumaPorcentajes.add(porcentaje);
            actividadesCalificadas++;
        }

        if (actividadesCalificadas == 0) {
            return null;
        }

        return sumaPorcentajes.divide(
                BigDecimal.valueOf(actividadesCalificadas),
                ESCALA_INTERNA,
                RoundingMode.HALF_UP
        );
    }

    /**
     * Calcula la aportación del criterio al resultado del periodo.
     * No sustituye el cálculo definitivo entre versiones.
     */
    public BigDecimal calcularAportacionCriterio(
            CriterioEvaluacion criterio,
            BigDecimal promedioPorcentual
    ) {
        if (criterio == null) {
            throw new IllegalArgumentException(
                    "El criterio es obligatorio."
            );
        }

        if (promedioPorcentual == null) {
            return null;
        }

        if (promedioPorcentual.compareTo(BigDecimal.ZERO) < 0
                || promedioPorcentual.compareTo(CIEN) > 0) {
            throw new IllegalArgumentException(
                    "El promedio debe estar entre 0 y 100."
            );
        }

        return promedioPorcentual
                .multiply(criterio.getPonderacion())
                .divide(CIEN, ESCALA_INTERNA, RoundingMode.HALF_UP);
    }

    private boolean mismaInscripcion(
            InscripcionAlumno primera,
            InscripcionAlumno segunda
    ) {
        if (primera == null || segunda == null) {
            return false;
        }

        if (primera == segunda) {
            return true;
        }

        return primera.getId() != null
                && Objects.equals(primera.getId(), segunda.getId());
    }
}