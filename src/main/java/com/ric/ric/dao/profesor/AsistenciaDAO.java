package com.ric.ric.dao.profesor;

import com.ric.ric.model.profesor.Asistencia;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AsistenciaDAO {

    /**
     * Registra o actualiza la asistencia de un alumno en una fecha específica
     * respetando la llave única uq_asistencia_alumno_fecha (id_alumno_grupo, fecha).
     */
    public void guardarOActualizar(Connection conn, Asistencia asistencia) throws SQLException {
        String sql = """
                INSERT INTO asistencias (id_alumno_grupo, fecha, estado, observaciones, id_usuario_registro)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    estado = VALUES(estado),
                    observaciones = VALUES(observaciones),
                    id_usuario_registro = VALUES(id_usuario_registro),
                    fecha_registro = CURRENT_TIMESTAMP
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, asistencia.getIdAlumnoGrupo());
            ps.setDate(2, Date.valueOf(asistencia.getFecha()));
            ps.setString(3, asistencia.getEstado().name());

            if (asistencia.getObservaciones() == null || asistencia.getObservaciones().isBlank()) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, asistencia.getObservaciones().trim());
            }

            ps.setInt(5, asistencia.getIdUsuarioRegistro());
            ps.executeUpdate();
        }
    }

    /**
     * Lista la asistencia de todos los alumnos activos de un grupo para una fecha dada.
     * Si algún alumno aún no tiene registro en esa fecha, devuelve su fila con idAsistencia = 0 y estado = null.
     */
    public List<Asistencia> listarPaseDeListaPorGrupoYFecha(Connection conn, int idGrupo, LocalDate fecha) throws SQLException {
        String sql = """
                SELECT ag.id_alumno_grupo, ag.id_grupo,
                       al.id_alumno, al.matricula,
                       CONCAT_WS(' ', al.nombre, al.apellido_paterno, al.apellido_materno) AS nombre_completo,
                       asi.id_asistencia, asi.fecha, asi.estado, asi.observaciones,
                       asi.id_usuario_registro, asi.fecha_registro
                FROM alumnos_grupos ag
                INNER JOIN alumnos al ON ag.id_alumno = al.id_alumno
                LEFT JOIN asistencias asi
                    ON asi.id_alumno_grupo = ag.id_alumno_grupo
                   AND asi.fecha = ?
                WHERE ag.id_grupo = ?
                  AND ag.estado = TRUE
                  AND al.estado = TRUE
                ORDER BY al.apellido_paterno, al.apellido_materno, al.nombre
                """;

        List<Asistencia> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt(2, idGrupo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Asistencia item = new Asistencia();
                    item.setIdAlumnoGrupo(rs.getInt("id_alumno_grupo"));
                    item.setIdGrupo(rs.getInt("id_grupo"));
                    item.setIdAlumno(rs.getInt("id_alumno"));
                    item.setMatricula(rs.getString("matricula"));
                    item.setNombreAlumno(rs.getString("nombre_completo"));

                    int idAsistencia = rs.getInt("id_asistencia");
                    item.setIdAsistencia(rs.wasNull() ? 0 : idAsistencia);

                    Date fechaSql = rs.getDate("fecha");
                    item.setFecha(fechaSql != null ? fechaSql.toLocalDate() : fecha);

                    String estadoStr = rs.getString("estado");
                    item.setEstado(estadoStr != null ? Asistencia.Estado.valueOf(estadoStr) : null);

                    item.setObservaciones(rs.getString("observaciones"));

                    int idUsuario = rs.getInt("id_usuario_registro");
                    item.setIdUsuarioRegistro(rs.wasNull() ? 0 : idUsuario);

                    Timestamp ts = rs.getTimestamp("fecha_registro");
                    if (ts != null) {
                        item.setFechaRegistro(ts.toLocalDateTime());
                    }

                    lista.add(item);
                }
            }
        }
        return lista;
    }

    /**
     * Consulta el historial de asistencias registradas de una inscripción (alumno en grupo) en un rango de fechas.
     */
    public List<Asistencia> listarHistorialPorAlumnoGrupo(
            Connection conn, int idAlumnoGrupo, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {

        String sql = """
                SELECT asi.id_asistencia, asi.id_alumno_grupo, asi.fecha, asi.estado,
                       asi.observaciones, asi.id_usuario_registro, asi.fecha_registro,
                       ag.id_grupo, al.id_alumno, al.matricula,
                       CONCAT_WS(' ', al.nombre, al.apellido_paterno, al.apellido_materno) AS nombre_completo
                FROM asistencias asi
                INNER JOIN alumnos_grupos ag ON asi.id_alumno_grupo = ag.id_alumno_grupo
                INNER JOIN alumnos al ON ag.id_alumno = al.id_alumno
                WHERE asi.id_alumno_grupo = ?
                  AND asi.fecha BETWEEN ? AND ?
                ORDER BY asi.fecha DESC
                """;

        List<Asistencia> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAlumnoGrupo);
            ps.setDate(2, Date.valueOf(fechaInicio));
            ps.setDate(3, Date.valueOf(fechaFin));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Asistencia item = new Asistencia();
                    item.setIdAsistencia(rs.getInt("id_asistencia"));
                    item.setIdAlumnoGrupo(rs.getInt("id_alumno_grupo"));
                    item.setIdGrupo(rs.getInt("id_grupo"));
                    item.setIdAlumno(rs.getInt("id_alumno"));
                    item.setMatricula(rs.getString("matricula"));
                    item.setNombreAlumno(rs.getString("nombre_completo"));
                    item.setFecha(rs.getDate("fecha").toLocalDate());
                    item.setEstado(Asistencia.Estado.valueOf(rs.getString("estado")));
                    item.setObservaciones(rs.getString("observaciones"));
                    item.setIdUsuarioRegistro(rs.getInt("id_usuario_registro"));

                    Timestamp ts = rs.getTimestamp("fecha_registro");
                    if (ts != null) {
                        item.setFechaRegistro(ts.toLocalDateTime());
                    }

                    lista.add(item);
                }
            }
        }
        return lista;
    }

    /**
     * Verifica que el id_alumno_grupo pertenezca activamente al grupo indicado.
     */
    public boolean perteneceInscripcionAGrupo(Connection conn, int idAlumnoGrupo, int idGrupo) throws SQLException {
        String sql = """
                SELECT 1
                FROM alumnos_grupos ag
                INNER JOIN alumnos al ON ag.id_alumno = al.id_alumno
                WHERE ag.id_alumno_grupo = ?
                  AND ag.id_grupo = ?
                  AND ag.estado = TRUE
                  AND al.estado = TRUE
                LIMIT 1
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAlumnoGrupo);
            ps.setInt(2, idGrupo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}