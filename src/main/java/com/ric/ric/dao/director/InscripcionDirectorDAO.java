package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.calificaciones.InscripcionAlumno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.sql.Types;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InscripcionDirectorDAO {

    // =====================================================
    // CONSULTAS SQL
    // =====================================================

    private static final String SELECT_BASE = """
            SELECT
                id_alumno_grupo,
                id_alumno,
                id_grupo,
                fecha_asignacion,
                fecha_retiro,
                estado
            FROM alumnos_grupos
            """;

    private static final String ORDENAR = """
            ORDER BY fecha_asignacion DESC,
                     id_alumno_grupo DESC
            """;

    private static final String INSERTAR = """
            INSERT INTO alumnos_grupos (
                id_alumno,
                id_grupo,
                fecha_asignacion,
                fecha_retiro,
                estado
            )
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String BUSCAR_POR_ID =
            SELECT_BASE + """
                    WHERE id_alumno_grupo = ?
                    """;

    private static final String LISTAR_TODOS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_ALUMNO =
            SELECT_BASE + """
                    WHERE id_alumno = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_GRUPO =
            SELECT_BASE + """
                    WHERE id_grupo = ?
                    """ + ORDENAR;

    private static final String LISTAR_ACTIVAS_POR_GRUPO =
            SELECT_BASE + """
                    WHERE id_grupo = ?
                      AND estado = TRUE
                      AND fecha_retiro IS NULL
                    """ + ORDENAR;

    private static final String LISTAR_ACTIVAS_POR_ALUMNO =
            SELECT_BASE + """
                    WHERE id_alumno = ?
                      AND estado = TRUE
                      AND fecha_retiro IS NULL
                    """ + ORDENAR;

    private static final String BUSCAR_INSCRIPCION_ACTIVA =
            SELECT_BASE + """
                    WHERE id_alumno = ?
                      AND id_grupo = ?
                      AND estado = TRUE
                      AND fecha_retiro IS NULL
                    """ + ORDENAR;

    private static final String BUSCAR_POR_ID_PARA_ACTUALIZAR =
            SELECT_BASE + """
                    WHERE id_alumno_grupo = ?
                    FOR UPDATE
                    """;

    private static final String RETIRAR_INSCRIPCION = """
            UPDATE alumnos_grupos
            SET fecha_retiro = ?,
                estado = FALSE
            WHERE id_alumno_grupo = ?
              AND estado = TRUE
              AND fecha_retiro IS NULL
              AND fecha_asignacion <= ?
            """;


    // =====================================================
    // REGISTRAR INSCRIPCION
    // =====================================================

    public InscripcionAlumno guardar(
            InscripcionAlumno inscripcion)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return guardar(conexion, inscripcion);
        }
    }

    public InscripcionAlumno guardar(
            Connection conexion,
            InscripcionAlumno inscripcion)
            throws SQLException {

        long idGenerado;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             INSERTAR,
                             Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setLong(
                    1, inscripcion.getIdAlumno()
            );

            sentencia.setLong(
                    2, inscripcion.getIdGrupo()
            );

            sentencia.setDate(
                    3, Date.valueOf(
                            inscripcion.getFechaAsignacion()
                    )
            );

            if (inscripcion.getFechaRetiro() == null) {

                sentencia.setNull(4, Types.DATE);

            } else {

                sentencia.setDate(
                        4, Date.valueOf(
                                inscripcion.getFechaRetiro()
                        )
                );
            }

            sentencia.setBoolean(
                    5, inscripcion.isActiva()
            );

            int filasAfectadas =
                    sentencia.executeUpdate();

            if (filasAfectadas != 1) {

                throw new SQLException(
                        "No se pudo registrar la inscripción."
                );
            }

            try (ResultSet resultado =
                         sentencia.getGeneratedKeys()) {

                if (resultado.next()) {

                    idGenerado = resultado.getLong(1);

                } else {

                    throw new SQLException(
                            "No se pudo obtener el ID "
                                    + "de la inscripción."
                    );
                }
            }
        }

        return buscarPorId(conexion, idGenerado)
                .orElseThrow(() -> new SQLException(
                        "La inscripción fue registrada, "
                                + "pero no pudo recuperarse."
                ));
    }


    // =====================================================
    // BUSCAR INSCRIPCION POR ID
    // =====================================================

    public Optional<InscripcionAlumno> buscarPorId(
            long idInscripcion)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion, idInscripcion
            );
        }
    }

    public Optional<InscripcionAlumno> buscarPorId(
            Connection conexion,
            long idInscripcion)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_ID)) {

            sentencia.setLong(1, idInscripcion);

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearInscripcion(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // LISTAR TODAS LAS INSCRIPCIONES
    // =====================================================

    public List<InscripcionAlumno> listarTodos()
            throws SQLException {

        List<InscripcionAlumno> inscripciones =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_TODOS);

             ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                inscripciones.add(
                        mapearInscripcion(resultado)
                );
            }
        }

        return inscripciones;
    }


    // =====================================================
    // LISTAR INSCRIPCIONES POR ALUMNO
    // =====================================================

    public List<InscripcionAlumno> listarPorAlumno(
            long idAlumno)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_POR_ALUMNO,
                idAlumno
        );
    }


    // =====================================================
    // LISTAR INSCRIPCIONES POR GRUPO
    // =====================================================

    public List<InscripcionAlumno> listarPorGrupo(
            long idGrupo)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_POR_GRUPO,
                idGrupo
        );
    }


    // =====================================================
    // LISTAR INSCRIPCIONES ACTIVAS POR GRUPO
    // =====================================================

    public List<InscripcionAlumno> listarActivasPorGrupo(
            long idGrupo)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_ACTIVAS_POR_GRUPO,
                idGrupo
        );
    }


    // =====================================================
    // LISTAR INSCRIPCIONES ACTIVAS POR ALUMNO
    // =====================================================

    public List<InscripcionAlumno> listarActivasPorAlumno(
            long idAlumno)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_ACTIVAS_POR_ALUMNO,
                idAlumno
        );
    }


    // =====================================================
    // BUSCAR INSCRIPCION ACTIVA
    // =====================================================

    public Optional<InscripcionAlumno> buscarInscripcionActiva(
            long idAlumno,
            long idGrupo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarInscripcionActiva(
                    conexion,
                    idAlumno,
                    idGrupo
            );
        }
    }

    public Optional<InscripcionAlumno> buscarInscripcionActiva(
            Connection conexion,
            long idAlumno,
            long idGrupo)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_INSCRIPCION_ACTIVA)) {

            sentencia.setLong(1, idAlumno);
            sentencia.setLong(2, idGrupo);

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearInscripcion(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // BUSCAR Y BLOQUEAR INSCRIPCION
    // =====================================================

    public Optional<InscripcionAlumno> buscarPorIdParaActualizar(
            Connection conexion,
            long idInscripcion)
            throws SQLException {

        if (conexion.getAutoCommit()) {

            throw new SQLException(
                    "La consulta con bloqueo requiere "
                            + "una transacción activa."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_ID_PARA_ACTUALIZAR)) {

            sentencia.setLong(1, idInscripcion);

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearInscripcion(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // RETIRAR INSCRIPCION
    // =====================================================

    public boolean retirarInscripcion(
            long idInscripcion,
            LocalDate fechaRetiro)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return retirarInscripcion(
                    conexion,
                    idInscripcion,
                    fechaRetiro
            );
        }
    }


    // =====================================================
    // RETIRAR INSCRIPCION CON CONEXION EXISTENTE
    // =====================================================

    public boolean retirarInscripcion(
            Connection conexion,
            long idInscripcion,
            LocalDate fechaRetiro)
            throws SQLException {

        if (idInscripcion <= 0) {

            throw new IllegalArgumentException(
                    "El ID de la inscripción "
                            + "debe ser mayor que cero."
            );
        }

        if (fechaRetiro == null) {

            throw new IllegalArgumentException(
                    "La fecha de retiro es obligatoria."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             RETIRAR_INSCRIPCION)) {

            sentencia.setDate(
                    1, Date.valueOf(fechaRetiro)
            );

            sentencia.setLong(
                    2, idInscripcion
            );

            sentencia.setDate(
                    3, Date.valueOf(fechaRetiro)
            );

            int filasAfectadas =
                    sentencia.executeUpdate();

            return filasAfectadas == 1;
        }
    }


    // =====================================================
    // METODO AUXILIAR PARA CONSULTAS
    // =====================================================

    private List<InscripcionAlumno> listarPorIdentificador(
            String consulta,
            long identificador)
            throws SQLException {

        List<InscripcionAlumno> inscripciones =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setLong(1, identificador);

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                while (resultado.next()) {

                    inscripciones.add(
                            mapearInscripcion(resultado)
                    );
                }
            }
        }

        return inscripciones;
    }


    // =====================================================
    // MAPEAR RESULTADO SQL A OBJETO JAVA
    // =====================================================

    private InscripcionAlumno mapearInscripcion(
            ResultSet resultado)
            throws SQLException {

        Date fechaAsignacionSQL =
                resultado.getDate("fecha_asignacion");

        Date fechaRetiroSQL =
                resultado.getDate("fecha_retiro");

        LocalDate fechaAsignacion =
                fechaAsignacionSQL.toLocalDate();

        LocalDate fechaRetiro =
                fechaRetiroSQL != null
                        ? fechaRetiroSQL.toLocalDate()
                        : null;

        return new InscripcionAlumno(
                resultado.getLong("id_alumno_grupo"),
                resultado.getLong("id_alumno"),
                resultado.getLong("id_grupo"),
                fechaAsignacion,
                fechaRetiro,
                resultado.getBoolean("estado")
        );
    }
}