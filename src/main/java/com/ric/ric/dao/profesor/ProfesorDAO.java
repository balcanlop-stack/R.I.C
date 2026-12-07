package com.ric.ric.dao.profesor;

import com.ric.ric.model.profesor.Profesor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ProfesorDAO {

    /**
     * Busca el perfil completo del profesor a partir de su id_usuario (usado tras iniciar sesión).
     */
    public Optional<Profesor> buscarPorIdUsuario(Connection conn, int idUsuario) throws SQLException {
        String sql = """
                SELECT p.id_profesor, p.id_usuario, p.numero_empleado,
                       u.nombre, u.correo, u.estado
                FROM profesores p
                INNER JOIN usuarios u ON p.id_usuario = u.id_usuario
                WHERE p.id_usuario = ? AND u.rol = 'PROFESOR'
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProfesor(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Busca el perfil completo del profesor a partir de su id_profesor.
     */
    public Optional<Profesor> buscarPorIdProfesor(Connection conn, int idProfesor) throws SQLException {
        String sql = """
                SELECT p.id_profesor, p.id_usuario, p.numero_empleado,
                       u.nombre, u.correo, u.estado
                FROM profesores p
                INNER JOIN usuarios u ON p.id_usuario = u.id_usuario
                WHERE p.id_profesor = ? AND u.rol = 'PROFESOR'
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProfesor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProfesor(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Verifica si ya existe otro usuario registrado con el mismo correo electrónico.
     */
    public boolean existeCorreoEnOtroUsuario(Connection conn, String correo, int idUsuarioExcluir) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE LOWER(TRIM(correo)) = LOWER(TRIM(?)) AND id_usuario <> ? LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setInt(2, idUsuarioExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Actualiza el nombre y correo institucional del profesor en la tabla usuarios.
     */
    public boolean actualizarDatosContacto(Connection conn, int idUsuario, String nombre, String correo) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ?, correo = ? WHERE id_usuario = ? AND rol = 'PROFESOR' AND estado = TRUE";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, correo);
            ps.setInt(3, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    private Profesor mapearProfesor(ResultSet rs) throws SQLException {
        return new Profesor(
                rs.getInt("id_profesor"),
                rs.getInt("id_usuario"),
                rs.getString("numero_empleado"),
                rs.getString("nombre"),
                rs.getString("correo"),
                rs.getBoolean("estado")
        );
    }
}