package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.AsignacionDocenteDirector;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AsignacionDocenteDirectorDAO {

    // =====================================================
    // CONSULTA SQL BASE
    // =====================================================

    private static final String SELECT_BASE = """
            SELECT
                ad.id_asignacion,
                ad.id_profesor,
                ad.id_grupo,
                ad.fecha_asignacion,
                ad.fecha_fin,
                ad.estado,
                u.nombre AS nombre_profesor,
                g.nombre AS nombre_grupo,
                gr.nombre AS nombre_grado,
                ce.nombre AS nombre_ciclo
            FROM asignaciones_docentes ad
            INNER JOIN profesores p
                ON ad.id_profesor = p.id_profesor
            INNER JOIN usuarios u
                ON p.id_usuario = u.id_usuario
            INNER JOIN grupos g
                ON ad.id_grupo = g.id_grupo
            INNER JOIN grados gr
                ON g.id_grado = gr.id_grado
            INNER JOIN ciclos_escolares ce
                ON g.id_ciclo = ce.id_ciclo
            """;


    // =====================================================
    // ORDENAMIENTO
    // =====================================================

    private static final String ORDENAR = """
            ORDER BY
                ad.fecha_asignacion DESC,
                ad.id_asignacion DESC
            """;


    // =====================================================
    // CONSULTAS DE BUSQUEDA
    // =====================================================

    private static final String BUSCAR_POR_ID =
            SELECT_BASE + """
                    WHERE ad.id_asignacion = ?
                    """;

    private static final String LISTAR_TODOS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_PROFESOR =
            SELECT_BASE + """
                    WHERE ad.id_profesor = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_GRUPO =
            SELECT_BASE + """
                    WHERE ad.id_grupo = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_ESTADO =
            SELECT_BASE + """
                    WHERE ad.estado = ?
                    """ + ORDENAR;


    // =====================================================
    // CONSULTAR ASIGNACIONES VIGENTES
    // =====================================================

    private static final String LISTAR_VIGENTES =
            SELECT_BASE + """
                    WHERE ad.estado = 2
                      AND ad.fecha_asignacion <= ?
                      AND (
                          ad.fecha_fin IS NULL
                          OR ad.fecha_fin >= ?
                      )
                    """ + ORDENAR;


    // =====================================================
    // REGISTRAR ASIGNACION DOCENTE
    // =====================================================

    private static final String INSERTAR = """
            INSERT INTO asignaciones_docentes (
                id_profesor,
                id_grupo,
                fecha_asignacion,
                fecha_fin,
                estado
            )
            VALUES (?, ?, ?, ?, ?)
            """;


    // =====================================================
    // BLOQUEAR ASIGNACION DOCENTE
    // =====================================================

    private static final String BLOQUEAR_ASIGNACION = """
            SELECT id_asignacion
            FROM asignaciones_docentes
            WHERE id_asignacion = ?
            FOR UPDATE
            """;


    // =====================================================
    // COMPROBAR SOLAPAMIENTO DE FECHAS
    // =====================================================

    private static final String EXISTE_SOLAPAMIENTO = """
            SELECT id_asignacion
            FROM asignaciones_docentes
            WHERE id_profesor = ?
              AND id_grupo = ?
              AND estado IN (1, 2, 3)
              AND id_asignacion <> ?
              AND (
                  ? IS NULL
                  OR fecha_asignacion <= ?
              )
              AND (
                  fecha_fin IS NULL
                  OR fecha_fin >= ?
              )
            LIMIT 1
            FOR UPDATE
            """;


    // =====================================================
    // ACTUALIZAR ESTADO Y FECHA DE FINALIZACION
    // =====================================================

    private static final String ACTUALIZAR_ESTADO = """
            UPDATE asignaciones_docentes
            SET estado = ?,
                fecha_fin = ?
            WHERE id_asignacion = ?
              AND estado = ?
            """;


    // =====================================================
    // COMPROBAR MATERIAS ACTIVAS O PROGRAMADAS
    // =====================================================

    private static final String TIENE_MATERIAS_PENDIENTES = """
            SELECT id_materia_asignada
            FROM materias_asignadas
            WHERE id_asignacion = ?
              AND estado IN (1, 2)
            LIMIT 1
            FOR UPDATE
            """;


    // =====================================================
    // GUARDAR ASIGNACION DOCENTE
    // =====================================================

    public AsignacionDocenteDirector guardar(
            Connection conexion,
            AsignacionDocenteDirector asignacion)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             INSERTAR,
                             Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setInt(
                    1,
                    asignacion.getIdProfesor()
            );

            sentencia.setInt(
                    2,
                    asignacion.getIdGrupo()
            );

            sentencia.setDate(
                    3,
                    Date.valueOf(
                            asignacion.getFechaAsignacion()
                    )
            );

            establecerFechaOpcional(
                    sentencia,
                    4,
                    asignacion.getFechaFin()
            );

            sentencia.setInt(
                    5,
                    asignacion.getEstado()
            );

            int filasAfectadas =
                    sentencia.executeUpdate();

            if (filasAfectadas != 1) {

                throw new SQLException(
                        "No se pudo registrar "
                                + "la asignación docente."
                );
            }

            try (ResultSet claves =
                         sentencia.getGeneratedKeys()) {

                if (!claves.next()) {

                    throw new SQLException(
                            "No se obtuvo el identificador "
                                    + "de la asignación."
                    );
                }

                int idAsignacion =
                        claves.getInt(1);

                return buscarPorId(
                        conexion,
                        idAsignacion
                ).orElseThrow(
                        () -> new SQLException(
                                "No se pudo recuperar "
                                        + "la asignación registrada."
                        )
                );
            }
        }
    }


    // =====================================================
    // BUSCAR ASIGNACION POR ID
    // =====================================================

    public Optional<AsignacionDocenteDirector> buscarPorId(
            int idAsignacion)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion,
                    idAsignacion
            );
        }
    }

    public Optional<AsignacionDocenteDirector> buscarPorId(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_ID)) {

            sentencia.setInt(
                    1,
                    idAsignacion
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearAsignacion(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // LISTAR TODAS LAS ASIGNACIONES
    // =====================================================

    public List<AsignacionDocenteDirector> listarTodos()
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_TODOS)) {

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // LISTAR ASIGNACIONES POR PROFESOR
    // =====================================================

    public List<AsignacionDocenteDirector> listarPorProfesor(
            int idProfesor)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_POR_PROFESOR,
                idProfesor
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES POR GRUPO
    // =====================================================

    public List<AsignacionDocenteDirector> listarPorGrupo(
            int idGrupo)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_POR_GRUPO,
                idGrupo
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES POR ESTADO
    // =====================================================

    public List<AsignacionDocenteDirector> listarPorEstado(
            int estado)
            throws SQLException {

        if (!AsignacionDocenteDirector.esEstadoValido(
                estado)) {

            throw new IllegalArgumentException(
                    "El estado de la asignación no es válido."
            );
        }

        return listarPorIdentificador(
                LISTAR_POR_ESTADO,
                estado
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES VIGENTES
    // =====================================================

    public List<AsignacionDocenteDirector> listarVigentes()
            throws SQLException {

        return listarVigentes(
                LocalDate.now()
        );
    }

    public List<AsignacionDocenteDirector> listarVigentes(
            LocalDate fechaReferencia)
            throws SQLException {

        if (fechaReferencia == null) {

            throw new IllegalArgumentException(
                    "La fecha de referencia es obligatoria."
            );
        }

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_VIGENTES)) {

            Date fecha =
                    Date.valueOf(fechaReferencia);

            sentencia.setDate(
                    1,
                    fecha
            );

            sentencia.setDate(
                    2,
                    fecha
            );

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // BUSCAR Y BLOQUEAR ASIGNACION
    // =====================================================

    public Optional<AsignacionDocenteDirector>
    buscarPorIdParaActualizar(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BLOQUEAR_ASIGNACION)) {

            sentencia.setInt(
                    1,
                    idAsignacion
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (!resultado.next()) {

                    return Optional.empty();
                }
            }
        }

        return buscarPorId(
                conexion,
                idAsignacion
        );
    }


    // =====================================================
    // COMPROBAR SOLAPAMIENTO PARA NUEVA ASIGNACION
    // =====================================================

    public boolean existeSolapamiento(
            Connection conexion,
            int idProfesor,
            int idGrupo,
            LocalDate fechaAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        return existeSolapamiento(
                conexion,
                idProfesor,
                idGrupo,
                fechaAsignacion,
                fechaFin,
                0
        );
    }


    // =====================================================
    // COMPROBAR SOLAPAMIENTO EXCLUYENDO UN REGISTRO
    // =====================================================

    public boolean existeSolapamiento(
            Connection conexion,
            int idProfesor,
            int idGrupo,
            LocalDate fechaAsignacion,
            LocalDate fechaFin,
            int idAsignacionExcluir)
            throws SQLException {

        validarTransaccion(conexion);

        if (fechaAsignacion == null) {

            throw new IllegalArgumentException(
                    "La fecha de asignación es obligatoria."
            );
        }

        if (fechaFin != null
                && fechaFin.isBefore(fechaAsignacion)) {

            throw new IllegalArgumentException(
                    "La fecha de finalización no puede "
                            + "ser anterior a la asignación."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             EXISTE_SOLAPAMIENTO)) {

            sentencia.setInt(
                    1,
                    idProfesor
            );

            sentencia.setInt(
                    2,
                    idGrupo
            );

            sentencia.setInt(
                    3,
                    idAsignacionExcluir
            );

            establecerFechaOpcional(
                    sentencia,
                    4,
                    fechaFin
            );

            establecerFechaOpcional(
                    sentencia,
                    5,
                    fechaFin
            );

            sentencia.setDate(
                    6,
                    Date.valueOf(fechaAsignacion)
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // ACTUALIZAR ESTADO Y FECHA DE FINALIZACION
    // =====================================================

    public boolean actualizarEstadoYFechaFin(
            Connection conexion,
            int idAsignacion,
            int estadoActual,
            int nuevoEstado,
            LocalDate fechaFin)
            throws SQLException {

        validarTransaccion(conexion);

        if (!AsignacionDocenteDirector.esEstadoValido(
                estadoActual)
                || !AsignacionDocenteDirector.esEstadoValido(
                nuevoEstado)) {

            throw new IllegalArgumentException(
                    "El estado de la asignación no es válido."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             ACTUALIZAR_ESTADO)) {

            sentencia.setInt(
                    1,
                    nuevoEstado
            );

            establecerFechaOpcional(
                    sentencia,
                    2,
                    fechaFin
            );

            sentencia.setInt(
                    3,
                    idAsignacion
            );

            sentencia.setInt(
                    4,
                    estadoActual
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // COMPROBAR MATERIAS ACTIVAS O PROGRAMADAS
    // =====================================================

    public boolean tieneMateriasPendientes(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             TIENE_MATERIAS_PENDIENTES)) {

            sentencia.setInt(
                    1,
                    idAsignacion
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // METODO AUXILIAR: LISTAR POR IDENTIFICADOR
    // =====================================================

    private List<AsignacionDocenteDirector>
    listarPorIdentificador(
            String consulta,
            int identificador)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             consulta)) {

            sentencia.setInt(
                    1,
                    identificador
            );

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // METODO AUXILIAR: EJECUTAR LISTADO
    // =====================================================

    private List<AsignacionDocenteDirector> ejecutarListado(
            PreparedStatement sentencia)
            throws SQLException {

        List<AsignacionDocenteDirector> asignaciones =
                new ArrayList<>();

        try (ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                asignaciones.add(
                        mapearAsignacion(resultado)
                );
            }
        }

        return asignaciones;
    }


    // =====================================================
    // METODO AUXILIAR: ESTABLECER FECHA OPCIONAL
    // =====================================================

    private void establecerFechaOpcional(
            PreparedStatement sentencia,
            int posicion,
            LocalDate fecha)
            throws SQLException {

        if (fecha == null) {

            sentencia.setNull(
                    posicion,
                    Types.DATE
            );

        } else {

            sentencia.setDate(
                    posicion,
                    Date.valueOf(fecha)
            );
        }
    }


    // =====================================================
    // METODO AUXILIAR: VALIDAR TRANSACCION
    // =====================================================

    private void validarTransaccion(
            Connection conexion)
            throws SQLException {

        if (conexion == null
                || conexion.isClosed()) {

            throw new SQLException(
                    "La conexión no está disponible."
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

    private AsignacionDocenteDirector mapearAsignacion(
            ResultSet resultado)
            throws SQLException {

        AsignacionDocenteDirector asignacion =
                new AsignacionDocenteDirector();

        asignacion.setIdAsignacion(
                resultado.getInt("id_asignacion")
        );

        asignacion.setIdProfesor(
                resultado.getInt("id_profesor")
        );

        asignacion.setIdGrupo(
                resultado.getInt("id_grupo")
        );

        Date fechaAsignacion =
                resultado.getDate("fecha_asignacion");

        asignacion.setFechaAsignacion(
                fechaAsignacion != null
                        ? fechaAsignacion.toLocalDate()
                        : null
        );

        Date fechaFin =
                resultado.getDate("fecha_fin");

        asignacion.setFechaFin(
                fechaFin != null
                        ? fechaFin.toLocalDate()
                        : null
        );

        asignacion.setEstado(
                resultado.getInt("estado")
        );

        asignacion.setNombreProfesor(
                resultado.getString("nombre_profesor")
        );

        asignacion.setNombreGrupo(
                resultado.getString("nombre_grupo")
        );

        asignacion.setNombreGrado(
                resultado.getString("nombre_grado")
        );

        asignacion.setNombreCiclo(
                resultado.getString("nombre_ciclo")
        );

        return asignacion;
    }
}