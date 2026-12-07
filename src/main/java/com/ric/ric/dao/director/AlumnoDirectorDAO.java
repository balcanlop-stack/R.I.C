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

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlumnoDirectorDAO {

    // =====================================================
    // CONSULTAS SQL
    // =====================================================

    private static final String INSERTAR =
            """
            INSERT INTO alumnos
            (matricula, nombres, apellidos,
             fecha_nacimiento, estado)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String BUSCAR_POR_ID =
            """
            SELECT *
            FROM alumnos
            WHERE id_alumno = ?
            """;

    private static final String BUSCAR_POR_MATRICULA =
            """
            SELECT *
            FROM alumnos
            WHERE matricula = ?
            """;

    private static final String LISTAR_TODOS =
            """
            SELECT *
            FROM alumnos
            ORDER BY apellidos, nombres
            """;

    private static final String LISTAR_POR_ESTADO =
            """
            SELECT *
            FROM alumnos
            WHERE estado = ?
            ORDER BY apellidos, nombres
            """;


    // =====================================================
    // CONSULTAS SQL PARA MODIFICACIONES
    // =====================================================

    private static final String BUSCAR_POR_ID_PARA_ACTUALIZAR =
            """
            SELECT *
            FROM alumnos
            WHERE id_alumno = ?
            FOR UPDATE
            """;

    private static final String MODIFICAR_DATOS_PERSONALES =
            """
            UPDATE alumnos
            SET matricula = ?,
                nombres = ?,
                apellidos = ?,
                fecha_nacimiento = ?
            WHERE id_alumno = ?
            """;

    private static final String EXISTE_MATRICULA_DUPLICADA =
            """
            SELECT id_alumno
            FROM alumnos
            WHERE matricula = ?
              AND id_alumno <> ?
            LIMIT 1
            """;

    private static final String CAMBIAR_ESTADO =
            """
            UPDATE alumnos
            SET estado = ?
            WHERE id_alumno = ?
              AND estado = ?
            """;


    // =====================================================
    // CONSULTAS SQL PARA INSCRIPCIONES
    // =====================================================

    private static final String TIENE_INSCRIPCIONES_ACTIVAS =
            """
            SELECT id_alumno_grupo
            FROM alumnos_grupos
            WHERE id_alumno = ?
              AND estado = TRUE
              AND fecha_retiro IS NULL
            LIMIT 1
            """;

    private static final String BLOQUEAR_INSCRIPCIONES_ACTIVAS =
            """
            SELECT id_alumno_grupo, fecha_asignacion
            FROM alumnos_grupos
            WHERE id_alumno = ?
              AND estado = TRUE
              AND fecha_retiro IS NULL
            ORDER BY id_alumno_grupo
            FOR UPDATE
            """;

    private static final String CERRAR_INSCRIPCIONES_ACTIVAS =
            """
            UPDATE alumnos_grupos
            SET fecha_retiro = ?,
                estado = FALSE
            WHERE id_alumno = ?
              AND estado = TRUE
              AND fecha_retiro IS NULL
              AND fecha_asignacion <= ?
            """;


    // =====================================================
    // REGISTRAR ALUMNO
    // =====================================================

    public AlumnoDirector guardar(AlumnoDirector alumno)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(
                                 INSERTAR,
                                 Statement.RETURN_GENERATED_KEYS)) {

                sentencia.setString(
                        1,
                        alumno.getMatricula()
                );

                sentencia.setString(
                        2,
                        alumno.getNombres()
                );

                sentencia.setString(
                        3,
                        alumno.getApellidos()
                );

                if (alumno.getFechaNacimiento() != null) {

                    sentencia.setDate(
                            4,
                            Date.valueOf(
                                    alumno.getFechaNacimiento()
                            )
                    );

                } else {

                    sentencia.setNull(
                            4,
                            Types.DATE
                    );
                }

                sentencia.setBoolean(
                        5,
                        alumno.getEstado()
                );

                int filasAfectadas =
                        sentencia.executeUpdate();

                if (filasAfectadas != 1) {

                    throw new SQLException(
                            "No se pudo registrar el alumno."
                    );
                }

                try (ResultSet resultado =
                             sentencia.getGeneratedKeys()) {

                    if (resultado.next()) {

                        alumno.setIdAlumno(
                                resultado.getInt(1)
                        );

                    } else {

                        throw new SQLException(
                                "No se pudo obtener "
                                        + "el ID del alumno."
                        );
                    }
                }
            }

            return buscarPorId(
                    conexion,
                    alumno.getIdAlumno()
            ).orElseThrow(
                    () -> new SQLException(
                            "El alumno fue registrado, "
                                    + "pero no pudo recuperarse."
                    )
            );
        }
    }


    // =====================================================
    // BUSCAR ALUMNO POR ID
    // =====================================================

    public Optional<AlumnoDirector> buscarPorId(
            int id)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion,
                    id
            );
        }
    }


    // =====================================================
    // BUSCAR ALUMNO CON CONEXION EXISTENTE
    // =====================================================

    public Optional<AlumnoDirector> buscarPorId(
            Connection conexion,
            int id)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_ID
                     )) {

            sentencia.setInt(
                    1,
                    id
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearAlumno(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // BUSCAR ALUMNO POR MATRICULA
    // =====================================================

    public Optional<AlumnoDirector> buscarPorMatricula(
            String matricula)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_MATRICULA
                     )) {

            sentencia.setString(
                    1,
                    matricula
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearAlumno(resultado)
                    );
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

        List<AlumnoDirector> alumnos =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_TODOS
                     );

             ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                alumnos.add(
                        mapearAlumno(resultado)
                );
            }
        }

        return alumnos;
    }


    // =====================================================
    // LISTAR ALUMNOS POR ESTADO
    // =====================================================

    public List<AlumnoDirector> listarPorEstado(
            boolean estado)
            throws SQLException {

        List<AlumnoDirector> alumnos =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_POR_ESTADO
                     )) {

            sentencia.setBoolean(
                    1,
                    estado
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                while (resultado.next()) {

                    alumnos.add(
                            mapearAlumno(resultado)
                    );
                }
            }
        }

        return alumnos;
    }


    // =====================================================
    // BUSCAR Y BLOQUEAR ALUMNO PARA ACTUALIZACION
    // =====================================================

    public Optional<AlumnoDirector> buscarPorIdParaActualizar(
            Connection conexion,
            int idAlumno)
            throws SQLException {

        validarTransaccion(conexion);

        validarIdAlumno(idAlumno);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_ID_PARA_ACTUALIZAR
                     )) {

            sentencia.setInt(
                    1,
                    idAlumno
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearAlumno(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // MODIFICAR DATOS PERSONALES
    //
    // No modifica el estado ni la fecha de registro.
    // =====================================================

    public boolean modificarDatosPersonales(
            Connection conexion,
            int idAlumno,
            String matricula,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento)
            throws SQLException {

        validarTransaccion(conexion);

        validarIdAlumno(idAlumno);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             MODIFICAR_DATOS_PERSONALES
                     )) {

            sentencia.setString(
                    1,
                    matricula
            );

            sentencia.setString(
                    2,
                    nombres
            );

            sentencia.setString(
                    3,
                    apellidos
            );

            if (fechaNacimiento != null) {

                sentencia.setDate(
                        4,
                        Date.valueOf(fechaNacimiento)
                );

            } else {

                sentencia.setNull(
                        4,
                        Types.DATE
                );
            }

            sentencia.setInt(
                    5,
                    idAlumno
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // COMPROBAR MATRICULA DUPLICADA
    // =====================================================

    public boolean existeMatriculaDuplicada(
            Connection conexion,
            String matricula,
            int idAlumnoExcluir)
            throws SQLException {

        validarTransaccion(conexion);

        validarIdAlumno(idAlumnoExcluir);

        if (matricula == null || matricula.isBlank()) {

            throw new IllegalArgumentException(
                    "La matrícula es obligatoria."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             EXISTE_MATRICULA_DUPLICADA
                     )) {

            sentencia.setString(
                    1,
                    matricula
            );

            sentencia.setInt(
                    2,
                    idAlumnoExcluir
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // CAMBIAR ESTADO DEL ALUMNO
    //
    // TRUE  = ACTIVO
    // FALSE = INACTIVO
    // =====================================================

    public boolean cambiarEstado(
            Connection conexion,
            int idAlumno,
            boolean estadoActual,
            boolean nuevoEstado)
            throws SQLException {

        validarTransaccion(conexion);

        validarIdAlumno(idAlumno);

        if (estadoActual == nuevoEstado) {

            throw new IllegalArgumentException(
                    "El estado actual y el nuevo "
                            + "no pueden ser iguales."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             CAMBIAR_ESTADO
                     )) {

            sentencia.setBoolean(
                    1,
                    nuevoEstado
            );

            sentencia.setInt(
                    2,
                    idAlumno
            );

            sentencia.setBoolean(
                    3,
                    estadoActual
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // COMPROBAR INSCRIPCIONES ACTIVAS
    // =====================================================

    public boolean tieneInscripcionesActivas(
            int idAlumno)
            throws SQLException {

        validarIdAlumno(idAlumno);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return consultarInscripcionesActivas(
                    conexion,
                    idAlumno,
                    false
            );
        }
    }


    // =====================================================
    // COMPROBAR INSCRIPCIONES ACTIVAS EN TRANSACCION
    // =====================================================

    public boolean tieneInscripcionesActivas(
            Connection conexion,
            int idAlumno)
            throws SQLException {

        validarTransaccion(conexion);

        validarIdAlumno(idAlumno);

        return consultarInscripcionesActivas(
                conexion,
                idAlumno,
                true
        );
    }


    // =====================================================
    // EJECUTAR CONSULTA DE INSCRIPCIONES ACTIVAS
    // =====================================================

    private boolean consultarInscripcionesActivas(
            Connection conexion,
            int idAlumno,
            boolean bloquear)
            throws SQLException {

        String consulta =
                TIENE_INSCRIPCIONES_ACTIVAS;

        if (bloquear) {

            consulta += " FOR UPDATE";
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    idAlumno
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // CERRAR AUTOMATICAMENTE INSCRIPCIONES ACTIVAS
    //
    // Debe ejecutarse despues de bloquear al alumno.
    //
    // No elimina inscripciones.
    // No modifica calificaciones ni asistencias.
    // No confirma ni revierte la transaccion.
    //
    // Devuelve el numero de inscripciones cerradas.
    // =====================================================

    public int cerrarInscripcionesActivas(
            Connection conexion,
            int idAlumno,
            LocalDate fechaRetiro)
            throws SQLException {

        validarTransaccion(conexion);

        validarIdAlumno(idAlumno);

        validarFechaRetiro(fechaRetiro);

        int inscripcionesEsperadas =
                bloquearYValidarInscripcionesActivas(
                        conexion,
                        idAlumno,
                        fechaRetiro
                );

        // Si no existen inscripciones activas,
        // el alumno puede continuar con su baja.

        if (inscripcionesEsperadas == 0) {

            return 0;
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             CERRAR_INSCRIPCIONES_ACTIVAS
                     )) {

            sentencia.setDate(
                    1,
                    Date.valueOf(fechaRetiro)
            );

            sentencia.setInt(
                    2,
                    idAlumno
            );

            sentencia.setDate(
                    3,
                    Date.valueOf(fechaRetiro)
            );

            int inscripcionesCerradas =
                    sentencia.executeUpdate();

            // Comprobar que se cerraron todas las
            // inscripciones previamente identificadas.

            if (inscripcionesCerradas
                    != inscripcionesEsperadas) {

                throw new SQLException(
                        "No se pudieron cerrar todas "
                                + "las inscripciones activas "
                                + "del alumno."
                );
            }

            // Verificacion adicional.

            if (tieneInscripcionesActivas(
                    conexion,
                    idAlumno)) {

                throw new SQLException(
                        "El alumno todavía tiene "
                                + "inscripciones activas."
                );
            }

            return inscripcionesCerradas;
        }
    }


    // =====================================================
    // BLOQUEAR Y VALIDAR INSCRIPCIONES ACTIVAS
    //
    // Verifica que la fecha de retiro no sea anterior
    // a la fecha de asignacion de ninguna inscripcion.
    // =====================================================

    private int bloquearYValidarInscripcionesActivas(
            Connection conexion,
            int idAlumno,
            LocalDate fechaRetiro)
            throws SQLException {

        int totalInscripciones = 0;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BLOQUEAR_INSCRIPCIONES_ACTIVAS
                     )) {

            sentencia.setInt(
                    1,
                    idAlumno
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                while (resultado.next()) {

                    int idInscripcion =
                            resultado.getInt(
                                    "id_alumno_grupo"
                            );

                    Date fechaAsignacionSQL =
                            resultado.getDate(
                                    "fecha_asignacion"
                            );

                    if (fechaAsignacionSQL == null) {

                        throw new SQLException(
                                "La inscripción "
                                        + idInscripcion
                                        + " no tiene una fecha "
                                        + "de asignación válida."
                        );
                    }

                    LocalDate fechaAsignacion =
                            fechaAsignacionSQL.toLocalDate();

                    if (fechaRetiro.isBefore(
                            fechaAsignacion)) {

                        throw new IllegalArgumentException(
                                "La fecha de retiro no puede "
                                        + "ser anterior a la fecha "
                                        + "de asignación de la "
                                        + "inscripción "
                                        + idInscripcion
                                        + "."
                        );
                    }

                    totalInscripciones++;
                }
            }
        }

        return totalInscripciones;
    }


    // =====================================================
    // VALIDAR FECHA DE RETIRO
    // =====================================================

    private void validarFechaRetiro(
            LocalDate fechaRetiro) {

        if (fechaRetiro == null) {

            throw new IllegalArgumentException(
                    "La fecha de retiro es obligatoria."
            );
        }

        if (fechaRetiro.isAfter(
                LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de retiro "
                            + "no puede ser futura."
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIFICADOR DEL ALUMNO
    // =====================================================

    private void validarIdAlumno(
            int idAlumno) {

        if (idAlumno <= 0) {

            throw new IllegalArgumentException(
                    "El ID del alumno debe ser "
                            + "mayor que cero."
            );
        }
    }


    // =====================================================
    // VALIDAR TRANSACCION
    // =====================================================

    private void validarTransaccion(
            Connection conexion)
            throws SQLException {

        if (conexion == null
                || conexion.isClosed()) {

            throw new SQLException(
                    "Se requiere una conexión válida."
            );
        }

        if (conexion.getAutoCommit()) {

            throw new SQLException(
                    "La operación requiere "
                            + "una transacción activa."
            );
        }
    }


    // =====================================================
    // MAPEAR RESULTADO SQL A OBJETO JAVA
    // =====================================================

    private AlumnoDirector mapearAlumno(
            ResultSet resultado)
            throws SQLException {

        AlumnoDirector alumno =
                new AlumnoDirector();

        alumno.setIdAlumno(
                resultado.getInt("id_alumno")
        );

        alumno.setMatricula(
                resultado.getString("matricula")
        );

        alumno.setNombres(
                resultado.getString("nombres")
        );

        alumno.setApellidos(
                resultado.getString("apellidos")
        );

        Date fechaNacimiento =
                resultado.getDate("fecha_nacimiento");

        if (fechaNacimiento != null) {

            alumno.setFechaNacimiento(
                    fechaNacimiento.toLocalDate()
            );
        }

        alumno.setEstado(
                resultado.getBoolean("estado")
        );

        Timestamp fechaRegistro =
                resultado.getTimestamp("fecha_registro");

        if (fechaRegistro != null) {

            alumno.setFechaRegistro(
                    fechaRegistro.toLocalDateTime()
            );
        }

        return alumno;
    }
}