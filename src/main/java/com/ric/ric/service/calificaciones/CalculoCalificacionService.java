
package com.ric.ric.service.calificaciones;

import com.ric.ric.model.calificaciones.Actividad;
import com.ric.ric.model.calificaciones.Calificacion;
import com.ric.ric.model.calificaciones.CriterioEvaluacion;
import com.ric.ric.model.calificaciones.InscripcionAlumno;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public class CalculoCalificacionService {

    private static final BigDecimal CIEN =
            new BigDecimal("100");

    private static final int ESCALA_INTERNA = 16;

    /*
     * Calcula el promedio porcentual de las actividades
     * calificadas que pertenecen al criterio y a la
     * inscripción indicados.
     *
     * Las actividades pendientes (null) no participan
     * en el promedio.
     *
     * Devuelve null si no existen actividades calificadas.
     */
    public BigDecimal calcularPromedioCriterio(
            CriterioEvaluacion criterio,
            InscripcionAlumno inscripcion,
            List<Calificacion> calificaciones
    ) {

        if (criterio == null
                || inscripcion == null
                || calificaciones == null) {

            throw new IllegalArgumentException(
                    "Los datos para calcular el criterio son obligatorios."
            );
        }

        if (criterio.getIdCriterio() == null) {
            throw new IllegalArgumentException(
                    "El criterio debe estar registrado."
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
                    calificacion.getInscripcionAlumno(),
                    inscripcion)) {
                continue;
            }

            Actividad actividad = calificacion.getActividad();

            if (actividad == null
                    || actividad.getCriterio() == null) {
                continue;
            }

            if (!mismoCriterio(
                    actividad.getCriterio(),
                    criterio)) {
                continue;
            }

            if (actividad.getPuntajeMaximo() == null
                    || actividad.getPuntajeMaximo()
                    .compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "El puntaje máximo de una actividad debe ser mayor que cero."
                );
            }

            if (calificacion.getPuntaje().compareTo(BigDecimal.ZERO) < 0
                    || calificacion.getPuntaje()
                    .compareTo(actividad.getPuntajeMaximo()) > 0) {

                throw new IllegalArgumentException(
                        "Existe una calificación fuera del rango permitido."
                );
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

        // Las actividades de un criterio tienen el mismo peso.
        return sumaPorcentajes.divide(
                BigDecimal.valueOf(actividadesCalificadas),
                ESCALA_INTERNA,
                RoundingMode.HALF_UP
        );
    }

    /*
     * Calcula la aportación ponderada del criterio.
     *
     * No representa todavía el cálculo definitivo
     * entre diferentes versiones de configuración.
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

        if (criterio.getPonderacion() == null
                || criterio.getPonderacion()
                .compareTo(BigDecimal.ZERO) < 0
                || criterio.getPonderacion()
                .compareTo(CIEN) > 0) {

            throw new IllegalArgumentException(
                    "La ponderación debe estar entre 0 y 100."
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
                .divide(
                        CIEN,
                        ESCALA_INTERNA,
                        RoundingMode.HALF_UP
                );
    }

    /*
     * Compara criterios mediante su identificador.
     */
    private boolean mismoCriterio(
            CriterioEvaluacion primero,
            CriterioEvaluacion segundo
    ) {

        if (primero == null || segundo == null) {
            return false;
        }

        return primero.getIdCriterio() != null
                && segundo.getIdCriterio() != null
                && Objects.equals(
                primero.getIdCriterio(),
                segundo.getIdCriterio()
        );
    }

    /*
     * Compara inscripciones mediante su identificador.
     */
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
                && Objects.equals(
                primera.getId(),
                segunda.getId()
        );
    }
}
