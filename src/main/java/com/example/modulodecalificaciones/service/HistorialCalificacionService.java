
package com.example.modulodecalificaciones.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistorialCalificacionService {

    private final List<CambioCalificacion> historial;

    public HistorialCalificacionService() {
        this.historial = new ArrayList<>();
    }

    public void registrarCambio(
            Long idCalificacion,
            BigDecimal valorAnterior,
            BigDecimal valorNuevo,
            String profesorResponsable,
            String motivo
    ) {
        if (idCalificacion == null || idCalificacion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de calificación es obligatorio."
            );
        }

        if (valorAnterior == null || valorNuevo == null) {
            throw new IllegalArgumentException(
                    "Los valores anterior y nuevo son obligatorios."
            );
        }

        if (profesorResponsable == null
                || profesorResponsable.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe identificarse al profesor responsable."
            );
        }

        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe indicarse el motivo de la modificación."
            );
        }

        CambioCalificacion cambio = new CambioCalificacion(
                idCalificacion,
                valorAnterior,
                valorNuevo,
                LocalDateTime.now(),
                profesorResponsable.trim(),
                motivo.trim()
        );

        historial.add(cambio);
    }

    public List<CambioCalificacion> consultarHistorial(
            Long idCalificacion
    ) {
        if (idCalificacion == null) {
            throw new IllegalArgumentException(
                    "El identificador es obligatorio."
            );
        }

        List<CambioCalificacion> resultado = new ArrayList<>();

        for (CambioCalificacion cambio : historial) {
            if (cambio.getIdCalificacion().equals(idCalificacion)) {
                resultado.add(cambio);
            }
        }

        return Collections.unmodifiableList(resultado);
    }

    public List<CambioCalificacion> consultarTodoElHistorial() {
        return Collections.unmodifiableList(
                new ArrayList<>(historial)
        );
    }

    // Clase interna para representar cada modificación.
    public static class CambioCalificacion {

        private final Long idCalificacion;
        private final BigDecimal valorAnterior;
        private final BigDecimal valorNuevo;
        private final LocalDateTime fechaModificacion;
        private final String profesorResponsable;
        private final String motivo;

        public CambioCalificacion(
                Long idCalificacion,
                BigDecimal valorAnterior,
                BigDecimal valorNuevo,
                LocalDateTime fechaModificacion,
                String profesorResponsable,
                String motivo
        ) {
            this.idCalificacion = idCalificacion;
            this.valorAnterior = valorAnterior;
            this.valorNuevo = valorNuevo;
            this.fechaModificacion = fechaModificacion;
            this.profesorResponsable = profesorResponsable;
            this.motivo = motivo;
        }

        public Long getIdCalificacion() {
            return idCalificacion;
        }

        public BigDecimal getValorAnterior() {
            return valorAnterior;
        }

        public BigDecimal getValorNuevo() {
            return valorNuevo;
        }

        public LocalDateTime getFechaModificacion() {
            return fechaModificacion;
        }

        public String getProfesorResponsable() {
            return profesorResponsable;
        }

        public String getMotivo() {
            return motivo;
        }
    }
}
