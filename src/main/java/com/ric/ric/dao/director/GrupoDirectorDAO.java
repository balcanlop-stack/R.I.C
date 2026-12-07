package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.GrupoDirector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GrupoDirectorDAO {

    // =====================================================
    // CONSULTA SQL BASE
    // =====================================================

    private static final String SELECT_BASE = """
            SELECT
                g.id_grupo,
                g.id_grado,
                g.id_ciclo,
                g.nombre,
                g.estado,
                gr.nombre AS nombre_grado,
                ce.nombre AS nombre_ciclo,
                ne.nombre AS nombre_nivel
            FROM grupos g
            INNER JOIN grados gr
                ON g.id_grado = gr.id_grado
            INNER JOIN ciclos_escolares ce
                ON g.id_ciclo = ce.id_ciclo
            INNER JOIN niveles_educativos ne
                ON gr.id_nivel = ne.id_nivel
            """;


    // =====================================================
    // ORDENAMIENTO
    // =====================================================

    private static final String ORDENAR = """
            ORDER BY
                ce.nombre,
                ne.nombre,
                gr.nombre,
                g.nombre
            """;


    // =====================================================
    // REGISTRAR GRUPO
    // =====================================================

    private static final String INSERTAR = """
            INSERT INTO grupos (
                id_grado,
                id_ciclo,
                nombre,
                estado
            )
            VALUES (?, ?, ?, ?)
            """;


    // =====================================================
    // CONSULTAS DE BUSQUEDA
    // =====================================================

    private static final String BUSCAR_POR_ID =
            SELECT_BASE + """
                    WHERE g.id_grupo = ?
                    """;

    private static final String
            BUSCAR_POR_NOMBRE_GRADO_CICLO =
            SELECT_BASE + """
                    WHERE g.nombre = ?
                      AND g.id_grado = ?
                      AND g.id_ciclo = ?
                    """;


    // =====================================================
    // CONSULTAS DE LISTADO
    // =====================================================

    private static final String LISTAR_TODOS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_CICLO =
            SELECT_BASE + """
                    WHERE g.id_ciclo = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_GRADO =
            SELECT_BASE + """
                    WHERE g.id_grado = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_ESTADO =
            SELECT_BASE + """
                    WHERE g.estado = ?
                    """ + ORDENAR;


    // =====================================================
    // COMPROBAR EXISTENCIA DE GRADO
    // =====================================================

    private static final String EXISTE_GRADO = """
            SELECT 1
            FROM grados
            WHERE id_grado = ?
            LIMIT 1
            """;


    // =====================================================
    // COMPROBAR EXISTENCIA DE CICLO ESCOLAR
    // =====================================================

    private static final String EXISTE_CICLO = """
            SELECT 1
            FROM ciclos_escolares
            WHERE id_ciclo = ?
            LIMIT 1
            """;


    // =====================================================
    // BLOQUEAR REGISTRO DEL GRUPO
    // =====================================================

    private static final String BLOQUEAR_GRUPO = """
            SELECT id_grupo
            FROM grupos
            WHERE id_grupo = ?
            FOR UPDATE
            """;


    // =====================================================
    // CONSULTAR GRUPO MEDIANTE LECTURA ACTUAL
    // =====================================================

    private static final String
            BUSCAR_POR_ID_PARA_ACTUALIZAR =
            BUSCAR_POR_ID + """
                    FOR UPDATE OF g
                    """;


    // =====================================================
    // MODIFICAR GRUPO
    // =====================================================

    private static final String MODIFICAR_GRUPO = """
            UPDATE grupos
            SET nombre = ?
            WHERE id_grupo = ?
            """;


    // =====================================================
    // CAMBIAR ESTADO DEL GRUPO
    // =====================================================

    private static final String CAMBIAR_ESTADO = """
            UPDATE grupos
            SET estado = ?
            WHERE id_grupo = ?
              AND estado <> ?
            """;


    // =====================================================
    // COMPROBAR NOMBRE DUPLICADO
    // =====================================================

    private static final String EXISTE_NOMBRE_DUPLICADO = """
            SELECT 1
            FROM grupos
            WHERE nombre = ?
              AND id_grado = ?
              AND id_ciclo = ?
              AND id_grupo <> ?
            LIMIT 1
            """;


    // =====================================================
    // COMPROBAR INSCRIPCIONES ACTIVAS
    // =====================================================

    private static final String
            TIENE_INSCRIPCIONES_ACTIVAS = """
            SELECT id_alumno_grupo
            FROM alumnos_grupos
            WHERE id_grupo = ?
              AND estado = TRUE
              AND fecha_retiro IS NULL
            LIMIT 1
            """;


    // =====================================================
    // COMPROBAR INSCRIPCIONES ACTIVAS EN TRANSACCION
    // =====================================================

    private static final String
            TIENE_INSCRIPCIONES_ACTIVAS_PARA_ACTUALIZAR =
            TIENE_INSCRIPCIONES_ACTIVAS + """
                    FOR UPDATE
                    """;


    // =====================================================
    // CONSULTA ANTERIOR DE ASIGNACIONES DOCENTES ACTIVAS
    // Se conserva por compatibilidad.
    // =====================================================

    private static final String
            TIENE_ASIGNACIONES_DOCENTES_ACTIVAS = """
            SELECT 1
            FROM asignaciones_docentes
            WHERE id_grupo = ?
              AND estado = 2
              AND (
                  fecha_fin IS NULL
                  OR fecha_fin >= CURDATE()
              )
            LIMIT 1
            """;


    // =====================================================
    // NUEVA CONSULTA DE ASIGNACIONES DOCENTES PENDIENTES
    //
    // OPCION A: BLOQUEO ESTRICTO
    //
    // 1 = PROGRAMADA
    // 2 = ACTIVA
    //
    // No se excluyen asignaciones vencidas.
    // =====================================================

    private static final String
            TIENE_ASIGNACIONES_DOCENTES_PENDIENTES = """
            SELECT id_asignacion
            FROM asignaciones_docentes
            WHERE id_grupo = ?
              AND estado IN (1, 2)
            LIMIT 1
            """;


    // =====================================================
    // CONSULTA TRANSACCIONAL DE ASIGNACIONES PENDIENTES
    // =====================================================

    private static final String
            TIENE_ASIGNACIONES_PENDIENTES_PARA_ACTUALIZAR =
            TIENE_ASIGNACIONES_DOCENTES_PENDIENTES + """
                    FOR UPDATE
                    """;


    // =====================================================
    // GUARDAR GRUPO
    // =====================================================

    public GrupoDirector guardar(
            GrupoDirector grupo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             INSERTAR,
                             Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setInt(
                    1,
                    grupo.getIdGrado()
            );

            sentencia.setInt(
                    2,
                    grupo.getIdCiclo()
            );

            sentencia.setString(
                    3,
                    grupo.getNombre()
            );

            sentencia.setBoolean(
                    4,
                    grupo.getEstado()
            );

            if (sentencia.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo registrar el grupo."
                );
            }

            try (ResultSet claves =
                         sentencia.getGeneratedKeys()) {

                if (!claves.next()) {

                    throw new SQLException(
                            "No se obtuvo el identificador "
                                    + "del grupo registrado."
                    );
                }

                int idGrupo = claves.getInt(1);

                grupo.setIdGrupo(idGrupo);

                return buscarPorId(
                        conexion,
                        idGrupo
                ).orElseThrow(
                        () -> new SQLException(
                                "No se pudo recuperar "
                                        + "el grupo registrado."
                        )
                );
            }
        }
    }


    // =====================================================
    // BUSCAR GRUPO POR ID
    // =====================================================

    public Optional<GrupoDirector> buscarPorId(
            int idGrupo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion,
                    idGrupo
            );
        }
    }

    public Optional<GrupoDirector> buscarPorId(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID,
                idGrupo
        );
    }


    // =====================================================
    // BUSCAR GRUPO POR NOMBRE, GRADO Y CICLO
    // =====================================================

    public Optional<GrupoDirector>
    buscarPorNombreGradoCiclo(
            String nombre,
            int idGrado,
            int idCiclo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_NOMBRE_GRADO_CICLO)) {

            sentencia.setString(
                    1,
                    nombre
            );

            sentencia.setInt(
                    2,
                    idGrado
            );

            sentencia.setInt(
                    3,
                    idCiclo
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearGrupo(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // LISTAR TODOS LOS GRUPOS
    // =====================================================

    public List<GrupoDirector> listarTodos()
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
    // LISTAR GRUPOS POR CICLO ESCOLAR
    // =====================================================

    public List<GrupoDirector> listarPorCiclo(
            int idCiclo)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_POR_CICLO,
                idCiclo
        );
    }


    // =====================================================
    // LISTAR GRUPOS POR GRADO
    // =====================================================

    public List<GrupoDirector> listarPorGrado(
            int idGrado)
            throws SQLException {

        return listarPorIdentificador(
                LISTAR_POR_GRADO,
                idGrado
        );
    }


    // =====================================================
    // LISTAR GRUPOS POR ESTADO
    // =====================================================

    public List<GrupoDirector> listarPorEstado(
            boolean estado)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_POR_ESTADO)) {

            sentencia.setBoolean(
                    1,
                    estado
            );

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE GRADO
    // =====================================================

    public boolean existeGrado(
            int idGrado)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeGrado(
                    conexion,
                    idGrado
            );
        }
    }

    public boolean existeGrado(
            Connection conexion,
            int idGrado)
            throws SQLException {

        return existeRegistro(
                conexion,
                EXISTE_GRADO,
                idGrado
        );
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE CICLO ESCOLAR
    // =====================================================

    public boolean existeCiclo(
            int idCiclo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeCiclo(
                    conexion,
                    idCiclo
            );
        }
    }

    public boolean existeCiclo(
            Connection conexion,
            int idCiclo)
            throws SQLException {

        return existeRegistro(
                conexion,
                EXISTE_CICLO,
                idCiclo
        );
    }


    // =====================================================
    // BUSCAR Y BLOQUEAR GRUPO
    // =====================================================

    public Optional<GrupoDirector>
    buscarPorIdParaActualizar(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        validarTransaccion(conexion);

        validarIdGrupo(idGrupo);

        // Bloquear primero el registro principal.

        if (!existeRegistro(
                conexion,
                BLOQUEAR_GRUPO,
                idGrupo)) {

            return Optional.empty();
        }

        // Recuperar el estado actual del grupo
        // mediante una lectura con bloqueo.

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID_PARA_ACTUALIZAR,
                idGrupo
        );
    }


    // =====================================================
    // MODIFICAR NOMBRE DEL GRUPO
    // =====================================================

    public boolean modificarGrupo(
            Connection conexion,
            int idGrupo,
            String nombre)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             MODIFICAR_GRUPO)) {

            sentencia.setString(
                    1,
                    nombre
            );

            sentencia.setInt(
                    2,
                    idGrupo
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // CAMBIAR ESTADO DEL GRUPO
    // =====================================================

    public boolean cambiarEstado(
            Connection conexion,
            int idGrupo,
            boolean nuevoEstado)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             CAMBIAR_ESTADO)) {

            sentencia.setBoolean(
                    1,
                    nuevoEstado
            );

            sentencia.setInt(
                    2,
                    idGrupo
            );

            sentencia.setBoolean(
                    3,
                    nuevoEstado
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // COMPROBAR NOMBRE DUPLICADO
    // =====================================================

    public boolean existeNombreDuplicado(
            Connection conexion,
            String nombre,
            int idGrado,
            int idCiclo,
            int idGrupoExcluir)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             EXISTE_NOMBRE_DUPLICADO)) {

            sentencia.setString(
                    1,
                    nombre
            );

            sentencia.setInt(
                    2,
                    idGrado
            );

            sentencia.setInt(
                    3,
                    idCiclo
            );

            sentencia.setInt(
                    4,
                    idGrupoExcluir
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // COMPROBAR INSCRIPCIONES ACTIVAS
    // =====================================================

    public boolean tieneInscripcionesActivas(
            int idGrupo)
            throws SQLException {

        validarIdGrupo(idGrupo);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeRegistro(
                    conexion,
                    TIENE_INSCRIPCIONES_ACTIVAS,
                    idGrupo
            );
        }
    }


    // =====================================================
    // COMPROBAR INSCRIPCIONES ACTIVAS EN TRANSACCION
    //
    // El Service debe bloquear primero al grupo.
    // =====================================================

    public boolean tieneInscripcionesActivas(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        validarIdGrupo(idGrupo);

        validarTransaccion(conexion);

        return existeRegistro(
                conexion,
                TIENE_INSCRIPCIONES_ACTIVAS_PARA_ACTUALIZAR,
                idGrupo
        );
    }


    // =====================================================
    // COMPROBAR ASIGNACIONES DOCENTES ACTIVAS
    //
    // Se conserva el comportamiento anterior.
    // =====================================================

    public boolean tieneAsignacionesDocentesActivas(
            int idGrupo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return tieneAsignacionesDocentesActivas(
                    conexion,
                    idGrupo
            );
        }
    }

    public boolean tieneAsignacionesDocentesActivas(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        return existeRegistro(
                conexion,
                TIENE_ASIGNACIONES_DOCENTES_ACTIVAS,
                idGrupo
        );
    }


    // =====================================================
    // NUEVO: COMPROBAR ASIGNACIONES DOCENTES PENDIENTES
    // =====================================================

    public boolean tieneAsignacionesDocentesPendientes(
            int idGrupo)
            throws SQLException {

        validarIdGrupo(idGrupo);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeRegistro(
                    conexion,
                    TIENE_ASIGNACIONES_DOCENTES_PENDIENTES,
                    idGrupo
            );
        }
    }


    // =====================================================
    // NUEVO: COMPROBAR ASIGNACIONES PENDIENTES
    // DENTRO DE UNA TRANSACCION
    //
    // El Service debe bloquear primero al grupo.
    // =====================================================

    public boolean tieneAsignacionesDocentesPendientes(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        validarIdGrupo(idGrupo);

        validarTransaccion(conexion);

        return existeRegistro(
                conexion,
                TIENE_ASIGNACIONES_PENDIENTES_PARA_ACTUALIZAR,
                idGrupo
        );
    }


    // =====================================================
    // METODO AUXILIAR: BUSCAR POR IDENTIFICADOR
    // =====================================================

    private Optional<GrupoDirector>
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
                            mapearGrupo(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // METODO AUXILIAR: LISTAR POR IDENTIFICADOR
    // =====================================================

    private List<GrupoDirector>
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
    // METODO AUXILIAR: EJECUTAR LISTADO
    // =====================================================

    private List<GrupoDirector> ejecutarListado(
            PreparedStatement sentencia)
            throws SQLException {

        List<GrupoDirector> grupos =
                new ArrayList<>();

        try (ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                grupos.add(
                        mapearGrupo(resultado)
                );
            }
        }

        return grupos;
    }


    // =====================================================
    // VALIDAR IDENTIFICADOR DEL GRUPO
    // =====================================================

    private void validarIdGrupo(
            int idGrupo) {

        if (idGrupo <= 0) {

            throw new IllegalArgumentException(
                    "El ID del grupo debe "
                            + "ser mayor que cero."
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

    private GrupoDirector mapearGrupo(
            ResultSet resultado)
            throws SQLException {

        GrupoDirector grupo =
                new GrupoDirector();

        grupo.setIdGrupo(
                resultado.getInt("id_grupo")
        );

        grupo.setIdGrado(
                resultado.getInt("id_grado")
        );

        grupo.setIdCiclo(
                resultado.getInt("id_ciclo")
        );

        grupo.setNombre(
                resultado.getString("nombre")
        );

        grupo.setEstado(
                resultado.getBoolean("estado")
        );

        grupo.setNombreGrado(
                resultado.getString("nombre_grado")
        );

        grupo.setNombreCiclo(
                resultado.getString("nombre_ciclo")
        );

        grupo.setNombreNivel(
                resultado.getString("nombre_nivel")
        );

        return grupo;
    }
}