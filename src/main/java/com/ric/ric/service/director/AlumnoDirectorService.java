package com.ric.ric.service.director;

import com.ric.ric.dao.director.AlumnoDirectorDAO;
import com.ric.ric.model.director.AlumnoDirector;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AlumnoDirectorService {

    private final AlumnoDirectorDAO alumnoDAO;

    // Límites establecidos en la base de datos
    private static final int MAX_MATRICULA = 30;
    private static final int MAX_NOMBRES = 100;
    private static final int MAX_APELLIDOS = 100;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public AlumnoDirectorService() {
        this.alumnoDAO = new AlumnoDirectorDAO();
    }

    public AlumnoDirectorService(AlumnoDirectorDAO alumnoDAO) {

        if (alumnoDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de alumnos no puede ser nulo."
            );
        }

        this.alumnoDAO = alumnoDAO;
    }


    // =====================================================
    // REGISTRAR ALUMNO
    // =====================================================

    public AlumnoDirector registrarAlumno(AlumnoDirector alumno)
            throws SQLException {

        validarAlumno(alumno);

        // Normalizar los datos
        alumno.setMatricula(alumno.getMatricula().trim());
        alumno.setNombres(alumno.getNombres().trim());
        alumno.setApellidos(alumno.getApellidos().trim());

        // Comprobar que la matrícula no esté registrada
        Optional<AlumnoDirector> existente =
                alumnoDAO.buscarPorMatricula(
                        alumno.getMatricula()
                );

        if (existente.isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un alumno registrado con esa matrícula."
            );
        }

        // Todo alumno nuevo se registra como activo
        alumno.setEstado(AlumnoDirector.ACTIVO);

        return alumnoDAO.guardar(alumno);
    }


    // =====================================================
    // BUSCAR ALUMNO POR ID
    // =====================================================

    public Optional<AlumnoDirector> buscarPorId(int id)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El ID del alumno debe ser mayor que cero."
            );
        }

        return alumnoDAO.buscarPorId(id);
    }


    // =====================================================
    // BUSCAR ALUMNO POR MATRÍCULA
    // =====================================================

    public Optional<AlumnoDirector> buscarPorMatricula(
            String matricula) throws SQLException {

        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException(
                    "La matrícula es obligatoria."
            );
        }

        matricula = matricula.trim();

        if (matricula.length() > MAX_MATRICULA) {
            throw new IllegalArgumentException(
                    "La matrícula no puede superar los 30 caracteres."
            );
        }

        return alumnoDAO.buscarPorMatricula(matricula);
    }


    // =====================================================
    // LISTAR TODOS LOS ALUMNOS
    // =====================================================

    public List<AlumnoDirector> listarAlumnos()
            throws SQLException {

        return alumnoDAO.listarTodos();
    }


    // =====================================================
    // LISTAR ALUMNOS POR ESTADO
    // =====================================================

    public List<AlumnoDirector> listarAlumnosPorEstado(
            boolean estado) throws SQLException {

        return alumnoDAO.listarPorEstado(estado);
    }


    // =====================================================
    // LISTAR ALUMNOS ACTIVOS
    // =====================================================

    public List<AlumnoDirector> listarAlumnosActivos()
            throws SQLException {

        return listarAlumnosPorEstado(AlumnoDirector.ACTIVO);
    }


    // =====================================================
    // LISTAR ALUMNOS INACTIVOS
    // =====================================================

    public List<AlumnoDirector> listarAlumnosInactivos()
            throws SQLException {

        return listarAlumnosPorEstado(AlumnoDirector.INACTIVO);
    }


    // =====================================================
    // VALIDAR INFORMACIÓN DEL ALUMNO
    // =====================================================

    private void validarAlumno(AlumnoDirector alumno) {

        if (alumno == null) {
            throw new IllegalArgumentException(
                    "Los datos del alumno no pueden estar vacíos."
            );
        }

        // Validar matrícula
        if (alumno.getMatricula() == null
                || alumno.getMatricula().isBlank()) {

            throw new IllegalArgumentException(
                    "La matrícula es obligatoria."
            );
        }

        if (alumno.getMatricula().trim().length() > MAX_MATRICULA) {
            throw new IllegalArgumentException(
                    "La matrícula no puede superar los 30 caracteres."
            );
        }

        // Validar nombres
        if (alumno.getNombres() == null
                || alumno.getNombres().isBlank()) {

            throw new IllegalArgumentException(
                    "Los nombres del alumno son obligatorios."
            );
        }

        if (alumno.getNombres().trim().length() > MAX_NOMBRES) {
            throw new IllegalArgumentException(
                    "Los nombres no pueden superar los 100 caracteres."
            );
        }

        // Validar apellidos
        if (alumno.getApellidos() == null
                || alumno.getApellidos().isBlank()) {

            throw new IllegalArgumentException(
                    "Los apellidos del alumno son obligatorios."
            );
        }

        if (alumno.getApellidos().trim().length() > MAX_APELLIDOS) {
            throw new IllegalArgumentException(
                    "Los apellidos no pueden superar los 100 caracteres."
            );
        }

        // Validar fecha de nacimiento
        if (alumno.getFechaNacimiento() != null
                && alumno.getFechaNacimiento().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de nacimiento no puede ser futura."
            );
        }
    }
}