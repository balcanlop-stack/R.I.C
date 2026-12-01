package com.example.modulodecalificaciones.service;

import com.example.modulodecalificaciones.model.Actividad;
import com.example.modulodecalificaciones.model.Calificacion;
import com.example.modulodecalificaciones.model.Periodo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ValidacionCalificacionService {

    public void validarActividad(Actividad actividad) {
        if (actividad == null) {
            throw new IllegalArgumentException(
                    "La actividad es obligatoria."
            );
        }

        if (actividad.getCriterio() == null) {
            throw new IllegalArgumentException(
                    "La actividad debe pertenecer a un criterio."
            );
        }

        if (actividad.getPuntajeMaximo() == null
                || actividad.getPuntajeMaximo()
                .compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El puntaje máximo debe ser mayor que cero."
            );
        }
    }

    public void validarPuntaje(
            BigDecimal puntaje,
            Actividad actividad
    ) {
        validarActividad(actividad);

        // null representa una calificación pendiente.
        if (puntaje == null) {
            return;
        }

        if (puntaje.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "La calificación no puede ser negativa."
            );
        }

        if (puntaje.compareTo(actividad.getPuntajeMaximo()) > 0) {
            throw new IllegalArgumentException(
                    "La calificación supera el puntaje máximo de la actividad."
            );
        }
    }

    public void validarPeriodoAbierto(Periodo periodo) {
        if (periodo == null) {
            throw new IllegalArgumentException(
                    "El periodo es obligatorio."
            );
        }

        if (periodo.isCerrado()) {
            throw new IllegalStateException(
                    "El periodo está cerrado. "
                            + "La captura ordinaria no está permitida."
            );
        }
    }

    public void validarFechaDentroDelPeriodo(
            LocalDate fecha,
            Periodo periodo
    ) {
        if (fecha == null || periodo == null) {
            throw new IllegalArgumentException(
                    "La fecha y el periodo son obligatorios."
            );
        }

        if (!periodo.contieneFecha(fecha)) {
            throw new IllegalArgumentException(
                    "La fecha está fuera del periodo escolar."
            );
        }
    }

    public void validarCalificacion(Calificacion calificacion) {
        if (calificacion == null) {
            throw new IllegalArgumentException(
                    "La calificación es obligatoria."
            );
        }

        validarActividad(calificacion.getActividad());

        validarPuntaje(
                calificacion.getPuntaje(),
                calificacion.getActividad()
        );

        if (calificacion.getInscripcionAlumno() == null) {
            throw new IllegalArgumentException(
                    "La calificación debe tener una inscripción."
            );
        }
    }
}