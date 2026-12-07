
package com.ric.ric.dao.calificaciones;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.calificaciones.ConfiguracionEvaluacion;
import com.ric.ric.model.calificaciones.CriterioEvaluacion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConfiguracionEvaluacionDAOImpl
        implements ConfiguracionEvaluacionDAO {

    private static final String SQL_BASE =
            "SELECT ce.id_configuracion, " +
                    "ce.id_materia_asignada, " +
                    "ce.id_periodo, " +
                    "ce.version, " +
                    "ce.estado, " +
                    "ce.fecha_creacion, " +
                    "ce.id_usuario_creacion, " +
                    "m.nombre AS nombre_materia, " +
                    "g.nombre AS nombre_grupo " +
                    "FROM configuraciones_evaluacion ce " +
                    "INNER JOIN materias_asignadas ma " +
                    "ON ce.id_materia_asignada = ma.id_materia_asignada " +
                    "INNER JOIN materias m " +
                    "ON ma.id_materia = m.id_materia " +
                    "INNER JOIN asignaciones_docentes ad " +
                    "ON ma.id_asignacion = ad.id_asignacion " +
                    "INNER JOIN grupos g " +
                    "ON ad.id_grupo = g.id_grupo ";

    /*
     * GUARDA UNA CONFIGURACIÓN Y SUS CRITERIOS
     * UTILIZANDO UNA TRANSACCIÓN PROPIA.
     */
    @Override
    public ConfiguracionEvaluacion guardar(
            ConfiguracionEvaluacion configuracion) {

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                ConfiguracionEvaluacion resultado =
                        guardar(conexion, configuracion);

                conexion.commit();
                return resultado;

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar la configuración de evaluación.", e);
        }
    }

    /*
     * GUARDA CONFIGURACIÓN Y CRITERIOS EN LA
     * CONEXIÓN RECIBIDA. NO HACE COMMIT.
     */
    @Override
    public ConfiguracionEvaluacion guardar(
            Connection conexion,
            ConfiguracionEvaluacion configuracion
    ) throws SQLException {

        validarParaGuardar(configuracion);

        String sqlConfiguracion =
                "INSERT INTO configuraciones_evaluacion " +
                        "(id_materia_asignada, id_periodo, version, estado, " +
                        "fecha_creacion, id_usuario_creacion) " +
                        "VALUES (?, ?, ?, 'VIGENTE', ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(
                sqlConfiguracion, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, configuracion.getIdMateriaAsignada());
            ps.setLong(2, configuracion.getIdPeriodo());
            ps.setInt(3, configuracion.getVersion());
            ps.setTimestamp(4,
                    Timestamp.valueOf(configuracion.getFechaCreacion()));
            ps.setLong(5, configuracion.getIdUsuarioCreacion());

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "No fue posible insertar la configuración.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "No se generó el ID de la configuración.");
                }

                configuracion.setId(rs.getLong(1));
            }
        }

        String sqlCriterio =
                "INSERT INTO criterios_evaluacion " +
                        "(id_configuracion, nombre, ponderacion, descripcion) " +
                        "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(
                sqlCriterio, Statement.RETURN_GENERATED_KEYS)) {

            for (CriterioEvaluacion criterio :
                    configuracion.getCriterios()) {

                ps.setLong(1, configuracion.getId());
                ps.setString(2, criterio.getNombre());
                ps.setBigDecimal(3, criterio.getPonderacion());
                ps.setString(4, criterio.getDescripcion());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException(
                            "No fue posible insertar un criterio.");
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "No se generó el ID del criterio.");
                    }

                    criterio.setIdCriterio(rs.getLong(1));
                    criterio.setIdConfiguracion(configuracion.getId());
                }
            }
        }

        return configuracion;
    }

    /*
     * BUSCAR CONFIGURACIÓN POR ID.
     */
    @Override
    public Optional<ConfiguracionEvaluacion> buscarPorId(Long id) {

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return buscarPorId(conexion, id);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la configuración.", e);
        }
    }

    @Override
    public Optional<ConfiguracionEvaluacion> buscarPorId(
            Connection conexion,
            Long id
    ) throws SQLException {

        if (id == null || id <= 0) {
            return Optional.empty();
        }

        String sql = SQL_BASE +
                "WHERE ce.id_configuracion = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(
                            mapearConfiguracion(conexion, rs));
                }
            }
        }

        return Optional.empty();
    }

    /*
     * LISTAR TODAS LAS CONFIGURACIONES.
     */
    @Override
    public List<ConfiguracionEvaluacion> listarTodos() {

        List<ConfiguracionEvaluacion> configuraciones =
                new ArrayList<>();

        String sql = SQL_BASE + "ORDER BY ce.id_configuracion DESC";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                configuraciones.add(
                        mapearConfiguracion(conexion, rs));
            }

            return configuraciones;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las configuraciones.", e);
        }
    }

    /*
     * BUSCAR VERSIONES POR MATERIA, GRUPO Y PERIODO.
     */
    @Override
    public List<ConfiguracionEvaluacion> buscarVersiones(
            String materia,
            String grupo,
            Long idPeriodo) {

        List<ConfiguracionEvaluacion> resultado =
                new ArrayList<>();

        String sql = SQL_BASE +
                "WHERE m.nombre = ? " +
                "AND g.nombre = ? " +
                "AND ce.id_periodo = ? " +
                "ORDER BY ce.version ASC";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, materia);
            ps.setString(2, grupo);
            ps.setLong(3, idPeriodo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(
                            mapearConfiguracion(conexion, rs));
                }
            }

            return resultado;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar las versiones.", e);
        }
    }

    /*
     * BUSCAR VERSIONES POR IDS.
     */
    @Override
    public List<ConfiguracionEvaluacion> buscarVersiones(
            Long idMateriaAsignada,
            Long idPeriodo) {

        List<ConfiguracionEvaluacion> resultado =
                new ArrayList<>();

        String sql = SQL_BASE +
                "WHERE ce.id_materia_asignada = ? " +
                "AND ce.id_periodo = ? " +
                "ORDER BY ce.version ASC";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, idMateriaAsignada);
            ps.setLong(2, idPeriodo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(
                            mapearConfiguracion(conexion, rs));
                }
            }

            return resultado;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar las versiones.", e);
        }
    }

    /*
     * BUSCAR VERSIÓN VIGENTE POR IDS.
     */
    @Override
    public ConfiguracionEvaluacion buscarVersionVigente(
            Long idMateriaAsignada,
            Long idPeriodo) {

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return buscarVersionVigente(
                    conexion, idMateriaAsignada, idPeriodo);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar la versión vigente.", e);
        }
    }

    @Override
    public ConfiguracionEvaluacion buscarVersionVigente(
            Connection conexion,
            Long idMateriaAsignada,
            Long idPeriodo
    ) throws SQLException {

        if (!idsValidos(idMateriaAsignada, idPeriodo)) {
            return null;
        }

        String sql = SQL_BASE +
                "WHERE ce.id_materia_asignada = ? " +
                "AND ce.id_periodo = ? " +
                "AND ce.estado = 'VIGENTE' " +
                "ORDER BY ce.version DESC LIMIT 1";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, idMateriaAsignada);
            ps.setLong(2, idPeriodo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearConfiguracion(conexion, rs);
                }
            }
        }

        return null;
    }

    /*
     * BÚSQUEDA DE VERSIÓN VIGENTE POR NOMBRES.
     */
    @Override
    public ConfiguracionEvaluacion buscarVersionVigente(
            String materia,
            String grupo,
            Long idPeriodo) {

        List<ConfiguracionEvaluacion> versiones =
                buscarVersiones(materia, grupo, idPeriodo);

        return versiones.stream()
                .filter(ConfiguracionEvaluacion::isVigente)
                .findFirst()
                .orElse(null);
    }

    /*
     * BLOQUEA LA MATERIA ASIGNADA Y CALCULA
     * LA SIGUIENTE VERSIÓN.
     */
    @Override
    public int obtenerSiguienteVersion(
            Connection conexion,
            Long idMateriaAsignada,
            Long idPeriodo
    ) throws SQLException {

        if (!idsValidos(idMateriaAsignada, idPeriodo)) {
            throw new IllegalArgumentException(
                    "Los identificadores de materia y periodo son inválidos.");
        }

        String sqlBloqueo =
                "SELECT id_materia_asignada " +
                        "FROM materias_asignadas " +
                        "WHERE id_materia_asignada = ? FOR UPDATE";

        try (PreparedStatement ps =
                     conexion.prepareStatement(sqlBloqueo)) {

            ps.setLong(1, idMateriaAsignada);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "La materia asignada no existe.");
                }
            }
        }

        String sqlVersion =
                "SELECT COALESCE(MAX(version), 0) + 1 " +
                        "FROM configuraciones_evaluacion " +
                        "WHERE id_materia_asignada = ? " +
                        "AND id_periodo = ?";

        try (PreparedStatement ps =
                     conexion.prepareStatement(sqlVersion)) {

            ps.setLong(1, idMateriaAsignada);
            ps.setLong(2, idPeriodo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException(
                "No fue posible calcular la siguiente versión.");
    }

    /*
     * MARCA UNA CONFIGURACIÓN COMO HISTÓRICA.
     */
    @Override
    public boolean marcarHistorica(
            Connection conexion,
            Long idConfiguracion
    ) throws SQLException {

        if (idConfiguracion == null || idConfiguracion <= 0) {
            throw new IllegalArgumentException(
                    "El ID de configuración no es válido.");
        }

        String sql =
                "UPDATE configuraciones_evaluacion " +
                        "SET estado = 'HISTORICA' " +
                        "WHERE id_configuracion = ? " +
                        "AND estado = 'VIGENTE'";

        try (PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setLong(1, idConfiguracion);
            return ps.executeUpdate() == 1;
        }
    }

    /*
     * ACTUALIZAR NO SE PERMITE.
     * LAS MODIFICACIONES GENERAN UNA NUEVA VERSIÓN.
     */
    @Override
    public boolean actualizar(ConfiguracionEvaluacion configuracion) {
        throw new UnsupportedOperationException(
                "Las configuraciones no se sobrescriben. "
                        + "Debe crearse una nueva versión.");
    }

    /*
     * ELIMINAR NO SE PERMITE PARA CONSERVAR EL HISTORIAL.
     */
    @Override
    public boolean eliminar(Long id) {
        throw new UnsupportedOperationException(
                "No se permite eliminar configuraciones de evaluación.");
    }

    /*
     * MAPEA CONFIGURACIÓN Y SUS CRITERIOS.
     */
    private ConfiguracionEvaluacion mapearConfiguracion(
            Connection conexion,
            ResultSet rs
    ) throws SQLException {

        Long id = rs.getLong("id_configuracion");
        Long idMateriaAsignada =
                rs.getLong("id_materia_asignada");
        Long idPeriodo = rs.getLong("id_periodo");
        Long idUsuario = rs.getLong("id_usuario_creacion");

        int version = rs.getInt("version");

        Timestamp fechaTimestamp =
                rs.getTimestamp("fecha_creacion");

        if (fechaTimestamp == null) {
            throw new SQLException(
                    "La configuración no tiene fecha de creación.");
        }

        List<CriterioEvaluacion> criterios =
                buscarCriterios(conexion, id);

        String estado = rs.getString("estado");

        ConfiguracionEvaluacion configuracion =
                new ConfiguracionEvaluacion(
                        id,
                        idMateriaAsignada,
                        idPeriodo,
                        idUsuario,
                        version,
                        rs.getString("nombre_materia"),
                        rs.getString("nombre_grupo"),
                        criterios,
                        null,
                        fechaTimestamp.toLocalDateTime(),
                        "VIGENTE".equals(estado)
                );

        return configuracion;
    }

    /*
     * CONSULTA LOS CRITERIOS DE UNA CONFIGURACIÓN.
     */
    private List<CriterioEvaluacion> buscarCriterios(
            Connection conexion,
            Long idConfiguracion
    ) throws SQLException {

        List<CriterioEvaluacion> criterios =
                new ArrayList<>();

        String sql =
                "SELECT id_criterio, id_configuracion, nombre, " +
                        "ponderacion, descripcion " +
                        "FROM criterios_evaluacion " +
                        "WHERE id_configuracion = ? " +
                        "ORDER BY id_criterio ASC";

        try (PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setLong(1, idConfiguracion);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    BigDecimal ponderacion =
                            rs.getBigDecimal("ponderacion");

                    CriterioEvaluacion criterio =
                            new CriterioEvaluacion(
                                    rs.getLong("id_criterio"),
                                    rs.getLong("id_configuracion"),
                                    rs.getString("nombre"),
                                    ponderacion,
                                    rs.getString("descripcion")
                            );

                    criterios.add(criterio);
                }
            }
        }

        return criterios;
    }

    /*
     * VALIDACIONES PREVIAS AL GUARDADO.
     */
    private void validarParaGuardar(
            ConfiguracionEvaluacion configuracion) {

        if (configuracion == null) {
            throw new IllegalArgumentException(
                    "La configuración es obligatoria.");
        }

        if (configuracion.getIdMateriaAsignada() == null
                || configuracion.getIdMateriaAsignada() <= 0) {
            throw new IllegalArgumentException(
                    "La materia asignada no es válida.");
        }

        if (configuracion.getIdPeriodo() == null
                || configuracion.getIdPeriodo() <= 0) {
            throw new IllegalArgumentException(
                    "El periodo no es válido.");
        }

        if (configuracion.getIdUsuarioCreacion() == null
                || configuracion.getIdUsuarioCreacion() <= 0) {
            throw new IllegalArgumentException(
                    "El usuario creador no es válido.");
        }

        if (configuracion.getVersion() <= 0) {
            throw new IllegalArgumentException(
                    "La versión debe ser mayor que cero.");
        }

        if (configuracion.getFechaCreacion() == null) {
            throw new IllegalArgumentException(
                    "La fecha de creación es obligatoria.");
        }

        if (configuracion.getCriterios() == null
                || configuracion.getCriterios().isEmpty()) {
            throw new IllegalArgumentException(
                    "La configuración debe contener criterios.");
        }
    }

    private boolean idsValidos(Long idMateriaAsignada, Long idPeriodo) {
        return idMateriaAsignada != null
                && idMateriaAsignada > 0
                && idPeriodo != null
                && idPeriodo > 0;
    }
}
