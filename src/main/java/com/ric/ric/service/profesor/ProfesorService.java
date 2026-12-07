package com.ric.ric.service.profesor;

import com.ric.ric.dao.profesor.ProfesorDAO;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.profesor.Profesor;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class ProfesorService {

    private static final Pattern PATRON_CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private final ProfesorDAO profesorDAO;

    public ProfesorService() {
        this.profesorDAO = new ProfesorDAO();
    }

    public ProfesorService(ProfesorDAO profesorDAO) {
        this.profesorDAO = profesorDAO;
    }

    /**
     * Obtiene y valida el perfil activo del profesor autenticado a partir de su id_usuario.
     */
    public Profesor obtenerPerfilPorUsuario(int idUsuario) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return obtenerPerfilPorUsuario(conn, idUsuario);
        }
    }

    public Profesor obtenerPerfilPorUsuario(Connection conn, int idUsuario) throws SQLException {
        validarConexion(conn);
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador de usuario no es válido.");
        }

        Profesor profesor = profesorDAO.buscarPorIdUsuario(conn, idUsuario)
                .orElseThrow(() -> new IllegalStateException("No se encontró un perfil de profesor asociado al usuario."));

        if (!profesor.isEstado()) {
            throw new SecurityException("La cuenta del profesor se encuentra inactiva.");
        }

        return profesor;
    }

    /**
     * Obtiene y valida el perfil activo del profesor por su id_profesor.
     */
    public Profesor obtenerPerfilPorId(int idProfesor) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return obtenerPerfilPorId(conn, idProfesor);
        }
    }

    public Profesor obtenerPerfilPorId(Connection conn, int idProfesor) throws SQLException {
        validarConexion(conn);
        if (idProfesor <= 0) {
            throw new IllegalArgumentException("El identificador del profesor no es válido.");
        }

        Profesor profesor = profesorDAO.buscarPorIdProfesor(conn, idProfesor)
                .orElseThrow(() -> new IllegalStateException("No se encontró el profesor especificado."));

        if (!profesor.isEstado()) {
            throw new SecurityException("La cuenta del profesor se encuentra inactiva.");
        }

        return profesor;
    }

    /**
     * Actualiza el nombre y correo del profesor activo sin modificar su número de empleado ni rol.
     */
    public Profesor actualizarPerfil(int idProfesor, String nuevoNombre, String nuevoCorreo) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return actualizarPerfil(conn, idProfesor, nuevoNombre, nuevoCorreo);
        }
    }

    public Profesor actualizarPerfil(Connection conn, int idProfesor, String nuevoNombre, String nuevoCorreo) throws SQLException {
        Profesor actual = obtenerPerfilPorId(conn, idProfesor);

        if (nuevoNombre == null || nuevoNombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del profesor es obligatorio.");
        }
        String nombreLimpio = nuevoNombre.trim();
        if (nombreLimpio.length() > 100) {
            throw new IllegalArgumentException("El nombre no puede exceder los 100 caracteres.");
        }

        if (nuevoCorreo == null || nuevoCorreo.isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        String correoLimpio = nuevoCorreo.trim().toLowerCase();
        if (correoLimpio.length() > 120 || !PATRON_CORREO.matcher(correoLimpio).matches()) {
            throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
        }

        if (profesorDAO.existeCorreoEnOtroUsuario(conn, correoLimpio, actual.getIdUsuario())) {
            throw new IllegalStateException("Ya existe otro usuario registrado con el correo: " + correoLimpio);
        }

        boolean actualizado = profesorDAO.actualizarDatosContacto(conn, actual.getIdUsuario(), nombreLimpio, correoLimpio);
        if (!actualizado) {
            throw new IllegalStateException("No fue posible actualizar los datos del perfil del profesor.");
        }

        actual.setNombre(nombreLimpio);
        actual.setCorreo(correoLimpio);
        return actual;
    }

    private void validarConexion(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no puede ser nula.");
        }
    }
}