package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.MateriaAsignadaDirector;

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

public class MateriaAsignadaDirectorDAO {

    // =====================================================
    // CONSULTA SQL BASE
    // =====================================================

    private static final String SELECT_BASE = """
            SELECT
                ma.id_materia_asignada,
                ma.id_asignacion,
                ma.id_materia,
                ma.fecha_asignacion,
                ma.fecha_fin,
                ma.estado,
                ad.id_profesor,
                ad.id_grupo,
                m.nombre AS nombre_materia,
                u.nombre AS nombre_profesor,
                g.nombre AS nombre_grupo,
                gr.nombre AS nombre_grado,
                ce.nombre AS nombre_ciclo
            FROM materias_asignadas ma
            INNER JOIN asignaciones_docentes ad
                ON ma.id_asignacion = ad.id_asignacion
            INNER JOIN materias m
                ON ma.id_materia = m.id_materia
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
                ma.fecha_asignacion DESC,
                ma.id_materia_asignada DESC
            """;


    // =====================================================
    // REGISTRAR MATERIA ASIGNADA
    // =====================================================

    private static final String INSERTAR = """
            INSERT INTO materias_asignadas (
                id_asignacion,
                id_materia,
                fecha_asignacion,
                fecha_fin,
                estado
            )
            VALUES (?, ?, ?, ?, ?)
            """;


    // =====================================================
    // CONSULTAS DE BUSQUEDA
    // =====================================================

    private static final String BUSCAR_POR_ID =
            SELECT_BASE + """
                    WHERE ma.id_materia_asignada = ?
                    """;

    private static final String
            BUSCAR_POR_ID_PARA_ACTUALIZAR =
            BUSCAR_POR_ID + """
                    FOR UPDATE OF ma
                    """;


    // =====================================================
    // CONSULTAS DE LISTADO
    // =====================================================

    private static final String LISTAR_TODAS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_ASIGNACION =
            SELECT_BASE + """
                    WHERE ma.id_asignacion = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_PROFESOR =
            SELECT_BASE + """
                    WHERE ad.id_profesor = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_GRUPO =
            SELECT_BASE + """
                    WHERE ad.id_grupo = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_MATERIA =
            SELECT_BASE + """
                    WHERE ma.id_materia = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_ESTADO =
            SELECT_BASE + """
                    WHERE ma.estado = ?
                    """ + ORDENAR;


    // =====================================================
    // LISTAR MATERIAS VIGENTES
    //
    // Se comprueba tanto la materia asignada
    // como la asignacion docente principal.
    // =====================================================

    private static final String LISTAR_VIGENTES =
            SELECT_BASE + """
                    WHERE ma.estado = 2
                      AND ad.estado = 2
                      AND ma.fecha_asignacion <= ?
                      AND (
                          ma.fecha_fin IS NULL
                          OR ma.fecha_fin >= ?
                      )
                      AND ad.fecha_asignacion <= ?
                      AND (
                          ad.fecha_fin IS NULL
                          OR ad.fecha_fin >= ?
                      )
                      AND m.estado = 1
                      AND u.estado = TRUE
                      AND u.rol = 'PROFESOR'
                      AND g.estado = TRUE
                    """ + ORDENAR;


    // =====================================================
    // LISTAR MATERIAS PENDIENTES POR ASIGNACION
    //
    // 1 = PROGRAMADA
    // 2 = ACTIVA
    //
    // Incluye materias vencidas que todavia
    // conservan alguno de estos estados.
    // =====================================================

    private static final String
            LISTAR_PENDIENTES_POR_ASIGNACION =
            SELECT_BASE + """
                    WHERE ma.id_asignacion = ?
                      AND ma.estado IN (1, 2)
                    """ + ORDENAR;


    // =====================================================
    // DETECTAR SOLAPAMIENTO EN LA MISMA ASIGNACION
    //
    // Se consideran registros programados,
    // activos e inactivos.
    //
    // Los registros cancelados no bloquean.
    // =====================================================

    private static final String
            EXISTE_SOLAPAMIENTO_EN_ASIGNACION = """
            SELECT ma.id_materia_asignada
            FROM materias_asignadas ma
            WHERE ma.id_asignacion = ?
              AND ma.id_materia = ?
              AND ma.estado IN (1, 2, 3)
              AND ma.id_materia_asignada <> ?
              AND (
                  ? IS NULL
                  OR ma.fecha_asignacion <= ?
              )
              AND (
                  ma.fecha_fin IS NULL
                  OR ma.fecha_fin >= ?
              )
            LIMIT 1
            FOR UPDATE
            """;


