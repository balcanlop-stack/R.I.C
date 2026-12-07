
package com.ric.ric.dao.calificaciones;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.calificaciones.HistorialCalificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HistorialCalificacionDAOImpl
        implements HistorialCalificacionDAO {

    @Override
    public HistorialCalificacion guardar(
            HistorialCalificacion historial) {

        try (Connection conn = ConexionDB.obtenerConexion()) {
            return guardar(conn, historial);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar el historial de calificación.", e);
        }
    }

    @Override
    public HistorialCalificacion guardar(
            Connection conn, HistorialCalificacion historial)
            throws SQLException {

        validarConexion(conn);
        validarHistorial(historial);

        String sql = """
                INSERT INTO historial_calificaciones (
                    id_calificacion,
                    id_usuario,
                    valor_anterior,
                    valor_nuevo,
                    motivo,
                    fecha_modificacion
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, historial.getIdCalificacion());
            ps.setLong(2, historial.getIdUsuario());
            ps.setBigDecimal(3, historial.getValorAnterior());
            ps.setBigDecimal(4, historial.getValorNuevo());
            ps.setString(5, historial.getMotivo());

            ps.setTimestamp(6,
                    Timestamp.valueOf(historial.getFechaModificacion()));

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "No se pudo guardar el historial.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "No se obtuvo el ID del historial.");
                }

                historial.setIdHistorial(rs.getLong(1));
            }
        }

        return historial;
    }

    @Override
    public Optional<HistorialCalificacion> buscarPorId(
            Long idHistorial) {

        if (idHistorial == null || idHistorial <= 0) {
            return Optional.empty();
        }

        String sql = """
                SELECT *
                FROM historial_calificaciones
                WHERE id_historial = ?
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, idHistorial);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearHistorial(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar el historial.", e);
        }

        return Optional.empty();
    }

    @Override
    public List<HistorialCalificacion> buscarPorCalificacion(
            Long idCalificacion) {

        try (Connection conn = ConexionDB.obtenerConexion()) {
            return buscarPorCalificacion(conn, idCalificacion);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar el historial de la calificación.",
                    e);
        }
    }

    @Override
    public List<HistorialCalificacion> buscarPorCalificacion(
            Connection conn, Long idCalificacion)
            throws SQLException {

        validarConexion(conn);

        List<HistorialCalificacion> lista = new ArrayList<>();

        String sql = """
                SELECT *
                FROM historial_calificaciones
                WHERE id_calificacion = ?
                ORDER BY fecha_modificacion ASC, id_historial ASC
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idCalificacion);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearHistorial(rs));
                }
            }
        }

        return lista;
    }

    @Override
    public List<HistorialCalificacion> listarTodos() {

        List<HistorialCalificacion> lista = new ArrayList<>();

        String sql = """
                SELECT *
                FROM historial_calificaciones
                ORDER BY fecha_modificacion DESC, id_historial DESC
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearHistorial(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar el historial de calificaciones.", e);
        }

        return lista;
    }

    // ---------------------------------------------------------
    // MAPEO
    // ---------------------------------------------------------

    private HistorialCalificacion mapearHistorial(ResultSet rs)
            throws SQLException {

        HistorialCalificacion historial =
                new HistorialCalificacion(
                        rs.getLong("id_calificacion"),
                        rs.getLong("id_usuario"),
                        rs.getBigDecimal("valor_anterior"),
                        rs.getBigDecimal("valor_nuevo"),
                        rs.getString("motivo")
                );

        historial.setIdHistorial(
                rs.getLong("id_historial"));

        Timestamp fecha = rs.getTimestamp("fecha_modificacion");

        historial.setFechaModificacion(
                fecha.toLocalDateTime());

        return historial;
    }

    // ---------------------------------------------------------
    // VALIDACIONES
    // ---------------------------------------------------------

    private void validarConexion(Connection conn)
            throws SQLException {

        if (conn == null || conn.isClosed()) {
            throw new SQLException(
                    "La conexión a la base de datos no es válida.");
        }
    }

    private void validarHistorial(
            HistorialCalificacion historial) {

        if (historial == null) {
            throw new IllegalArgumentException(
                    "El historial no puede ser nulo.");
        }

        if (historial.getIdCalificacion() == null
                || historial.getIdCalificacion() <= 0) {
            throw new IllegalArgumentException(
                    "El ID de calificación es obligatorio.");
        }

        if (historial.getIdUsuario() == null
                || historial.getIdUsuario() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del usuario es obligatorio.");
        }

        if (historial.getMotivo() == null
                || historial.getMotivo().isBlank()) {
            throw new IllegalArgumentException(
                    "El motivo de modificación es obligatorio.");
        }

        if (historial.getFechaModificacion() == null) {
            throw new IllegalArgumentException(
                    "La fecha de modificación es obligatoria.");
        }
    }
}
