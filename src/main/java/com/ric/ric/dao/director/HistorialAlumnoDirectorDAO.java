package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.HistorialAlumnoDirector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HistorialAlumnoDirectorDAO {

    // =====================================================
    // CONSULTAS SQL
    // =====================================================

    private static final String SELECT_BASE = """
            SELECT
                h.id_historial,
                h.id_alumno,
                h.id_usuario,
                h.tipo_modificacion,
                h.campo_modificado,
                h.valor_anterior,
                h.valor_nuevo,
                h.motivo,
                h.fecha_modificacion,
                a.matricula AS matricula_alumno,
                CONCAT(a.nombres, ' ', a.apellidos)
                    AS nombre_alumno,
                u.nombre AS nombre_usuario
            FROM historial_alumnos h
            INNER JOIN alumnos a
                ON h.id_alumno = a.id_alumno
            INNER JOIN usuarios u
                ON h.id_usuario = u.id_usuario
            """;

    private static final String ORDER_BY = """
             ORDER BY
                h.fecha_modificacion DESC,
                h.id_historial DESC
            """;

    private static final String INSERT_SQL = """
            INSERT INTO historial_alumnos (
                id_alumno,
                id_usuario,
                tipo_modificacion,
                campo_modificado,
                valor_anterior,
                valor_nuevo,
                motivo
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;


    // =====================================================
    // GUARDAR REGISTRO HISTORICO
    //
    // Utiliza la misma conexion y transaccion
    // que la modificacion del alumno.
    // =====================================================

    public HistorialAlumnoDirector guardar(
            Connection conexion,
            HistorialAlumnoDirector historial)
            throws SQLException {

        validarTransaccion(conexion);

        validarHistorial(historial);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             INSERT_SQL,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            sentencia.setInt(
                    1,
                    historial.getIdAlumno()
            );

            sentencia.setInt(
                    2,
                    historial.getIdUsuario()
            );

            sentencia.setString(
                    3,
                    historial.getTipoModificacion()
            );

            sentencia.setString(
                    4,
                    historial.getCampoModificado()
            );

            establecerTextoOpcional(
                    sentencia,
                    5,
                    historial.getValorAnterior()
            );

            establecerTextoOpcional(
                    sentencia,
                    6,
                    historial.getValorNuevo()
            );

            sentencia.setString(
                    7,
                    historial.getMotivo()
            );

            int filasAfectadas =
                    sentencia.executeUpdate();

            if (filasAfectadas != 1) {

                throw new SQLException(
                        "No se pudo guardar el "
                                + "historial del alumno."
                );
            }

            int idGenerado;

            try (ResultSet claves =
                         sentencia.getGeneratedKeys()) {

                if (!claves.next()) {

                    throw new SQLException(
                            "No se pudo obtener el ID "
                                    + "del registro histórico."
                    );
                }

                idGenerado = claves.getInt(1);
            }

            return buscarPorId(
                    conexion,
                    idGenerado
            ).orElseThrow(
                    () -> new SQLException(
                            "No se pudo recuperar "
                                    + "el historial registrado."
                    )
            );
        }
    }


    // =====================================================
    // BUSCAR HISTORIAL POR ID
    // =====================================================

    public Optional<HistorialAlumnoDirector> buscarPorId(
            int idHistorial)
            throws SQLException {

        validarId(
                idHistorial,
                "historial"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion,
                    idHistorial
            );
        }
    }


    // =====================================================
    // BUSCAR HISTORIAL CON CONEXION EXISTENTE
    // =====================================================

    public Optional<HistorialAlumnoDirector> buscarPorId(
            Connection conexion,
            int idHistorial)
            throws SQLException {

        validarId(
                idHistorial,
                "historial"
        );

        String consulta =
                SELECT_BASE
                        + " WHERE h.id_historial = ?";

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    idHistorial
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearHistorial(resultado)
                    );
                }

                return Optional.empty();
            }
        }
    }


    // =====================================================
    // LISTAR TODO EL HISTORIAL
    // =====================================================

    public List<HistorialAlumnoDirector> listarTodos()
            throws SQLException {

        String consulta =
                SELECT_BASE + ORDER_BY;

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // LISTAR HISTORIAL POR ALUMNO
    // =====================================================

    public List<HistorialAlumnoDirector> listarPorAlumno(
            int idAlumno)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        String consulta =
                SELECT_BASE
                        + " WHERE h.id_alumno = ?"
                        + ORDER_BY;

        return listarPorIdentificador(
                consulta,
                idAlumno
        );
    }


    // =====================================================
    // LISTAR HISTORIAL POR USUARIO RESPONSABLE
    // =====================================================

    public List<HistorialAlumnoDirector> listarPorUsuario(
            int idUsuario)
            throws SQLException {

        validarId(
                idUsuario,
                "usuario"
        );

        String consulta =
                SELECT_BASE
                        + " WHERE h.id_usuario = ?"
                        + ORDER_BY;

        return listarPorIdentificador(
                consulta,
                idUsuario
        );
    }


    // =====================================================
    // LISTAR HISTORIAL POR TIPO DE MODIFICACION
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarPorTipoModificacion(
            String tipoModificacion)
            throws SQLException {

        validarTexto(
                tipoModificacion,
                50,
                "tipo de modificación"
        );

        String consulta =
                SELECT_BASE
                        + " WHERE h.tipo_modificacion = ?"
                        + ORDER_BY;

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setString(
                    1,
                    tipoModificacion
            );

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // LISTAR HISTORIAL POR CAMPO MODIFICADO
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarPorCampoModificado(
            String campoModificado)
            throws SQLException {

        validarTexto(
                campoModificado,
                50,
                "campo modificado"
        );

        String consulta =
                SELECT_BASE
                        + " WHERE h.campo_modificado = ?"
                        + ORDER_BY;

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setString(
                    1,
                    campoModificado
            );

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // LISTAR HISTORIAL DE UN ALUMNO POR TIPO
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarPorAlumnoYTipo(
            int idAlumno,
            String tipoModificacion)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        validarTexto(
                tipoModificacion,
                50,
                "tipo de modificación"
        );

        String consulta =
                SELECT_BASE
                        + " WHERE h.id_alumno = ?"
                        + " AND h.tipo_modificacion = ?"
                        + ORDER_BY;

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    idAlumno
            );

            sentencia.setString(
                    2,
                    tipoModificacion
            );

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // BUSCAR ULTIMO CAMBIO DE ESTADO
    //
    // Permitira consultar la ultima baja
    // o reincorporacion registrada.
    // =====================================================

    public Optional<HistorialAlumnoDirector>
    buscarUltimoCambioEstado(
            int idAlumno)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return consultarUltimoCambioEstado(
                    conexion,
                    idAlumno,
                    false
            );
        }
    }


    // =====================================================
    // BUSCAR ULTIMO CAMBIO DE ESTADO
    // DENTRO DE UNA TRANSACCION
    // =====================================================

    public Optional<HistorialAlumnoDirector>
    buscarUltimoCambioEstado(
            Connection conexion,
            int idAlumno)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idAlumno,
                "alumno"
        );

        return consultarUltimoCambioEstado(
                conexion,
                idAlumno,
                true
        );
    }


    // =====================================================
    // EJECUTAR CONSULTA DEL ULTIMO CAMBIO DE ESTADO
    // =====================================================

    private Optional<HistorialAlumnoDirector>
    consultarUltimoCambioEstado(
            Connection conexion,
            int idAlumno,
            boolean bloquear)
            throws SQLException {

        String consulta =
                SELECT_BASE
                        + " WHERE h.id_alumno = ?"
                        + " AND h.campo_modificado = ?"
                        + ORDER_BY
                        + " LIMIT 1";

        if (bloquear) {

            consulta += " FOR UPDATE OF h";
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    idAlumno
            );

            sentencia.setString(
                    2,
                    HistorialAlumnoDirector.CAMPO_ESTADO
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearHistorial(resultado)
                    );
                }

                return Optional.empty();
            }
        }
    }


    // =====================================================
    // COMPROBAR SI UN USUARIO ES DIRECTOR ACTIVO
    // =====================================================

    public boolean esDirectorActivo(
            int idUsuario)
            throws SQLException {

        validarId(
                idUsuario,
                "usuario"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return consultarDirectorActivo(
                    conexion,
                    idUsuario,
                    false
            );
        }
    }


    // =====================================================
    // COMPROBAR Y BLOQUEAR DIRECTOR ACTIVO
    // DENTRO DE UNA TRANSACCION
    // =====================================================

    public boolean esDirectorActivo(
            Connection conexion,
            int idUsuario)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idUsuario,
                "usuario"
        );

        return consultarDirectorActivo(
                conexion,
                idUsuario,
                true
        );
    }


    // =====================================================
    // EJECUTAR VALIDACION DEL DIRECTOR
    // =====================================================

    private boolean consultarDirectorActivo(
            Connection conexion,
            int idUsuario,
            boolean bloquear)
            throws SQLException {

        String consulta = """
                SELECT id_usuario
                FROM usuarios
                WHERE id_usuario = ?
                  AND rol = 'DIRECTOR'
                  AND estado = TRUE
                """;

        if (bloquear) {

            consulta += " FOR UPDATE";
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1,
                    idUsuario
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // COMPROBAR SI EL ALUMNO TIENE HISTORIAL
    // =====================================================

    public boolean tieneHistorial(
            int idAlumno)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        String consulta = """
                SELECT id_historial
                FROM historial_alumnos
                WHERE id_alumno = ?
                LIMIT 1
                """;

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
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
    // LISTAR POR IDENTIFICADOR
    // =====================================================

    private List<HistorialAlumnoDirector>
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
    // EJECUTAR LISTADO
    // =====================================================

    private List<HistorialAlumnoDirector> ejecutarListado(
            PreparedStatement sentencia)
            throws SQLException {

        List<HistorialAlumnoDirector> historial =
                new ArrayList<>();

        try (ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                historial.add(
                        mapearHistorial(resultado)
                );
            }
        }

        return historial;
    }


    // =====================================================
    // ESTABLECER VALORES DE TEXTO OPCIONALES
    // =====================================================

    private void establecerTextoOpcional(
            PreparedStatement sentencia,
            int posicion,
            String valor)
            throws SQLException {

        if (valor == null) {

            sentencia.setNull(
                    posicion,
                    Types.LONGVARCHAR
            );

        } else {

            sentencia.setString(
                    posicion,
                    valor
            );
        }
    }


    // =====================================================
    // VALIDAR DATOS DEL REGISTRO HISTORICO
    // =====================================================

    private void validarHistorial(
            HistorialAlumnoDirector historial) {

        if (historial == null) {

            throw new IllegalArgumentException(
                    "El registro histórico es obligatorio."
            );
        }

        validarId(
                historial.getIdAlumno(),
                "alumno"
        );

        validarId(
                historial.getIdUsuario(),
                "usuario"
        );

        validarTexto(
                historial.getTipoModificacion(),
                50,
                "tipo de modificación"
        );

        validarTexto(
                historial.getCampoModificado(),
                50,
                "campo modificado"
        );

        validarTexto(
                historial.getMotivo(),
                255,
                "motivo"
        );
    }


    // =====================================================
    // VALIDAR TEXTO OBLIGATORIO
    // =====================================================

    private void validarTexto(
            String valor,
            int longitudMaxima,
            String campo) {

        if (valor == null || valor.isBlank()) {

            throw new IllegalArgumentException(
                    "El campo "
                            + campo
                            + " es obligatorio."
            );
        }

        if (valor.codePointCount(0, valor.length())
                > longitudMaxima) {

            throw new IllegalArgumentException(
                    "El campo "
                            + campo
                            + " no puede superar "
                            + longitudMaxima
                            + " caracteres."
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
    // MAPEAR RESULTADO SQL AL MODELO JAVA
    // =====================================================

    private HistorialAlumnoDirector mapearHistorial(
            ResultSet resultado)
            throws SQLException {

        HistorialAlumnoDirector historial =
                new HistorialAlumnoDirector();

        historial.setIdHistorial(
                resultado.getInt("id_historial")
        );

        historial.setIdAlumno(
                resultado.getInt("id_alumno")
        );

        historial.setIdUsuario(
                resultado.getInt("id_usuario")
        );

        historial.setTipoModificacion(
                resultado.getString("tipo_modificacion")
        );

        historial.setCampoModificado(
                resultado.getString("campo_modificado")
        );

        historial.setValorAnterior(
                resultado.getString("valor_anterior")
        );

        historial.setValorNuevo(
                resultado.getString("valor_nuevo")
        );

        historial.setMotivo(
                resultado.getString("motivo")
        );

        Timestamp fechaModificacion =
                resultado.getTimestamp(
                        "fecha_modificacion"
                );

        historial.setFechaModificacion(
                fechaModificacion == null
                        ? null
                        : fechaModificacion.toLocalDateTime()
        );

        // Datos complementarios obtenidos mediante JOIN.

        historial.setMatriculaAlumno(
                resultado.getString("matricula_alumno")
        );

        historial.setNombreAlumno(
                resultado.getString("nombre_alumno")
        );

        historial.setNombreUsuario(
                resultado.getString("nombre_usuario")
        );

        return historial;
    }
}