    // =====================================================
    // DETECTAR SOLAPAMIENTO DE MATERIA Y GRUPO
    //
    // Permite detectar coincidencias entre
    // diferentes asignaciones docentes.
    // =====================================================

    private static final String
            EXISTE_SOLAPAMIENTO_EN_GRUPO = """
            SELECT ma.id_materia_asignada
            FROM materias_asignadas ma
            INNER JOIN asignaciones_docentes ad
                ON ma.id_asignacion = ad.id_asignacion
            WHERE ad.id_grupo = ?
              AND ma.id_materia = ?
              AND ma.estado IN (1, 2, 3)
              AND ad.estado IN (1, 2, 3)
              AND ma.id_materia_asignada <> ?
              AND (
                  ? IS NULL
                  OR ma.fecha_asignacion <= ?
              )
              AND (
                  ma.fecha_fin IS NULL
                  OR ma.fecha_fin >= ?
              )
            LIMIT 1
            FOR UPDATE OF ma
            """;


    // =====================================================
    // COMPROBAR MATERIAS PENDIENTES
    // =====================================================

    private static final String
            TIENE_MATERIAS_PENDIENTES = """
            SELECT id_materia_asignada
            FROM materias_asignadas
            WHERE id_asignacion = ?
              AND estado IN (1, 2)
            LIMIT 1
            """;

    private static final String
            TIENE_MATERIAS_PENDIENTES_PARA_ACTUALIZAR =
            TIENE_MATERIAS_PENDIENTES + """
                    FOR UPDATE
                    """;


    // =====================================================
    // COMPROBAR EXISTENCIA DE MATERIAS HISTORICAS
    // =====================================================

    private static final String
            TIENE_MATERIAS_HISTORICAS = """
            SELECT id_materia_asignada
            FROM materias_asignadas
            WHERE id_asignacion = ?
              AND estado = 3
            LIMIT 1
            FOR UPDATE
            """;


    // =====================================================
    // COMPROBAR CONFLICTOS CON FECHAS HISTORICAS
    //
    // Se utilizara antes de finalizar una
    // asignacion docente principal.
    // =====================================================

    private static final String
            EXISTEN_MATERIAS_HISTORICAS_FUERA_DE_FECHA = """
            SELECT id_materia_asignada
            FROM materias_asignadas
            WHERE id_asignacion = ?
              AND estado = 3
              AND (
                  fecha_asignacion > ?
                  OR fecha_fin IS NULL
                  OR fecha_fin > ?
              )
            LIMIT 1
            FOR UPDATE
            """;


    // =====================================================
    // ACTUALIZAR ESTADO Y FECHA DE FINALIZACION
    // =====================================================

    private static final String
            ACTUALIZAR_ESTADO_Y_FECHA_FIN = """
            UPDATE materias_asignadas
            SET estado = ?,
                fecha_fin = ?
            WHERE id_materia_asignada = ?
              AND estado = ?
            """;


    // =====================================================
    // GUARDAR MATERIA ASIGNADA
    //
    // La conexion y la transaccion son
    // administradas por el Service.
    // =====================================================

    public MateriaAsignadaDirector guardar(
            Connection conexion,
            MateriaAsignadaDirector materiaAsignada)
            throws SQLException {

        validarTransaccion(conexion);

        if (materiaAsignada == null) {

            throw new IllegalArgumentException(
                    "La materia asignada es obligatoria."
            );
        }

        validarId(
                materiaAsignada.getIdAsignacion(),
                "asignación docente"
        );

        validarId(
                materiaAsignada.getIdMateria(),
                "materia"
        );

        validarEstado(
                materiaAsignada.getEstado()
        );

        validarFechas(
                materiaAsignada.getFechaAsignacion(),
                materiaAsignada.getFechaFin()
        );

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             INSERTAR,
                             Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setInt(
                    1,
                    materiaAsignada.getIdAsignacion()
            );

            sentencia.setInt(
                    2,
                    materiaAsignada.getIdMateria()
            );

            sentencia.setDate(
                    3,
                    Date.valueOf(
                            materiaAsignada.getFechaAsignacion()
                    )
            );

            establecerFechaOpcional(
                    sentencia,
                    4,
                    materiaAsignada.getFechaFin()
            );

            sentencia.setInt(
                    5,
                    materiaAsignada.getEstado()
            );

            if (sentencia.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo registrar "
                                + "la materia asignada."
                );
            }

