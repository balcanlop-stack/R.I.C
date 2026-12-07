package com.ric.ric.service.director;

import com.ric.ric.dao.director.AlumnoDirectorDAO;
import com.ric.ric.model.director.AlumnoDirector;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AlumnoDirectorService {

    private final AlumnoDirectorDAO alumnoDAO;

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

        Optional<AlumnoDirector> existente =
                alumnoDAO.buscarPorMatricula(
                        alumno.getMatricula().trim()
                );

        if (existente.isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un alumno registrado con esa matrícula."
            );
        }

        alumno.setMatricula(alumno.getMatricula().trim());
        alumno.setNombres(alumno.getNombres().trim());
        alumno.setApellidos(alumno.getApellidos().trim());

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

        return alumnoDAO.buscarPorMatricula(matricula.trim());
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

    public List<AlumnoDirector> listarAlumnosPorEstado(int estado)
            throws SQLException {

        if (estado != AlumnoDirector.ACTIVO
                && estado != AlumnoDirector.BAJA_TEMPORAL
                && estado != AlumnoDirector.BAJA_DEFINITIVA) {

            throw new IllegalArgumentException(
                    "El estado solicitado no es válido."
            );
        }

        return alumnoDAO.listarPorEstado(estado);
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

        // Validar nombres
        if (alumno.getNombres() == null
                || alumno.getNombres().isBlank()) {

            throw new IllegalArgumentException(
                    "Los nombres del alumno son obligatorios."
            );
        }

        // Validar apellidos
        if (alumno.getApellidos() == null
                || alumno.getApellidos().isBlank()) {

            throw new IllegalArgumentException(
                    "Los apellidos del alumno son obligatorios."
            );
        }

        // Validar fecha de nacimiento
        if (alumno.getFechaNacimiento() != null
                && alumno.getFechaNacimiento().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de nacimiento no puede ser futura."
            );
        }

        // Validar estado
        int estado = alumno.getEstado();

        if (estado != AlumnoDirector.ACTIVO
                && estado != AlumnoDirector.BAJA_TEMPORAL
                && estado != AlumnoDirector.BAJA_DEFINITIVA) {

            throw new IllegalArgumentException(
                    "El estado del alumno no es válido."
            );
        }
    }
}