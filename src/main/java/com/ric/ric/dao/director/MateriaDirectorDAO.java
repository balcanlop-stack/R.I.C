package com.ric.ric.dao.director;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.MateriaDirector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MateriaDirectorDAO {

    // =====================================================
    // CONSULTA SQL BASE
    // =====================================================

    private static final String SELECT_BASE = """
            SELECT
                id_materia,
                nombre,
                descripcion,
                id_usuario_registro,
                estado
            FROM materias
            """;


    // =====================================================
    // ORDENAMIENTO
    // =====================================================

    private static final String ORDENAR = """
            ORDER BY nombre,
                     id_materia
            """;


    // =====================================================
    // CONSULTAS DE BUSQUEDA
    // =====================================================

    private static final String BUSCAR_POR_ID =
            SELECT_BASE + """
                    WHERE id_materia = ?
                    """;

    private static final String BUSCAR_POR_NOMBRE =
            SELECT_BASE + """
                    WHERE nombre = ?
                    """;


    // =====================================================
    // CONSULTAS DE LISTADO
    // =====================================================

    private static final String LISTAR_TODOS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_ESTADO =
            SELECT_BASE + """
                    WHERE estado = ?
                    """ + ORDENAR;

    private static final String LISTAR_POR_USUARIO_REGISTRO =
            SELECT_BASE + """
                    WHERE id_usuario_registro = ?
                    """ + ORDENAR;


    // =====================================================
    // CONSULTA DE EXISTENCIA
    // =====================================================

    private static final String EXISTE_MATERIA = """
            SELECT 1
            FROM materias
            WHERE id_materia = ?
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
    // BUSCAR MATERIA POR ID
    // =====================================================

    public Optional<MateriaDirector> buscarPorId(
            int idMateria)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorId(
                    conexion,
                    idMateria
            );
        }
    }

    public Optional<MateriaDirector> buscarPorId(
            Connection conexion,
            int idMateria)
            throws SQLException {

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID,
                idMateria
        );
    }


    // =====================================================
    // BUSCAR MATERIA POR NOMBRE
    // =====================================================

    public Optional<MateriaDirector> buscarPorNombre(
            String nombre)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return buscarPorNombre(
                    conexion,
                    nombre
            );
        }
    }

    public Optional<MateriaDirector> buscarPorNombre(
            Connection conexion,
            String nombre)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             BUSCAR_POR_NOMBRE)) {

            sentencia.setString(
                    1, nombre
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearMateria(resultado)
                    );
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // LISTAR TODAS LAS MATERIAS
    // =====================================================

    public List<MateriaDirector> listarTodos()
            throws SQLException {

        List<MateriaDirector> materias =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_TODOS);

             ResultSet resultado =
                     sentencia.executeQuery()) {

            while (resultado.next()) {

                materias.add(
                        mapearMateria(resultado)
                );
            }
        }

        return materias;
    }


    // =====================================================
    // LISTAR MATERIAS POR ESTADO
    // =====================================================

    public List<MateriaDirector> listarPorEstado(
            boolean estado)
            throws SQLException {

        List<MateriaDirector> materias =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_POR_ESTADO)) {

            sentencia.setInt(
                    1,
                    estado ? 1 : 0
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                while (resultado.next()) {

                    materias.add(
                            mapearMateria(resultado)
                    );
                }
            }
        }

        return materias;
    }


    // =====================================================
    // LISTAR MATERIAS POR USUARIO RESPONSABLE
    // DEL REGISTRO
    // =====================================================

    public List<MateriaDirector> listarPorUsuarioRegistro(
            int idUsuarioRegistro)
            throws SQLException {

        List<MateriaDirector> materias =
                new ArrayList<>();

        try (Connection conexion =
                     ConexionDB.obtenerConexion();

             PreparedStatement sentencia =
                     conexion.prepareStatement(
                             LISTAR_POR_USUARIO_REGISTRO)) {

            sentencia.setInt(
                    1,
                    idUsuarioRegistro
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                while (resultado.next()) {

                    materias.add(
                            mapearMateria(resultado)
                    );
                }
            }
        }

        return materias;
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE UNA MATERIA
    // =====================================================

    public boolean existeMateria(
            int idMateria)
            throws SQLException {

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            return existeMateria(
                    conexion,
                    idMateria
            );
        }
    }

    public boolean existeMateria(
            Connection conexion,
            int idMateria)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             EXISTE_MATERIA)) {

            sentencia.setInt(
                    1,
                    idMateria
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // BUSCAR Y BLOQUEAR MATERIA
    // PARA OPERACIONES TRANSACCIONALES
    // =====================================================

    public Optional<MateriaDirector>
    buscarPorIdParaActualizar(
            Connection conexion,
            int idMateria)
            throws SQLException {

        validarTransaccion(conexion);

        return buscarPorIdentificador(
                conexion,
                BUSCAR_POR_ID_PARA_ACTUALIZAR,
                idMateria
        );
    }


    // =====================================================
    // METODO AUXILIAR: BUSCAR POR IDENTIFICADOR
    // =====================================================

    private Optional<MateriaDirector>
    buscarPorIdentificador(
            Connection conexion,
            String consulta,
            int identificador)
            throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             consulta)) {

            sentencia.setInt(
                    1,
                    identificador
            );

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (resultado.next()) {

                    return Optional.of(
                            mapearMateria(resultado)
                    );
                }
            }
        }

        return Optional.empty();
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
    // MAPEAR RESULTADO SQL A OBJETO JAVA
    // =====================================================

    private MateriaDirector mapearMateria(
            ResultSet resultado)
            throws SQLException {

        MateriaDirector materia =
                new MateriaDirector();

        materia.setIdMateria(
                resultado.getInt("id_materia")
        );

        materia.setNombre(
                resultado.getString("nombre")
        );

        materia.setDescripcion(
                resultado.getString("descripcion")
        );

        materia.setIdUsuarioRegistro(
                resultado.getInt(
                        "id_usuario_registro")
        );

        materia.setEstado(
                resultado.getBoolean("estado")
        );

        return materia;
    }
}