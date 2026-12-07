
package com.ric.ric.service.calificaciones;

import com.ric.ric.dao.calificaciones.CalificacionDAO;
import com.ric.ric.dao.calificaciones.CalificacionDAOImpl;
import com.ric.ric.dao.calificaciones.HistorialCalificacionDAO;
import com.ric.ric.dao.calificaciones.HistorialCalificacionDAOImpl;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.calificaciones.Actividad;
import com.ric.ric.model.calificaciones.Calificacion;
import com.ric.ric.model.calificaciones.HistorialCalificacion;
import com.ric.ric.model.calificaciones.InscripcionAlumno;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Objects;

public class CalificacionService {

    private final ValidacionCalificacionService validador;
    private final CalificacionDAO calificacionDAO;
    private final HistorialCalificacionDAO historialDAO;

    // Constructor principal.
    public CalificacionService() {
        this(
                new ValidacionCalificacionService(),
                new CalificacionDAOImpl(),
                new HistorialCalificacionDAOImpl()
        );
    }

    // Constructor para facilitar las pruebas.
    public CalificacionService(
            ValidacionCalificacionService validador,
            CalificacionDAO calificacionDAO,
            HistorialCalificacionDAO historialDAO) {

        if (validador == null
                || calificacionDAO == null
                || historialDAO == null) {
            throw new IllegalArgumentException(
                    "Las dependencias del servicio son obligatorias."
            );
        }

        this.validador = validador;
        this.calificacionDAO = calificacionDAO;
        this.historialDAO = historialDAO;
    }

    // =========================================================
    // REGISTRAR CALIFICACIÓN
    // =========================================================

    public Calificacion registrarCalificacion(
            BigDecimal puntaje,
            Actividad actividad,
            InscripcionAlumno inscripcion,
            Long idUsuarioResponsable) {

        validador.validarActividad(actividad);
        validador.validarPuntaje(puntaje, actividad);

        if (actividad.getIdActividad() == null
                || actividad.getIdActividad() <= 0) {
            throw new IllegalArgumentException(
                    "La actividad debe estar registrada."
            );
        }

        if (inscripcion == null
                || inscripcion.getId() == null
                || inscripcion.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Se requiere una inscripción registrada."
            );
        }

        if (idUsuarioResponsable == null
                || idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException(
                    "El usuario responsable es obligatorio."
            );
        }

        Calificacion calificacion = new Calificacion(
                puntaje,
                actividad,
                inscripcion,
                idUsuarioResponsable
        );

        try (Connection conn = ConexionDB.obtenerConexion()) {

            conn.setAutoCommit(false);

            try {
                calificacionDAO.guardar(conn, calificacion);

                conn.commit();

                return calificacion;

            } catch (SQLException | RuntimeException e) {
                revertirTransaccion(conn, e);
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo registrar la calificación.", e
            );
        }
    }

    // =========================================================
    // MODIFICAR CALIFICACIÓN Y GUARDAR HISTORIAL
    // =========================================================

    public void modificarCalificacion(
            Long idCalificacion,
            BigDecimal nuevoPuntaje,
            Long idUsuarioResponsable,
            String motivo) {

        // 1. Validar identificador.
        if (idCalificacion == null || idCalificacion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la calificación es obligatorio."
            );
        }

        // 2. Validar usuario responsable.
        if (idUsuarioResponsable == null
                || idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException(
                    "El usuario responsable es obligatorio."
            );
        }

        // 3. Validar motivo.
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                    "El motivo de modificación es obligatorio."
            );
        }

        if (motivo.length() > 255) {
            throw new IllegalArgumentException(
                    "El motivo no puede superar los 255 caracteres."
            );
        }

        // 4. Abrir conexión e iniciar transacción.
        try (Connection conn = ConexionDB.obtenerConexion()) {

            conn.setAutoCommit(false);

            try {

                // 5. Buscar la calificación existente.
                Calificacion calificacion = calificacionDAO
                        .buscarPorId(conn, idCalificacion)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No existe la calificación indicada."
                        ));

                // 6. Validar la calificación existente.
                validador.validarCalificacion(calificacion);

                // 7. Validar el nuevo puntaje.
                validador.validarPuntaje(
                        nuevoPuntaje,
                        calificacion.getActividad()
                );

                // 8. Conservar el valor anterior.
                BigDecimal valorAnterior = calificacion.getPuntaje();

                // 9. Evitar registrar cambios sin modificación real.
                boolean mismoValor =
                        Objects.equals(valorAnterior, nuevoPuntaje)
                                || (valorAnterior != null
                                && nuevoPuntaje != null
                                && valorAnterior.compareTo(nuevoPuntaje) == 0);

                if (mismoValor) {
                    conn.rollback();
                    return;
                }

                // 10. Asignar el nuevo puntaje.
                calificacion.setPuntaje(
                        nuevoPuntaje,
                        calificacion.getActividad()
                );

                // 11. Actualizar la calificación en MySQL.
                boolean actualizado =
                        calificacionDAO.actualizar(conn, calificacion);

                if (!actualizado) {
                    throw new SQLException(
                            "No se pudo actualizar la calificación."
                    );
                }

                // 12. Crear el registro del historial.
                HistorialCalificacion historial =
                        new HistorialCalificacion(
                                idCalificacion,
                                idUsuarioResponsable,
                                valorAnterior,
                                nuevoPuntaje,
                                motivo.trim()
                        );

                // 13. Guardar el historial en MySQL.
                historialDAO.guardar(conn, historial);

                // 14. Confirmar ambas operaciones.
                conn.commit();

            } catch (SQLException | RuntimeException e) {

                // Si falla la actualización o el historial,
                // se revierten ambas operaciones.
                revertirTransaccion(conn, e);

                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo modificar la calificación.", e
            );
        }
    }

    // =========================================================
    // CONSULTAR FECHA DE ÚLTIMA MODIFICACIÓN
    // =========================================================

    public LocalDateTime obtenerFechaUltimaModificacion(
            Calificacion calificacion) {

        if (calificacion == null) {
            throw new IllegalArgumentException(
                    "La calificación es obligatoria."
            );
        }

        return calificacion.getFechaModificacion();
    }

    // =========================================================
    // REVERSIÓN DE TRANSACCIONES
    // =========================================================

    private void revertirTransaccion(
            Connection conn,
            Exception errorOriginal) {

        try {
            conn.rollback();
        } catch (SQLException errorRollback) {
            errorOriginal.addSuppressed(errorRollback);
        }
    }
}
