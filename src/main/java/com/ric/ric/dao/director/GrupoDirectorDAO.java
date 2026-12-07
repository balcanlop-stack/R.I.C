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
    // CONSULTAS SQL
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

    private static final String ORDENAR = """
            ORDER BY ce.nombre, ne.nombre, gr.nombre, g.nombre
            """;

    private static final String INSERTAR = """
            INSERT INTO grupos
                (id_grado, id_ciclo, nombre, estado)
            VALUES (?, ?, ?, ?)
            """;

    private static final String BUSCAR_POR_ID =
            SELECT_BASE + " WHERE g.id_grupo = ?";

    private static final String BUSCAR_DUPLICADO =
            SELECT_BASE + """
                    WHERE g.nombre = ?
                      AND g.id_grado = ?
                      AND g.id_ciclo = ?
                    """;

    private static final String LISTAR_TODOS =
            SELECT_BASE + ORDENAR;

    private static final String LISTAR_POR_CICLO =
            SELECT_BASE + " WHERE g.id_ciclo = ? " + ORDENAR;

    private static final String LISTAR_POR_GRADO =
            SELECT_BASE + " WHERE g.id_grado = ? " + ORDENAR;

    private static final String LISTAR_POR_ESTADO =
            SELECT_BASE + " WHERE g.estado = ? " + ORDENAR;

    private static final String EXISTE_GRADO = """
            SELECT 1 FROM grados
            WHERE id_grado = ?
            """;

    private static final String EXISTE_CICLO = """
            SELECT 1 FROM ciclos_escolares
            WHERE id_ciclo = ?
            """;


    // =====================================================
    // REGISTRAR GRUPO
    // =====================================================

    public GrupoDirector guardar(GrupoDirector grupo)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            int idGenerado;

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(
                                 INSERTAR,
                                 Statement.RETURN_GENERATED_KEYS)) {

                sentencia.setInt(1, grupo.getIdGrado());
                sentencia.setInt(2, grupo.getIdCiclo());
                sentencia.setString(3, grupo.getNombre());
                sentencia.setBoolean(4, grupo.getEstado());

                sentencia.executeUpdate();

                try (ResultSet resultado =
                             sentencia.getGeneratedKeys()) {

                    if (resultado.next()) {
                        idGenerado = resultado.getInt(1);
                    } else {
                        throw new SQLException(
                                "No se pudo obtener el ID del grupo."
                        );
                    }
                }
            }

            grupo.setIdGrupo(idGenerado);

            return buscarPorId(conexion, idGenerado)
                    .orElseThrow(() -> new SQLException(
                            "El grupo fue registrado, pero no pudo recuperarse."
                    ));
        }
    }


    // =====================================================
    // BUSCAR GRUPO POR ID
    // =====================================================

    public Optional<GrupoDirector> buscarPorId(int idGrupo)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            return buscarPorId(conexion, idGrupo);
        }
    }

    public Optional<GrupoDirector> buscarPorId(
            Connection conexion,
            int idGrupo) throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_ID)) {

            sentencia.setInt(1, idGrupo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearGrupo(resultado));
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // BUSCAR GRUPO POR NOMBRE, GRADO Y CICLO
    // =====================================================

    public Optional<GrupoDirector> buscarPorNombreGradoCiclo(
            String nombre,
            int idGrado,
            int idCiclo) throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_DUPLICADO)) {

            sentencia.setString(1, nombre);
            sentencia.setInt(2, idGrado);
            sentencia.setInt(3, idCiclo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearGrupo(resultado));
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

        List<GrupoDirector> grupos = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                grupos.add(mapearGrupo(resultado));
            }
        }

        return grupos;
    }


    // =====================================================
    // LISTAR GRUPOS POR CICLO ESCOLAR
    // =====================================================

    public List<GrupoDirector> listarPorCiclo(int idCiclo)
            throws SQLException {

        List<GrupoDirector> grupos = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_POR_CICLO)) {

            sentencia.setInt(1, idCiclo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    grupos.add(mapearGrupo(resultado));
                }
            }
        }

        return grupos;
    }


    // =====================================================
    // LISTAR GRUPOS POR GRADO
    // =====================================================

    public List<GrupoDirector> listarPorGrado(int idGrado)
            throws SQLException {

        List<GrupoDirector> grupos = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_POR_GRADO)) {

            sentencia.setInt(1, idGrado);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    grupos.add(mapearGrupo(resultado));
                }
            }
        }

        return grupos;
    }


    // =====================================================
    // LISTAR GRUPOS POR ESTADO
    // =====================================================

    public List<GrupoDirector> listarPorEstado(boolean estado)
            throws SQLException {

        List<GrupoDirector> grupos = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_POR_ESTADO)) {

            sentencia.setBoolean(1, estado);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    grupos.add(mapearGrupo(resultado));
                }
            }
        }

        return grupos;
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DEL GRADO
    // =====================================================

    public boolean existeGrado(int idGrado)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(EXISTE_GRADO)) {

            sentencia.setInt(1, idGrado);

            try (ResultSet resultado = sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DEL CICLO ESCOLAR
    // =====================================================

    public boolean existeCiclo(int idCiclo)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(EXISTE_CICLO)) {

            sentencia.setInt(1, idCiclo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }


    // =====================================================
    // MAPEAR RESULTADO SQL A OBJETO JAVA
    // =====================================================

    private GrupoDirector mapearGrupo(ResultSet resultado)
            throws SQLException {

        GrupoDirector grupo = new GrupoDirector();

        grupo.setIdGrupo(resultado.getInt("id_grupo"));
        grupo.setIdGrado(resultado.getInt("id_grado"));
        grupo.setIdCiclo(resultado.getInt("id_ciclo"));
        grupo.setNombre(resultado.getString("nombre"));
        grupo.setEstado(resultado.getBoolean("estado"));

        // Información obtenida de las tablas relacionadas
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