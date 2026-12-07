package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.ProfesorDirector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProfesorDirectorDAO {

    // =====================================================
    // CONSULTAS SQL BASE
    // =====================================================

    private static final String SELECT_BASE = """
            SELECT
                p.id_profesor,
                p.id_usuario,
                p.numero_empleado,
                u.nombre,
                u.correo,
                u.estado,
                u.fecha_creacion
            FROM profesores p
            INNER JOIN usuarios u
                ON p.id_usuario = u.id_usuario
            WHERE u.rol = 'PROFESOR'
            """;

    private static final String ORDENAR = """
            ORDER BY u.nombre,
                     p.id_profesor
            """;


    // =====================================================
    // CONSULTAS DE BUSQUEDA
    // =====================================================

    private static final String BUSCAR_POR_ID =
            SELECT_BASE + """
                    AND p.id_profesor = ?
                    """;

    private static final String BUSCAR_POR_ID_USUARIO =
            SELECT_BASE + """
                    AND p.id_usuario = ?
                    """;

    private static final String BUSCAR_POR_CORREO =
            SELECT_BASE + """
                    AND u.correo = ?
                    """;

    private static final String BUSCAR_POR_NUMERO_EMPLEADO =
            SELECT_BASE + """
                    AND p.numero_empleado = ?
                    """;

    private static final String LISTAR_TODOS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_ESTADO =
            SELECT_BASE + """
                    AND u.estado = ?
                    """ + ORDENAR;


    // =====================================================
    // CONSULTAS DE EXISTENCIA
    // =====================================================

    private static final String EXISTE_CORREO = """
            SELECT 1
            FROM usuarios
            WHERE correo = ?
            LIMIT 1
            """;

    private static final String EXISTE_NUMERO_EMPLEADO = """
            SELECT 1
            FROM profesores
            WHERE numero_empleado = ?
            LIMIT 1
            """;


    // =====================================================
    // CONSULTAS DE DUPLICADOS PARA MODIFICACION
    // =====================================================

    private static final String EXISTE_CORREO_DUPLICADO = """
            SELECT 1
            FROM usuarios
            WHERE correo = ?
              AND id_usuario <> ?
            LIMIT 1
            """;

    private static final String
            EXISTE_NUMERO_EMPLEADO_DUPLICADO = """
            SELECT 1
            FROM profesores
            WHERE numero_empleado = ?
              AND id_profesor <> ?
            LIMIT 1
            """;


    // =====================================================
    // CONSULTA PARA BLOQUEO TRANSACCIONAL
    // =====================================================

    private static final String
            BUSCAR_POR_ID_PARA_ACTUALIZAR =
            BUSCAR_POR_ID + """
                    FOR UPDATE
                    """;


    // =====================================================
    // CONSULTAS DE MODIFICACION
    // =====================================================

    private static final String MODIFICAR_USUARIO = """
            UPDATE usuarios
            SET nombre = ?,
                correo = ?
            WHERE id_usuario = ?
              AND rol = 'PROFESOR'
            """;

    private static final String MODIFICAR_PROFESOR = """
            UPDATE profesores
            SET numero_empleado = ?
            WHERE id_profesor = ?
            """;


    // =====================================================
    // CONSULTA PARA CAMBIAR ESTADO
    // =====================================================

    private static final String CAMBIAR_ESTADO = """
            UPDATE usuarios
            SET estado = ?
            WHERE id_usuario = ?
              AND rol = 'PROFESOR'
              AND estado <> ?
            """;


    // =====================================================
    // CONSULTA DE ASIGNACIONES DOCENTES ACTIVAS
    // =====================================================

    private static final String
            TIENE_ASIGNACIONES_DOCENTES_ACTIVAS = """
            SELECT 1
            FROM asignaciones_docentes
            WHERE id_profesor = ?
              AND estado = 2
              AND (
                    fecha_fin IS NULL
                    OR fecha_fin >= CURDATE()
                  )
            LIMIT 1
            """;


    // =====================================================
    // BUSCAR PROFESOR POR ID
    // =====================================================

    public Optional<ProfesorDirector> buscarPorId(
            int idProfesor)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion,
                    idProfesor
            );
        }
    }

    public Optional<ProfesorDirector> buscarPorId(
            Connection conexion,
            int idProfesor)
            throws SQLException {

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID,
                idProfesor
        );
    }


    // =====================================================
    // BUSCAR PROFESOR POR ID DE USUARIO
    // =====================================================

    public Optional<ProfesorDirector> buscarPorIdUsuario(
            int idUsuario)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorIdUsuario(
                    conexion,
                    idUsuario
            );
        }
    }

    public Optional<ProfesorDirector> buscarPorIdUsuario(
            Connection conexion,
            int idUsuario)
            throws SQLException {

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID_USUARIO,
                idUsuario
        );
    }


    // =====================================================
    // BUSCAR PROFESOR POR CORREO
    // =====================================================

    public Optional<ProfesorDirector> buscarPorCorreo(
            String correo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorCorreo(
                    conexion,
                    correo
            );
        }
    }

    public Optional<ProfesorDirector> buscarPorCorreo(
            Connection conexion,
            String correo)
            throws SQLException {

        return buscarPorTexto(
                conexion,
                BUSCAR_POR_CORREO,
                correo
        );
    }


    // =====================================================
    // BUSCAR POR NUMERO DE EMPLEADO
    // =====================================================

    public Optional<ProfesorDirector>
    buscarPorNumeroEmpleado(
            String numeroEmpleado)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorNumeroEmpleado(
                    conexion,
                    numeroEmpleado
            );
        }
    }

    public Optional<ProfesorDirector>
    buscarPorNumeroEmpleado(
            Connection conexion,
            String numeroEmpleado)
            throws SQLException {

        if (numeroEmpleado == null
                || numeroEmpleado.isBlank()) {

            return Optional.empty();
        }

        return buscarPorTexto(
                conexion,
                BUSCAR_POR_NUMERO_EMPLEADO,
                numeroEmpleado
        );
    }


    // =====================================================
    // LISTAR TODOS LOS PROFESORES
    // =====================================================

    public List<ProfesorDirector> listarTodos()
            throws SQLException {

        List<ProfesorDirector> profesores =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_TODOS);

             ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                profesores.add(
                        mapearProfesor(resultado)
                );
            }
        }

        return profesores;
    }


    // =====================================================
    // LISTAR PROFESORES POR ESTADO
    // =====================================================

    public List<ProfesorDirector> listarPorEstado(
            boolean estado)
            throws SQLException {

        List<ProfesorDirector> profesores =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_POR_ESTADO)) {

            sentencia.setBoolean(1, estado);

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                while (resultado.next()) {

                    profesores.add(
                            mapearProfesor(resultado)
                    );
                }
            }
        }

        return profesores;
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE CORREO
    // =====================================================

    public boolean existeCorreo(
            String correo)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeCorreo(
                    conexion,
                    correo
            );
        }
    }

    public boolean existeCorreo(
            Connection conexion,
            String correo)
            throws SQLException {

        return existeRegistro(
                conexion,
                EXISTE_CORREO,
                correo
        );
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE NUMERO DE EMPLEADO
    // =====================================================

    public boolean existeNumeroEmpleado(
            String numeroEmpleado)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeNumeroEmpleado(
                    conexion,
                    numeroEmpleado
            );
        }
    }

    public boolean existeNumeroEmpleado(
            Connection conexion,
            String numeroEmpleado)
            throws SQLException {

        if (numeroEmpleado == null
                || numeroEmpleado.isBlank()) {

            return false;
        }

        return existeRegistro(
                conexion,
                EXISTE_NUMERO_EMPLEADO,
                numeroEmpleado
        );
    }


    // =====================================================
    // COMPROBAR CORREO DUPLICADO EXCLUYENDO AL USUARIO
    // =====================================================

    public boolean existeCorreoDuplicado(
            Connection conexion,
            String correo,
            int idUsuario)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             EXISTE_CORREO_DUPLICADO)) {

            sentencia.setString(
                    1, correo
            );

            sentencia.setInt(
                    2, idUsuario
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // COMPROBAR NUMERO DE EMPLEADO DUPLICADO
    // EXCLUYENDO AL PROFESOR ACTUAL
    // =====================================================

    public boolean existeNumeroEmpleadoDuplicado(
            Connection conexion,
            String numeroEmpleado,
            int idProfesor)
            throws SQLException {

        if (numeroEmpleado == null
                || numeroEmpleado.isBlank()) {

            return false;
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             EXISTE_NUMERO_EMPLEADO_DUPLICADO)) {

            sentencia.setString(
                    1, numeroEmpleado
            );

            sentencia.setInt(
                    2, idProfesor
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // BUSCAR Y BLOQUEAR PROFESOR PARA ACTUALIZACION
    // =====================================================

    public Optional<ProfesorDirector>
    buscarPorIdParaActualizar(
            Connection conexion,
            int idProfesor)
            throws SQLException {

        validarTransaccion(conexion);

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID_PARA_ACTUALIZAR,
                idProfesor
        );
    }


    // =====================================================
    // MODIFICAR DATOS DE LA CUENTA DE USUARIO
    // =====================================================

    public boolean modificarUsuario(
            Connection conexion,
            int idUsuario,
            String nombre,
            String correo)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             MODIFICAR_USUARIO)) {

            sentencia.setString(
                    1, nombre
            );

            sentencia.setString(
                    2, correo
            );

            sentencia.setInt(
                    3, idUsuario
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // MODIFICAR DATOS LABORALES DEL PROFESOR
    // =====================================================

    public boolean modificarProfesor(
            Connection conexion,
            int idProfesor,
            String numeroEmpleado)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             MODIFICAR_PROFESOR)) {

            if (numeroEmpleado == null
                    || numeroEmpleado.isBlank()) {

                sentencia.setNull(
                        1,
                        Types.VARCHAR
                );

            } else {

                sentencia.setString(
                        1,
                        numeroEmpleado
                );
            }

            sentencia.setInt(
                    2, idProfesor
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // CAMBIAR ESTADO DE LA CUENTA DEL PROFESOR
    // =====================================================

    public boolean cambiarEstado(
            Connection conexion,
            int idUsuario,
            boolean nuevoEstado)
            throws SQLException {

        validarTransaccion(conexion);

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             CAMBIAR_ESTADO)) {

            sentencia.setBoolean(
                    1, nuevoEstado
            );

            sentencia.setInt(
                    2, idUsuario
            );

            sentencia.setBoolean(
                    3, nuevoEstado
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // COMPROBAR ASIGNACIONES DOCENTES ACTIVAS
    // =====================================================

    public boolean tieneAsignacionesDocentesActivas(
            int idProfesor)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return tieneAsignacionesDocentesActivas(
                    conexion,
                    idProfesor
            );
        }
    }

    public boolean tieneAsignacionesDocentesActivas(
            Connection conexion,
            int idProfesor)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             TIENE_ASIGNACIONES_DOCENTES_ACTIVAS)) {

            sentencia.setInt(
                    1, idProfesor
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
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
                    "La operación requiere una "
                            + "transacción activa."
            );
        }
    }


    // =====================================================
    // METODO AUXILIAR: BUSCAR POR IDENTIFICADOR
    // =====================================================

    private Optional<ProfesorDirector>
    buscarPorIdentificador(
            Connection conexion,
            String consulta,
            int identificador)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setInt(
                    1, identificador
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearProfesor(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // METODO AUXILIAR: BUSCAR POR TEXTO
    // =====================================================

    private Optional<ProfesorDirector> buscarPorTexto(
            Connection conexion,
            String consulta,
            String valor)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setString(
                    1, valor
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearProfesor(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // METODO AUXILIAR: COMPROBAR EXISTENCIA
    // =====================================================

    private boolean existeRegistro(
            Connection conexion,
            String consulta,
            String valor)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setString(
                    1, valor
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // MAPEAR RESULTADO SQL A OBJETO JAVA
    // =====================================================

    private ProfesorDirector mapearProfesor(
            ResultSet resultado)
            throws SQLException {

        ProfesorDirector profesor =
                new ProfesorDirector();

        profesor.setIdProfesor(
                resultado.getInt("id_profesor")
        );

        profesor.setIdUsuario(
                resultado.getInt("id_usuario")
        );

        profesor.setNombre(
                resultado.getString("nombre")
        );

        profesor.setCorreo(
                resultado.getString("correo")
        );

        profesor.setNumeroEmpleado(
                resultado.getString("numero_empleado")
        );

        profesor.setEstado(
                resultado.getBoolean("estado")
        );

        Timestamp fechaCreacion =
                resultado.getTimestamp("fecha_creacion");

        profesor.setFechaCreacion(
                fechaCreacion != null
                        ? fechaCreacion.toLocalDateTime()
                        : null
        );

        return profesor;
    }
}