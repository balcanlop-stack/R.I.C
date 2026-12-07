
package com.ric.ric.dao.calificaciones;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.calificaciones.Actividad;
import com.ric.ric.model.calificaciones.Calificacion;
import com.ric.ric.model.calificaciones.CriterioEvaluacion;
import com.ric.ric.model.calificaciones.InscripcionAlumno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CalificacionDAOImpl implements CalificacionDAO {

    private static final String SELECT_BASE = """
            SELECT
                c.id_calificacion,
                c.puntaje,
                c.fecha_registro,
                c.fecha_modificacion,
                c.id_usuario_responsable,

                a.id_actividad,
                a.nombre AS nombre_actividad,
                a.descripcion AS descripcion_actividad,
                a.puntaje_maximo,
                a.fecha_registro AS fecha_actividad,
                a.estado AS estado_actividad,

                ce.id_criterio,
                ce.id_configuracion,
                ce.nombre AS nombre_criterio,
                ce.ponderacion,
                ce.descripcion AS descripcion_criterio,

                ag.id_alumno_grupo,
                ag.id_alumno,
                ag.id_grupo,
                ag.fecha_asignacion,
                ag.fecha_retiro,
                ag.estado AS estado_inscripcion

            FROM calificaciones c
            INNER JOIN actividades a
                ON c.id_actividad = a.id_actividad
            INNER JOIN criterios_evaluacion ce
                ON a.id_criterio = ce.id_criterio
            INNER JOIN alumnos_grupos ag
                ON c.id_alumno_grupo = ag.id_alumno_grupo
            """;

    // ---------------------------------------------------------
    // MÉTODOS ORIGINALES: ADMINISTRAN SU PROPIA CONEXIÓN
    // ---------------------------------------------------------

    @Override
    public Calificacion guardar(Calificacion calificacion) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return guardar(conn, calificacion);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar la calificación.", e);
        }
    }

    @Override
    public Optional<Calificacion> buscarPorId(Long id) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return buscarPorId(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la calificación.", e);
        }
    }

    @Override
    public List<Calificacion> listarTodos() {
        List<Calificacion> lista = new ArrayList<>();

        String sql = SELECT_BASE + """
                ORDER BY c.id_calificacion
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearCalificacion(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las calificaciones.", e);
        }

        return lista;
    }

    @Override
    public boolean actualizar(Calificacion calificacion) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return actualizar(conn, calificacion);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar la calificación.", e);
        }
    }

    @Override
    public boolean eliminar(Long id) {
        throw new UnsupportedOperationException(
                "No se permite eliminar físicamente una calificación. "
                        + "Debe conservarse su historial.");
    }

    @Override
    public List<Calificacion> buscarPorInscripcion(Long idInscripcion) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return buscarPorInscripcion(conn, idInscripcion);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar las calificaciones por inscripción.",
                    e);
        }
    }

    @Override
    public List<Calificacion> buscarPorActividad(Long idActividad) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return buscarPorActividad(conn, idActividad);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar las calificaciones por actividad.",
                    e);
        }
    }

    // ---------------------------------------------------------
    // MÉTODOS PARA TRANSACCIONES: NO CIERRAN LA CONEXIÓN
    // ---------------------------------------------------------

    @Override
    public Calificacion guardar(
            Connection conn, Calificacion calificacion)
            throws SQLException {

        validarConexion(conn);
        validarCalificacion(calificacion);

        String sql = """
                INSERT INTO calificaciones (
                    id_actividad,
                    id_alumno_grupo,
                    puntaje,
                    fecha_registro,
                    id_usuario_responsable
                ) VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1,
                    calificacion.getActividad().getIdActividad());

            ps.setLong(2,
                    calificacion.getInscripcionAlumno().getId());

            ps.setBigDecimal(3, calificacion.getPuntaje());

            ps.setTimestamp(4,
                    Timestamp.valueOf(calificacion.getFechaRegistro()));

            ps.setLong(5, calificacion.getIdUsuarioResponsable());

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "No se pudo registrar la calificación.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "No se obtuvo el ID de la calificación.");
                }

                calificacion.setIdCalificacion(rs.getLong(1));
            }
        }

        return calificacion;
    }

    @Override
    public Optional<Calificacion> buscarPorId(
            Connection conn, Long id) throws SQLException {

        validarConexion(conn);

        if (id == null || id <= 0) {
            return Optional.empty();
        }

        String sql = SELECT_BASE + """
                WHERE c.id_calificacion = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCalificacion(rs));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public boolean actualizar(
            Connection conn, Calificacion calificacion)
            throws SQLException {

        validarConexion(conn);
        validarCalificacion(calificacion);

        if (calificacion.getIdCalificacion() == null
                || calificacion.getIdCalificacion() <= 0) {
            throw new IllegalArgumentException(
                    "Se requiere un ID de calificación válido.");
        }

        String sql = """
                UPDATE calificaciones
                SET puntaje = ?,
                    fecha_modificacion = CURRENT_TIMESTAMP
                WHERE id_calificacion = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, calificacion.getPuntaje());
            ps.setLong(2, calificacion.getIdCalificacion());

            boolean actualizado = ps.executeUpdate() > 0;

            if (actualizado) {
                calificacion.setFechaModificacion(
                        LocalDateTime.now());
            }

            return actualizado;
        }
    }

    @Override
    public List<Calificacion> buscarPorInscripcion(
            Connection conn, Long idInscripcion)
            throws SQLException {

        validarConexion(conn);

        List<Calificacion> lista = new ArrayList<>();

        String sql = SELECT_BASE + """
                WHERE c.id_alumno_grupo = ?
                ORDER BY c.id_actividad
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idInscripcion);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCalificacion(rs));
                }
            }
        }

        return lista;
    }

    @Override
    public List<Calificacion> buscarPorActividad(
            Connection conn, Long idActividad)
            throws SQLException {

        validarConexion(conn);

        List<Calificacion> lista = new ArrayList<>();

        String sql = SELECT_BASE + """
                WHERE c.id_actividad = ?
                ORDER BY c.id_alumno_grupo
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idActividad);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCalificacion(rs));
                }
            }
        }

        return lista;
    }

    // ---------------------------------------------------------
    // MAPEO DE RESULTADOS
    // ---------------------------------------------------------

    private Calificacion mapearCalificacion(ResultSet rs)
            throws SQLException {

        CriterioEvaluacion criterio = new CriterioEvaluacion(
                rs.getLong("id_criterio"),
                rs.getLong("id_configuracion"),
                rs.getString("nombre_criterio"),
                rs.getBigDecimal("ponderacion"),
                rs.getString("descripcion_criterio")
        );

        Actividad actividad = new Actividad(
                rs.getString("nombre_actividad"),
                rs.getString("descripcion_actividad"),
                rs.getBigDecimal("puntaje_maximo"),
                rs.getTimestamp("fecha_actividad").toLocalDateTime(),
                criterio
        );

        actividad.setIdActividad(rs.getLong("id_actividad"));
        actividad.setActiva(
                rs.getInt("estado_actividad") == 1);

        Date fechaAsignacion = rs.getDate("fecha_asignacion");
        Date fechaRetiro = rs.getDate("fecha_retiro");

        InscripcionAlumno inscripcion = new InscripcionAlumno(
                rs.getLong("id_alumno_grupo"),
                rs.getLong("id_alumno"),
                rs.getLong("id_grupo"),
                fechaAsignacion.toLocalDate(),
                fechaRetiro != null
                        ? fechaRetiro.toLocalDate() : null,
                rs.getBoolean("estado_inscripcion")
        );

        Calificacion calificacion = new Calificacion(
                rs.getBigDecimal("puntaje"),
                actividad,
                inscripcion,
                rs.getLong("id_usuario_responsable")
        );

        calificacion.setIdCalificacion(
                rs.getLong("id_calificacion"));

        calificacion.setFechaRegistro(
                rs.getTimestamp("fecha_registro")
                        .toLocalDateTime());

        Timestamp modificacion =
                rs.getTimestamp("fecha_modificacion");

        calificacion.setFechaModificacion(
                modificacion != null
                        ? modificacion.toLocalDateTime() : null);

        return calificacion;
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

    private void validarCalificacion(Calificacion calificacion) {

        if (calificacion == null) {
            throw new IllegalArgumentException(
                    "La calificación no puede ser nula.");
        }

        if (calificacion.getActividad() == null
                || calificacion.getActividad().getIdActividad() == null) {
            throw new IllegalArgumentException(
                    "La actividad debe estar registrada.");
        }

        if (calificacion.getInscripcionAlumno() == null
                || calificacion.getInscripcionAlumno().getId() == null) {
            throw new IllegalArgumentException(
                    "La inscripción del alumno debe estar registrada.");
        }

        if (calificacion.getIdUsuarioResponsable() == null
                || calificacion.getIdUsuarioResponsable() <= 0) {
            throw new IllegalArgumentException(
                    "El usuario responsable es obligatorio.");
        }
    }
}
