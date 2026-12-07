package com.ric.ric.service.profesor;

import com.ric.ric.dao.profesor.AlumnoDAO;
import com.ric.ric.dao.profesor.GrupoDAO;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.profesor.Alumno;
import com.ric.ric.model.profesor.Grupo;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GrupoService {

    private final GrupoDAO grupoDAO;
    private final AlumnoDAO alumnoDAO;

    public GrupoService() {
        this.grupoDAO = new GrupoDAO();
        this.alumnoDAO = new AlumnoDAO();
    }

    public GrupoService(GrupoDAO grupoDAO, AlumnoDAO alumnoDAO) {
        this.grupoDAO = grupoDAO;
        this.alumnoDAO = alumnoDAO;
    }

    /**
     * Obtiene los grupos activos asignados por el director al profesor desde MySQL
     * utilizando la conexión oficial compartida (ConexionDB).
     */
    public List<Grupo> obtenerGruposPorProfesor(int idProfesor) throws SQLException {
        if (idProfesor <= 0) {
            throw new IllegalArgumentException("El identificador del profesor no es válido.");
        }
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return obtenerGruposPorProfesor(conn, idProfesor);
        }
    }

    /**
     * Sobrecarga que reutiliza una conexión activa existente.
     */
    public List<Grupo> obtenerGruposPorProfesor(Connection conn, int idProfesor) throws SQLException {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no puede ser nula.");
        }
        if (idProfesor <= 0) {
            throw new IllegalArgumentException("El identificador del profesor no es válido.");
        }
        return grupoDAO.listarGruposPorProfesor(conn, idProfesor);
    }

    /**
     * Obtiene la lista oficial de alumnos activos del grupo usando ConexionDB,
     * validando primero que el grupo esté asignado por el director al profesor.
     */
    public List<Alumno> obtenerAlumnosPorGrupo(int idProfesor, int idGrupo) throws SQLException {
        if (idProfesor <= 0 || idGrupo <= 0) {
            throw new IllegalArgumentException("Los identificadores de profesor y grupo deben ser válidos.");
        }
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return obtenerAlumnosPorGrupo(conn, idProfesor, idGrupo);
        }
    }

    /**
     * Sobrecarga que reutiliza una conexión activa existente.
     */
    public List<Alumno> obtenerAlumnosPorGrupo(Connection conn, int idProfesor, int idGrupo) throws SQLException {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no puede ser nula.");
        }
        if (idProfesor <= 0 || idGrupo <= 0) {
            throw new IllegalArgumentException("Los identificadores de profesor y grupo deben ser válidos.");
        }

        boolean asignado = grupoDAO.perteneceGrupoAProfesor(conn, idProfesor, idGrupo);
        if (!asignado) {
            throw new SecurityException("El grupo seleccionado no está asignado actualmente al profesor.");
        }

        return alumnoDAO.listarAlumnosPorGrupo(conn, idGrupo);
    }

    // --- Métodos de respaldo en memoria para mantener compatibilidad con GruposController ---

    public List<Grupo> obtenerGrupos() {
        List<Grupo> grupos = new ArrayList<>();
        grupos.add(new Grupo(1, "1° A"));
        grupos.add(new Grupo(2, "2° B"));
        grupos.add(new Grupo(3, "3° C"));
        return grupos;
    }

    public List<Alumno> obtenerAlumnosPorGrupo(int idGrupo) {
        List<Alumno> alumnos = new ArrayList<>();

        if (idGrupo == 1) {
            alumnos.add(new Alumno("001", "Alumno de prueba 1", 1));
            alumnos.add(new Alumno("002", "Alumno de prueba 2", 1));
            alumnos.add(new Alumno("003", "Alumno de prueba 3", 1));
        } else if (idGrupo == 2) {
            alumnos.add(new Alumno("004", "Alumno de prueba 4", 2));
            alumnos.add(new Alumno("005", "Alumno de prueba 5", 2));
        } else if (idGrupo == 3) {
            alumnos.add(new Alumno("006", "Alumno de prueba 6", 3));
        }

        return alumnos;
    }
}