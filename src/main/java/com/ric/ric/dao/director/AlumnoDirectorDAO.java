package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.AlumnoDirector;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlumnoDirectorDAO {

    // =====================================================
    // CONSULTAS SQL
    // =====================================================

    private static final String INSERTAR =
            "INSERT INTO alumnos " +
                    "(matricula, nombres, apellidos, fecha_nacimiento, estado) " +
                    "VALUES (?, ?, ?, ?, ?)";

    private static final String BUSCAR_POR_ID =
            "SELECT * FROM alumnos WHERE id_alumno = ?";

    private static final String BUSCAR_POR_MATRICULA =
            "SELECT * FROM alumnos WHERE matricula = ?";

    private static final String LISTAR_TODOS =
            "SELECT * FROM alumnos ORDER BY apellidos, nombres";

    private static final String LISTAR_POR_ESTADO =
            "SELECT * FROM alumnos WHERE estado = ? " +
                    "ORDER BY apellidos, nombres";


    // =====================================================
    // REGISTRAR ALUMNO
    // =====================================================

    public AlumnoDirector guardar(AlumnoDirector alumno)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(
                                 INSERTAR,
                                 Statement.RETURN_GENERATED_KEYS)) {

                sentencia.setString(1, alumno.getMatricula());
                sentencia.setString(2, alumno.getNombres());
                sentencia.setString(3, alumno.getApellidos());

                if (alumno.getFechaNacimiento() != null) {
                    sentencia.setDate(
                            4,
                            Date.valueOf(alumno.getFechaNacimiento())
                    );
                } else {
                    sentencia.setNull(4, Types.DATE);
                }

                validarEstado(alumno.getEstado());
                sentencia.setInt(5, alumno.getEstado());

                sentencia.executeUpdate();

                try (ResultSet resultado = sentencia.getGeneratedKeys()) {

                    if (resultado.next()) {
                        alumno.setIdAlumno(resultado.getInt(1));
                    } else {
                        throw new SQLException(
                                "No se pudo obtener el ID del alumno."
                        );
                    }
                }
            }

            return buscarPorId(conexion, alumno.getIdAlumno())
                    .orElseThrow(() -> new SQLException(
                            "El alumno fue registrado, pero no pudo recuperarse."
                    ));
        }
    }


    // =====================================================
    // BUSCAR ALUMNO POR ID
    // =====================================================

    public Optional<AlumnoDirector> buscarPorId(int id)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return buscarPorId(conexion, id);
        }
    }

    public Optional<AlumnoDirector> buscarPorId(
            Connection conexion, int id) throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_ID)) {

            sentencia.setInt(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearAlumno(resultado));
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // BUSCAR ALUMNO POR MATRICULA
    // =====================================================

    public Optional<AlumnoDirector> buscarPorMatricula(
            String matricula) throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_MATRICULA)) {

            sentencia.setString(1, matricula);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearAlumno(resultado));
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // LISTAR TODOS LOS ALUMNOS
    // =====================================================

    public List<AlumnoDirector> listarTodos()
            throws SQLException {

        List<AlumnoDirector> alumnos = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                alumnos.add(mapearAlumno(resultado));
            }
        }

        return alumnos;
    }


    // =====================================================
    // LISTAR ALUMNOS POR ESTADO
    // =====================================================

    public List<AlumnoDirector> listarPorEstado(int estado)
            throws SQLException {

        validarEstado(estado);

        List<AlumnoDirector> alumnos = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_POR_ESTADO)) {

            sentencia.setInt(1, estado);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    alumnos.add(mapearAlumno(resultado));
                }
            }
        }

        return alumnos;
    }


    // =====================================================
    // MAPEAR RESULTADO SQL A OBJETO JAVA
    // =====================================================

    private AlumnoDirector mapearAlumno(ResultSet resultado)
            throws SQLException {

        AlumnoDirector alumno = new AlumnoDirector();

        alumno.setIdAlumno(resultado.getInt("id_alumno"));
        alumno.setMatricula(resultado.getString("matricula"));
        alumno.setNombres(resultado.getString("nombres"));
        alumno.setApellidos(resultado.getString("apellidos"));

        Date fechaNacimiento =
                resultado.getDate("fecha_nacimiento");

        if (fechaNacimiento != null) {
            alumno.setFechaNacimiento(
                    fechaNacimiento.toLocalDate()
            );
        }

        alumno.setEstado(resultado.getInt("estado"));

        Timestamp fechaRegistro =
                resultado.getTimestamp("fecha_registro");

        if (fechaRegistro != null) {
            alumno.setFechaRegistro(
                    fechaRegistro.toLocalDateTime()
            );
        }

        return alumno;
    }


    // =====================================================
    // VALIDAR ESTADO DEL ALUMNO
    // =====================================================

    private void validarEstado(int estado) throws SQLException {

        if (estado != AlumnoDirector.ACTIVO
                && estado != AlumnoDirector.BAJA_TEMPORAL
                && estado != AlumnoDirector.BAJA_DEFINITIVA) {

            throw new SQLException(
                    "El estado del alumno no es válido."
            );
        }
    }
}