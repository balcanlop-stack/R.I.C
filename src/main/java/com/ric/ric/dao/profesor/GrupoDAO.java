package com.ric.ric.dao.profesor;

import com.ric.ric.model.profesor.Grupo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GrupoDAO {

    private static final int ESTADO_ASIGNACION_ACTIVA = 2;

    /**
     * Obtiene los grupos activos asignados por el director a un profesor específico.
     */
    public List<Grupo> listarGruposPorProfesor(Connection conn, int idProfesor) throws SQLException {
        String sql = """
                SELECT g.id_grupo,
                       ad.id_asignacion,
                       g.id_grado,
                       gr.nombre AS nombre_grado,
                       g.id_ciclo,
                       ce.nombre AS nombre_ciclo,
                       ne.nombre AS nombre_nivel,
                       g.nombre AS nombre_grupo,
                       g.estado
                FROM asignaciones_docentes ad
                INNER JOIN grupos g ON ad.id_grupo = g.id_grupo
                INNER JOIN grados gr ON g.id_grado = gr.id_grado
                INNER JOIN niveles_educativos ne ON gr.id_nivel = ne.id_nivel
                INNER JOIN ciclos_escolares ce ON g.id_ciclo = ce.id_ciclo
                WHERE ad.id_profesor=?
                AND ad.estado=?
                AND ad.fecha_asignacion <= CURDATE()
                AND (ad.fecha_fin IS NULL OR ad.fecha_fin >= CURDATE())
                  AND g.estado = TRUE
                  AND ce.estado = TRUE
                ORDER BY ne.nombre, gr.nombre, g.nombre
                """;

        List<Grupo> grupos = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProfesor);
            ps.setInt(2, ESTADO_ASIGNACION_ACTIVA);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grupos.add(mapearGrupo(rs));
                }
            }
        }
        return grupos;
    }

    /**
     * Verifica si el profesor tiene una asignación activa para el grupo indicado.
     */
    public boolean perteneceGrupoAProfesor(Connection conn, int idProfesor, int idGrupo) throws SQLException {
        String sql = """
                SELECT 1
                FROM asignaciones_docentes ad
                INNER JOIN grupos g ON ad.id_grupo = g.id_grupo
                WHERE ad.id_profesor=? AND ad.id_grupo=? AND ad.estado=?
                AND ad.fecha_asignacion <= CURDATE()
                AND (ad.fecha_fin IS NULL OR ad.fecha_fin >= CURDATE())
                  AND g.estado = TRUE
                LIMIT 1
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProfesor);
            ps.setInt(2, idGrupo);
            ps.setInt(3, ESTADO_ASIGNACION_ACTIVA);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Grupo mapearGrupo(ResultSet rs) throws SQLException {
        return new Grupo(
                rs.getInt("id_grupo"),
                rs.getInt("id_asignacion"),
                rs.getInt("id_grado"),
                rs.getString("nombre_grado"),
                rs.getInt("id_ciclo"),
                rs.getString("nombre_ciclo"),
                rs.getString("nombre_nivel"),
                rs.getString("nombre_grupo"),
                rs.getBoolean("estado")
        );
    }
}