            try (ResultSet claves =
                         sentencia.getGeneratedKeys()) {

                if (!claves.next()) {

                    throw new SQLException(
                            "No se obtuvo el identificador "
                                    + "de la materia asignada."
                    );
                }

                int idMateriaAsignada =
                        claves.getInt(1);

                return buscarPorIdParaActualizar(
                        conexion,
                        idMateriaAsignada
                ).orElseThrow(
                        () -> new SQLException(
                                "No se pudo recuperar "
                                        + "la materia registrada."
                        )
                );
            }
        }
    }


    // =====================================================
    // BUSCAR POR ID
    // =====================================================

    public Optional<MateriaAsignadaDirector> buscarPorId(
            int idMateriaAsignada)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion,
                    idMateriaAsignada
            );
        }
    }

    public Optional<MateriaAsignadaDirector> buscarPorId(
            Connection conexion,
            int idMateriaAsignada)
            throws SQLException {

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID,
                idMateriaAsignada
        );
    }


    // =====================================================
    // BUSCAR Y BLOQUEAR MATERIA ASIGNADA
    // =====================================================

    public Optional<MateriaAsignadaDirector>
    buscarPorIdParaActualizar(
            Connection conexion,
            int idMateriaAsignada)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID_PARA_ACTUALIZAR,
                idMateriaAsignada
        );
    }


    // =====================================================
    // LISTAR TODAS LAS MATERIAS ASIGNADAS
    // =====================================================

    public List<MateriaAsignadaDirector> listarTodas()
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_TODAS)) {

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // LISTAR POR ASIGNACION DOCENTE
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarPorAsignacion(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación docente"
        );

        return listarPorIdentificador(
                LISTAR_POR_ASIGNACION,
                idAsignacion
        );
    }


    // =====================================================
    // LISTAR POR PROFESOR
    // =====================================================

    public List<MateriaAsignadaDirector> listarPorProfesor(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        return listarPorIdentificador(
                LISTAR_POR_PROFESOR,
                idProfesor
        );
    }


    // =====================================================
    // LISTAR POR GRUPO
    // =====================================================

    public List<MateriaAsignadaDirector> listarPorGrupo(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        return listarPorIdentificador(
                LISTAR_POR_GRUPO,
                idGrupo
        );
    }


    // =====================================================
    // LISTAR POR MATERIA DEL CATALOGO
    // =====================================================

    public List<MateriaAsignadaDirector> listarPorMateria(
            int idMateria)
            throws SQLException {

        validarId(
                idMateria,
                "materia"
        );

        return listarPorIdentificador(
                LISTAR_POR_MATERIA,
                idMateria
        );
    }


    // =====================================================
    // LISTAR POR ESTADO
    // =====================================================

    public List<MateriaAsignadaDirector> listarPorEstado(
            int estado)
            throws SQLException {

        validarEstado(estado);

        return listarPorIdentificador(
                LISTAR_POR_ESTADO,
                estado
        );
    }


    // =====================================================
    // LISTAR MATERIAS VIGENTES
    // =====================================================

    public List<MateriaAsignadaDirector> listarVigentes()
            throws SQLException {

        return listarVigentes(
                LocalDate.now()
        );
    }

    public List<MateriaAsignadaDirector> listarVigentes(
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

            sentencia.setDate(1, fecha);
            sentencia.setDate(2, fecha);
            sentencia.setDate(3, fecha);
            sentencia.setDate(4, fecha);

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // LISTAR MATERIAS PENDIENTES POR ASIGNACION
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarPendientesPorAsignacion(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación docente"
        );

        return listarPorIdentificador(
                LISTAR_PENDIENTES_POR_ASIGNACION,
                idAsignacion
        );
    }


    // =====================================================
    // DETECTAR SOLAPAMIENTO EN LA MISMA ASIGNACION
    // =====================================================

    public boolean existeSolapamientoEnAsignacion(
            Connection conexion,
            int idAsignacion,
            int idMateria,
            LocalDate fechaAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        return existeSolapamientoEnAsignacion(
                conexion,
                idAsignacion,
                idMateria,
                fechaAsignacion,
                fechaFin,
                0
        );
    }

    public boolean existeSolapamientoEnAsignacion(
            Connection conexion,
            int idAsignacion,
            int idMateria,
            LocalDate fechaAsignacion,
            LocalDate fechaFin,
            int idMateriaAsignadaExcluir)
            throws SQLException {

        return comprobarSolapamiento(
                conexion,
                EXISTE_SOLAPAMIENTO_EN_ASIGNACION,
                idAsignacion,
                idMateria,
                fechaAsignacion,
                fechaFin,
                idMateriaAsignadaExcluir
        );
    }


    // =====================================================
    // DETECTAR SOLAPAMIENTO DE MATERIA Y GRUPO
    // =====================================================

    public boolean existeSolapamientoEnGrupo(
            Connection conexion,
            int idGrupo,
            int idMateria,
            LocalDate fechaAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        return existeSolapamientoEnGrupo(
                conexion,
                idGrupo,
                idMateria,
                fechaAsignacion,
                fechaFin,
                0
        );
    }

    public boolean existeSolapamientoEnGrupo(
            Connection conexion,
            int idGrupo,
            int idMateria,
            LocalDate fechaAsignacion,
            LocalDate fechaFin,
            int idMateriaAsignadaExcluir)
            throws SQLException {

        return comprobarSolapamiento(
                conexion,
                EXISTE_SOLAPAMIENTO_EN_GRUPO,
                idGrupo,
                idMateria,
                fechaAsignacion,
                fechaFin,
                idMateriaAsignadaExcluir
        );
    }


    // =====================================================
    // COMPROBAR MATERIAS PENDIENTES
    // =====================================================

    public boolean tieneMateriasPendientes(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación docente"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeRegistro(
                    conexion,
                    TIENE_MATERIAS_PENDIENTES,
                    idAsignacion
            );
        }
    }

    public boolean tieneMateriasPendientes(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idAsignacion,
                "asignación docente"
        );

        return existeRegistro(
                conexion,
                TIENE_MATERIAS_PENDIENTES_PARA_ACTUALIZAR,
                idAsignacion
        );
    }


    // =====================================================
    // COMPROBAR MATERIAS HISTORICAS
    // =====================================================

    public boolean tieneMateriasHistoricas(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idAsignacion,
                "asignación docente"
        );

        return existeRegistro(
                conexion,
                TIENE_MATERIAS_HISTORICAS,
                idAsignacion
        );
    }


    // =====================================================
    // COMPROBAR CONFLICTOS CON FECHAS HISTORICAS
    // =====================================================

    public boolean existenMateriasHistoricasFueraDeFecha(
            Connection conexion,
            int idAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idAsignacion,
                "asignación docente"
        );

        if (fechaFin == null) {

            throw new IllegalArgumentException(
                    "La fecha de finalización es obligatoria."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             EXISTEN_MATERIAS_HISTORICAS_FUERA_DE_FECHA)) {

            sentencia.setInt(
                    1,
                    idAsignacion
            );

            sentencia.setDate(
                    2,
                    Date.valueOf(fechaFin)
            );

            sentencia.setDate(
                    3,
                    Date.valueOf(fechaFin)
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // ACTUALIZAR ESTADO Y FECHA DE FINALIZACION
    //
    // Las transiciones permitidas se validaran
    // en MateriaAsignadaDirectorService.
    // =====================================================

    public boolean actualizarEstadoYFechaFin(
            Connection conexion,
            int idMateriaAsignada,
            int estadoActual,
            int nuevoEstado,
            LocalDate fechaFin)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        validarEstado(estadoActual);

        validarEstado(nuevoEstado);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             ACTUALIZAR_ESTADO_Y_FECHA_FIN)) {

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
                    idMateriaAsignada
            );

            sentencia.setInt(
                    4,
                    estadoActual
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // METODO AUXILIAR: COMPROBAR SOLAPAMIENTO
    // =====================================================

    private boolean comprobarSolapamiento(
            Connection conexion,
            String consulta,
            int identificador,
            int idMateria,
            LocalDate fechaAsignacion,
            LocalDate fechaFin,
            int idMateriaAsignadaExcluir)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                identificador,
                "asignación o grupo"
        );

        validarId(
                idMateria,
                "materia"
        );

        validarFechas(
                fechaAsignacion,
                fechaFin
        );

        if (idMateriaAsignadaExcluir < 0) {

            throw new IllegalArgumentException(
                    "El identificador de exclusión "
                            + "no puede ser negativo."
            );
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    identificador
            );

            sentencia.setInt(
                    2,
                    idMateria
            );

            sentencia.setInt(
                    3,
                    idMateriaAsignadaExcluir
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
    // METODO AUXILIAR: BUSCAR POR IDENTIFICADOR
    // =====================================================

    private Optional<MateriaAsignadaDirector>
    buscarPorIdentificador(
            Connection conexion,
            String consulta,
            int identificador)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    identificador
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearMateriaAsignada(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // METODO AUXILIAR: LISTAR POR IDENTIFICADOR
    // =====================================================

    private List<MateriaAsignadaDirector>
    listarPorIdentificador(
            String consulta,
            int identificador)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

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

    private List<MateriaAsignadaDirector> ejecutarListado(
            PreparedStatement sentencia)
            throws SQLException {

        List<MateriaAsignadaDirector> materias =
                new ArrayList<>();

        try (ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                materias.add(
                        mapearMateriaAsignada(resultado)
                );
            }
        }

        return materias;
    }


    // =====================================================
    // METODO AUXILIAR: COMPROBAR EXISTENCIA
    // =====================================================

    private boolean existeRegistro(
            Connection conexion,
            String consulta,
            int identificador)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    identificador
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // ESTABLECER FECHA OPCIONAL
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
    // VALIDAR IDENTIFICADORES
    // =====================================================

    private void validarId(
            int id,
            String entidad) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "El ID de "
                            + entidad
                            + " debe ser mayor que cero."
            );
        }
    }


    // =====================================================
    // VALIDAR ESTADO
    // =====================================================

    private void validarEstado(
            int estado) {

        if (!MateriaAsignadaDirector.esEstadoValido(
                estado)) {

            throw new IllegalArgumentException(
                    "El estado de la materia asignada "
                            + "no es válido."
            );
        }
    }


    // =====================================================
    // VALIDAR FECHAS
    // =====================================================

    private void validarFechas(
            LocalDate fechaAsignacion,
            LocalDate fechaFin) {

        if (fechaAsignacion == null) {

            throw new IllegalArgumentException(
                    "La fecha de asignación es obligatoria."
            );
        }

        if (fechaFin != null
                && fechaFin.isBefore(fechaAsignacion)) {

            throw new IllegalArgumentException(
                    "La fecha de finalización no puede "
                            + "ser anterior a la fecha "
                            + "de asignación."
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

    private MateriaAsignadaDirector mapearMateriaAsignada(
            ResultSet resultado)
            throws SQLException {

        MateriaAsignadaDirector materia =
                new MateriaAsignadaDirector();

        materia.setIdMateriaAsignada(
                resultado.getInt("id_materia_asignada")
        );

        materia.setIdAsignacion(
                resultado.getInt("id_asignacion")
        );

        materia.setIdMateria(
                resultado.getInt("id_materia")
        );

        Date fechaAsignacion =
                resultado.getDate("fecha_asignacion");

        materia.setFechaAsignacion(
                fechaAsignacion == null
                        ? null
                        : fechaAsignacion.toLocalDate()
        );

        Date fechaFin =
                resultado.getDate("fecha_fin");

        materia.setFechaFin(
                fechaFin == null
                        ? null
                        : fechaFin.toLocalDate()
        );

        materia.setEstado(
                resultado.getInt("estado")
        );

        materia.setIdProfesor(
                resultado.getInt("id_profesor")
        );

        materia.setIdGrupo(
                resultado.getInt("id_grupo")
        );

        materia.setNombreMateria(
                resultado.getString("nombre_materia")
        );

        materia.setNombreProfesor(
                resultado.getString("nombre_profesor")
        );

        materia.setNombreGrupo(
                resultado.getString("nombre_grupo")
        );

        materia.setNombreGrado(
                resultado.getString("nombre_grado")
        );

        materia.setNombreCiclo(
                resultado.getString("nombre_ciclo")
        );

        return materia;
    }
}