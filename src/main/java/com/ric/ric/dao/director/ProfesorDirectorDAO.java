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
    // CONSULTA SQL BASE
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


    // =====================================================
    // ORDENAMIENTO
    // =====================================================

    private static final String ORDENAR = """
            ORDER BY
                u.nombre,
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


    // =====================================================
    // CONSULTAS DE LISTADO
    // =====================================================

    private static final String LISTAR_TODOS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_ESTADO =
            SELECT_BASE + """
                    AND u.estado = ?
                    """ + ORDENAR;


    // =====================================================
    // COMPROBAR EXISTENCIA DE CORREO
    // =====================================================

    private static final String EXISTE_CORREO = """
            SELECT 1
            FROM usuarios
            WHERE correo = ?
            LIMIT 1
            """;


    // =====================================================
    // COMPROBAR EXISTENCIA DE NUMERO DE EMPLEADO
    // =====================================================

    private static final String EXISTE_NUMERO_EMPLEADO = """
            SELECT 1
            FROM profesores
            WHERE numero_empleado = ?
            LIMIT 1
            """;


    // =====================================================
    // BUSCAR Y BLOQUEAR PROFESOR
    // =====================================================

    private static final String BUSCAR_POR_ID_PARA_ACTUALIZAR =
            BUSCAR_POR_ID + """
                    FOR UPDATE
                    """;


    // =====================================================
    // MODIFICAR DATOS DEL USUARIO
    // =====================================================

    private static final String MODIFICAR_USUARIO = """
            UPDATE usuarios
            SET nombre = ?,
                correo = ?
            WHERE id_usuario = ?
              AND rol = 'PROFESOR'
            """;


    // =====================================================
    // MODIFICAR DATOS DEL PROFESOR
    // =====================================================

    private static final String MODIFICAR_PROFESOR = """
            UPDATE profesores
            SET numero_empleado = ?
            WHERE id_profesor = ?
            """;


    // =====================================================
    // CAMBIAR ESTADO DEL PROFESOR
    // =====================================================

    private static final String CAMBIAR_ESTADO = """
            UPDATE usuarios
            SET estado = ?
            WHERE id_usuario = ?
              AND rol = 'PROFESOR'
              AND estado <> ?
            """;


    // =====================================================
    // COMPROBAR CORREO DUPLICADO
    // =====================================================

    private static final String EXISTE_CORREO_DUPLICADO = """
            SELECT 1
            FROM usuarios
            WHERE correo = ?
              AND id_usuario <> ?
            LIMIT 1
            """;


    // =====================================================
    // COMPROBAR NUMERO DE EMPLEADO DUPLICADO
    // =====================================================

    private static final String
            EXISTE_NUMERO_EMPLEADO_DUPLICADO = """
            SELECT 1
            FROM profesores
            WHERE numero_empleado = ?
              AND id_profesor <> ?
            LIMIT 1
            """;


    // =====================================================
    // CONSULTA ANTERIOR: ASIGNACIONES DOCENTES ACTIVAS
    // Se conserva por compatibilidad.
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
    // NUEVA CONSULTA: ASIGNACIONES DOCENTES PENDIENTES
    // Opcion A: bloqueo estricto.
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
            WHERE id_profesor = ?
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
    // BUSCAR PROFESOR POR NUMERO DE EMPLEADO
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

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_TODOS)) {

            return ejecutarListado(sentencia);
        }
    }


    // =====================================================
    // LISTAR PROFESORES POR ESTADO
    // =====================================================

    public List<ProfesorDirector> listarPorEstado(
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
    // BUSCAR Y BLOQUEAR PROFESOR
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
    // MODIFICAR DATOS DEL USUARIO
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
                    1,
                    nombre
            );

            sentencia.setString(
                    2,
                    correo
            );

            sentencia.setInt(
                    3,
                    idUsuario
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // MODIFICAR DATOS DEL PROFESOR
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
                    2,
                    idProfesor
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // CAMBIAR ESTADO DEL PROFESOR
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
                    1,
                    nuevoEstado
            );

            sentencia.setInt(
                    2,
                    idUsuario
            );

            sentencia.setBoolean(
                    3,
                    nuevoEstado
            );

            return sentencia.executeUpdate() == 1;
        }
    }


    // =====================================================
    // COMPROBAR CORREO DUPLICADO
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
                    1,
                    correo
            );

            sentencia.setInt(
                    2,
                    idUsuario
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // COMPROBAR NUMERO DE EMPLEADO DUPLICADO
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
                    1,
                    numeroEmpleado
            );

            sentencia.setInt(
                    2,
                    idProfesor
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // COMPROBAR ASIGNACIONES DOCENTES ACTIVAS
    // Se conserva el comportamiento anterior.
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

        return existeRegistroPorIdentificador(
                conexion,
                TIENE_ASIGNACIONES_DOCENTES_ACTIVAS,
                idProfesor
        );
    }


    // =====================================================
    // NUEVO: CONSULTAR ASIGNACIONES DOCENTES PENDIENTES
    // =====================================================

    public boolean tieneAsignacionesDocentesPendientes(
            int idProfesor)
            throws SQLException {

        validarIdProfesor(idProfesor);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeRegistroPorIdentificador(
                    conexion,
                    TIENE_ASIGNACIONES_DOCENTES_PENDIENTES,
                    idProfesor
            );
        }
    }


    // =====================================================
    // NUEVO: COMPROBAR ASIGNACIONES PENDIENTES
    // DENTRO DE UNA TRANSACCION
    //
    // El Service debe bloquear primero al profesor.
    // =====================================================

    public boolean tieneAsignacionesDocentesPendientes(
            Connection conexion,
            int idProfesor)
            throws SQLException {

        validarIdProfesor(idProfesor);

        validarTransaccion(conexion);

        return existeRegistroPorIdentificador(
                conexion,
                TIENE_ASIGNACIONES_PENDIENTES_PARA_ACTUALIZAR,
                idProfesor
        );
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
                    1,
                    identificador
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
            String texto)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setString(
                    1,
                    texto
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
    // METODO AUXILIAR: COMPROBAR EXISTENCIA POR TEXTO
    // =====================================================

    private boolean existeRegistro(
            Connection conexion,
            String consulta,
            String texto)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(consulta)) {

            sentencia.setString(
                    1,
                    texto
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // METODO AUXILIAR: COMPROBAR EXISTENCIA POR ID
    // =====================================================

    private boolean existeRegistroPorIdentificador(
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

    private List<ProfesorDirector> ejecutarListado(
            PreparedStatement sentencia)
            throws SQLException {

        List<ProfesorDirector> profesores =
                new ArrayList<>();

        try (ResultSet resultado =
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
    // VALIDAR IDENTIFICADOR DEL PROFESOR
    // =====================================================

    private void validarIdProfesor(
            int idProfesor) {

        if (idProfesor <= 0) {

            throw new IllegalArgumentException(
                    "El ID del profesor debe "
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
                resultado.getTimestamp(
                        "fecha_creacion"
                );

        profesor.setFechaCreacion(
                fechaCreacion != null
                        ? fechaCreacion.toLocalDateTime()
                        : null
        );

        return profesor;
    }
}