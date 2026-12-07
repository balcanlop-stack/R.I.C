package com.ric.ric.dao.profesor;

import com.ric.ric.model.profesor.Materia;
import com.ric.ric.model.profesor.MateriaAsignada;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MateriaDAO {

    private static final int ESTADO_CATALOGO_ACTIVA = 1;
    private static final int ESTADO_ASIGNACION_ACTIVA = 2;

    /**
     * Lista todas las materias activas del catálogo general compartido.
     */
    public List<Materia> listarCatalogoActivo(Connection conn) throws SQLException {
        String sql = """
                SELECT id_materia, nombre, descripcion, id_usuario_registro, estado
                FROM materias
                WHERE estado = ?
                ORDER BY nombre ASC
                """;

        List<Materia> materias = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ESTADO_CATALOGO_ACTIVA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    materias.add(new Materia(
                            rs.getInt("id_materia"),
                            rs.getString("nombre"),
                            rs.getString("descripcion"),
                            rs.getInt("id_usuario_registro"),
                            rs.getInt("estado") == ESTADO_CATALOGO_ACTIVA
                    ));
                }
            }
        }
        return materias;
    }

    /**
     * Verifica si ya existe una materia en el catálogo con el mismo nombre (sin importar mayúsculas/espacios).
     */
    public boolean existeMateriaPorNombre(Connection conn, String nombre) throws SQLException {
        String sql = "SELECT 1 FROM materias WHERE LOWER(TRIM(nombre)) = LOWER(TRIM(?)) LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Verifica que el usuario exista, esté activo y tenga el rol 'PROFESOR' antes de registrar una materia.
     */
    public boolean esUsuarioProfesorActivo(Connection conn, int idUsuario) throws SQLException {
        String sql = """
                SELECT 1
                FROM usuarios u
                INNER JOIN profesores p ON u.id_usuario = p.id_usuario
                WHERE u.id_usuario = ?
                  AND u.rol = 'PROFESOR'
                  AND u.estado = TRUE
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Registra una nueva materia en el catálogo general (materias) y devuelve su id_materia generado.
     */
    public int registrarMateriaEnCatalogo(Connection conn, Materia materia) throws SQLException {
        String sql = """
                INSERT INTO materias (nombre, descripcion, id_usuario_registro, estado)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, materia.getNombre().trim());
            if (materia.getDescripcion() == null || materia.getDescripcion().isBlank()) {
                ps.setNull(2, java.sql.Types.VARCHAR);
            } else {
                ps.setString(2, materia.getDescripcion().trim());
            }
            ps.setInt(3, materia.getIdUsuarioRegistro());
            ps.setInt(4, ESTADO_CATALOGO_ACTIVA);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    materia.setIdMateria(idGenerado);
                    materia.setEstado(true);
                    return idGenerado;
                }
            }
        }
        throw new SQLException("No se pudo obtener el identificador generado para la nueva materia.");
    }

    /**
     * Solo lectura: consulta las materias activas asignadas por el director a un profesor en un grupo.
     */
    public List<MateriaAsignada> listarMateriasAsignadasPorGrupo(Connection conn, int idProfesor, int idGrupo) throws SQLException {
        String sql = """
                SELECT ma.id_materia_asignada,
                       ma.id_asignacion,
                       ad.id_grupo,
                       g.nombre AS nombre_grupo,
                       ma.id_materia,
                       m.nombre AS nombre_materia,
                       m.descripcion AS descripcion_materia,
                       ma.fecha_asignacion,
                       ma.fecha_fin,
                       ma.estado
                FROM materias_asignadas ma
                INNER JOIN asignaciones_docentes ad ON ma.id_asignacion = ad.id_asignacion
                INNER JOIN grupos g ON ad.id_grupo = g.id_grupo
                INNER JOIN materias m ON ma.id_materia = m.id_materia
                WHERE ad.id_profesor = ?
                  AND ad.id_grupo = ?
                  AND ad.estado = ?
                  AND (ad.fecha_fin IS NULL OR ad.fecha_fin >= CURDATE())
                  AND ma.estado = ?
                  AND (ma.fecha_fin IS NULL OR ma.fecha_fin >= CURDATE())
                  AND m.estado = ?
                  AND g.estado = TRUE
                ORDER BY m.nombre ASC
                """;

        List<MateriaAsignada> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProfesor);
            ps.setInt(2, idGrupo);
            ps.setInt(3, ESTADO_ASIGNACION_ACTIVA);
            ps.setInt(4, ESTADO_ASIGNACION_ACTIVA);
            ps.setInt(5, ESTADO_CATALOGO_ACTIVA);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMateriaAsignada(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Valida si el profesor tiene asignada activamente esa materia (id_materia_asignada) por el director.
     */
    public boolean perteneceMateriaAsignadaAProfesor(Connection conn, int idProfesor, int idMateriaAsignada) throws SQLException {
        String sql = """
                SELECT 1
                FROM materias_asignadas ma
                INNER JOIN asignaciones_docentes ad ON ma.id_asignacion = ad.id_asignacion
                INNER JOIN materias m ON ma.id_materia = m.id_materia
                WHERE ad.id_profesor = ?
                  AND ma.id_materia_asignada = ?
                  AND ad.estado = ?
                  AND (ad.fecha_fin IS NULL OR ad.fecha_fin >= CURDATE())
                  AND ma.estado = ?
                  AND (ma.fecha_fin IS NULL OR ma.fecha_fin >= CURDATE())
                  AND m.estado = ?
                LIMIT 1
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProfesor);
            ps.setInt(2, idMateriaAsignada);
            ps.setInt(3, ESTADO_ASIGNACION_ACTIVA);
            ps.setInt(4, ESTADO_ASIGNACION_ACTIVA);
            ps.setInt(5, ESTADO_CATALOGO_ACTIVA);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private MateriaAsignada mapearMateriaAsignada(ResultSet rs) throws SQLException {
        Date fAsig = rs.getDate("fecha_asignacion");
        Date fFin = rs.getDate("fecha_fin");
        LocalDate fechaAsignacion = (fAsig != null) ? fAsig.toLocalDate() : null;
        LocalDate fechaFin = (fFin != null) ? fFin.toLocalDate() : null;

        return new MateriaAsignada(
                rs.getInt("id_materia_asignada"),
                rs.getInt("id_asignacion"),
                rs.getInt("id_grupo"),
                rs.getString("nombre_grupo"),
                rs.getInt("id_materia"),
                rs.getString("nombre_materia"),
                rs.getString("descripcion_materia"),
                fechaAsignacion,
                fechaFin,
                rs.getInt("estado")
        );
    }
}