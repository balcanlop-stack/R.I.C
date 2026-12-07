package com.ric.ric.dao.profesor;

import com.ric.ric.model.profesor.Alumno;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAO {

    /**
     * Lista únicamente los alumnos activos actualmente inscritos en un grupo.
     * Solo lectura: el profesor no registra ni modifica alumnos.
     */
    public List<Alumno> listarAlumnosPorGrupo(Connection conn, int idGrupo) throws SQLException {
        String sql = """
                SELECT a.id_alumno,
                       a.matricula,
                       a.nombres,
                       a.apellidos,
                       a.fecha_nacimiento,
                       a.estado,
                       ag.id_grupo
                FROM alumnos a
                INNER JOIN alumnos_grupos ag ON a.id_alumno = ag.id_alumno
                WHERE ag.id_grupo = ?
                  AND ag.estado = TRUE
                  AND ag.fecha_retiro IS NULL
                  AND a.estado = TRUE
                ORDER BY a.apellidos ASC, a.nombres ASC
                """;

        List<Alumno> alumnos = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrupo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date fechaSql = rs.getDate("fecha_nacimiento");
                    LocalDate fechaNacimiento = (fechaSql != null) ? fechaSql.toLocalDate() : null;

                    alumnos.add(new Alumno(
                            rs.getInt("id_alumno"),
                            rs.getString("matricula"),
                            rs.getString("nombres"),
                            rs.getString("apellidos"),
                            fechaNacimiento,
                            rs.getBoolean("estado"),
                            rs.getInt("id_grupo")
                    ));
                }
            }
        }
        return alumnos;
    }
}