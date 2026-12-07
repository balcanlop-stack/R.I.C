package com.ric.ric.service.profesor;

import com.ric.ric.dao.profesor.AsistenciaDAO;
import com.ric.ric.dao.profesor.GrupoDAO;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.profesor.Asistencia;
import com.ric.ric.model.profesor.Profesor;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class AsistenciaService {

    private final AsistenciaDAO asistenciaDAO;
    private final GrupoDAO grupoDAO;
    private final ProfesorService profesorService;

    public AsistenciaService() {
        this.asistenciaDAO = new AsistenciaDAO();
        this.grupoDAO = new GrupoDAO();
        this.profesorService = new ProfesorService();
    }

    public AsistenciaService(AsistenciaDAO asistenciaDAO, GrupoDAO grupoDAO, ProfesorService profesorService) {
        this.asistenciaDAO = asistenciaDAO;
        this.grupoDAO = grupoDAO;
        this.profesorService = profesorService;
    }

    /**
     * Obtiene la plantilla de pase de lista de un grupo asignado al profesor en una fecha dada.
     */
    public List<Asistencia> obtenerPaseDeLista(int idProfesor, int idGrupo, LocalDate fecha) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return obtenerPaseDeLista(conn, idProfesor, idGrupo, fecha);
        }
    }

    public List<Asistencia> obtenerPaseDeLista(Connection conn, int idProfesor, int idGrupo, LocalDate fecha) throws SQLException {
        validarConexion(conn);
        validarParametrosGrupoYFecha(idProfesor, idGrupo, fecha);

        profesorService.obtenerPerfilPorId(conn, idProfesor);
        if (!grupoDAO.perteneceGrupoAProfesor(conn, idProfesor, idGrupo)) {
            throw new SecurityException("El grupo seleccionado no está asignado actualmente al profesor.");
        }

        return asistenciaDAO.listarPaseDeListaPorGrupoYFecha(conn, idGrupo, fecha);
    }

    /**
     * Guarda o actualiza de forma transaccional el pase de lista completo de un grupo en una fecha.
     */
    public void registrarPaseDeListaGrupal(
            int idProfesor, int idGrupo, LocalDate fecha, List<Asistencia> registros) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                registrarPaseDeListaGrupal(conn, idProfesor, idGrupo, fecha, registros);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                if (e instanceof RuntimeException runEx) {
                    throw runEx;
                }
                throw new SQLException("Error al guardar el pase de lista del grupo.", e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void registrarPaseDeListaGrupal(
            Connection conn, int idProfesor, int idGrupo, LocalDate fecha, List<Asistencia> registros) throws SQLException {
        validarConexion(conn);
        validarParametrosGrupoYFecha(idProfesor, idGrupo, fecha);

        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("No se puede registrar asistencia en una fecha futura.");
        }
        if (registros == null || registros.isEmpty()) {
            throw new IllegalArgumentException("La lista de asistencias a registrar no puede estar vacía.");
        }

        Profesor profesor = profesorService.obtenerPerfilPorId(conn, idProfesor);
        if (!grupoDAO.perteneceGrupoAProfesor(conn, idProfesor, idGrupo)) {
            throw new SecurityException("El grupo seleccionado no está asignado actualmente al profesor.");
        }

        // Conjunto para detectar inscripciones repetidas.
        Set<Integer> inscripcionesRegistradas = new HashSet<>();

// PRIMER CICLO: validar todos los registros.
        for (Asistencia item : registros) {

            if (item == null || item.getIdAlumnoGrupo() <= 0) {
                throw new IllegalArgumentException(
                        "Todos los registros deben tener una inscripción de alumno válida."
                );
            }

            // Evitar que un alumno aparezca más de una vez.
            if (!inscripcionesRegistradas.add(item.getIdAlumnoGrupo())) {
                throw new IllegalArgumentException(
                        "El mismo alumno aparece más de una vez en el pase de lista."
                );
            }

            if (item.getEstado() == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un estado de asistencia para cada alumno."
                );
            }

            if (item.getObservaciones() != null
                    && item.getObservaciones().trim().length() > 255) {
                throw new IllegalArgumentException(
                        "Las observaciones no pueden exceder los 255 caracteres."
                );
            }

            if (!asistenciaDAO.perteneceInscripcionAGrupo(
                    conn, item.getIdAlumnoGrupo(), idGrupo)) {
                throw new SecurityException(
                        "Uno de los alumnos no pertenece activamente al grupo seleccionado."
                );
            }
        }

// SEGUNDO CICLO: guardar los registros después de validarlos.
        for (Asistencia item : registros) {

            item.setFecha(fecha);
            item.setIdUsuarioRegistro(profesor.getIdUsuario());

            asistenciaDAO.guardarOActualizar(conn, item);
        }
    }

    /**
     * Consulta el historial de asistencias de un alumno dentro de un grupo asignado al profesor.
     */
    public List<Asistencia> consultarHistorialAlumno(
            int idProfesor, int idGrupo, int idAlumnoGrupo, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return consultarHistorialAlumno(conn, idProfesor, idGrupo, idAlumnoGrupo, fechaInicio, fechaFin);
        }
    }

    public List<Asistencia> consultarHistorialAlumno(
            Connection conn, int idProfesor, int idGrupo, int idAlumnoGrupo, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        validarConexion(conn);
        if (idProfesor <= 0 || idGrupo <= 0 || idAlumnoGrupo <= 0) {
            throw new IllegalArgumentException("Los identificadores de profesor, grupo e inscripción deben ser válidos.");
        }
        if (fechaInicio == null || fechaFin == null || fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("El rango de fechas de consulta no es válido.");
        }

        profesorService.obtenerPerfilPorId(conn, idProfesor);
        if (!grupoDAO.perteneceGrupoAProfesor(conn, idProfesor, idGrupo)) {
            throw new SecurityException("El grupo seleccionado no está asignado actualmente al profesor.");
        }
        if (!asistenciaDAO.perteneceInscripcionAGrupo(conn, idAlumnoGrupo, idGrupo)) {
            throw new SecurityException("El alumno indicado no pertenece activamente al grupo.");
        }

        return asistenciaDAO.listarHistorialPorAlumnoGrupo(conn, idAlumnoGrupo, fechaInicio, fechaFin);
    }

    private void validarParametrosGrupoYFecha(int idProfesor, int idGrupo, LocalDate fecha) {
        if (idProfesor <= 0 || idGrupo <= 0) {
            throw new IllegalArgumentException("Los identificadores de profesor y grupo deben ser válidos.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de asistencia es obligatoria.");
        }
    }

    private void validarConexion(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no puede ser nula.");
        }
    }
}