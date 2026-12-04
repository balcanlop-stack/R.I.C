package com.ric.ric.dao.periodos;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.periodos.PeriodoEscolar;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PeriodoDAO {

    private static final String INSERTAR =
            "INSERT INTO periodos (" +
                    "id_nivel, id_ciclo, numero_periodo, nombre, " +
                    "fecha_inicio, fecha_fin, fecha_limite_captura, " +
                    "version_fecha_limite, estado, id_usuario_creacion" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String BUSCAR_POR_ID =
            "SELECT * FROM periodos WHERE id_periodo = ?";

    private static final String LISTAR_TODOS =
            "SELECT * FROM periodos ORDER BY id_periodo";

    private static final String BUSCAR_POR_NIVEL_CICLO =
            "SELECT * FROM periodos " +
                    "WHERE id_nivel = ? AND id_ciclo = ? " +
                    "ORDER BY numero_periodo";

    private static final String BUSCAR_POR_ESTADO =
            "SELECT * FROM periodos WHERE estado = ? " +
                    "ORDER BY fecha_inicio";

    private static final String ACTUALIZAR =
            "UPDATE periodos SET " +
                    "id_nivel = ?, id_ciclo = ?, numero_periodo = ?, " +
                    "nombre = ?, fecha_inicio = ?, fecha_fin = ?, " +
                    "fecha_limite_captura = ?, version_fecha_limite = ?, " +
                    "estado = ? " +
                    "WHERE id_periodo = ?";


    // =====================================================
    // REGISTRAR PERIODO
    // =====================================================

    public PeriodoEscolar guardar(
            Connection conexion,
            PeriodoEscolar periodo) throws SQLException {

        try (PreparedStatement sentencia = conexion.prepareStatement(
                INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            establecerParametros(sentencia, periodo);

            sentencia.setInt(10, periodo.getIdUsuarioCreacion());

            sentencia.executeUpdate();

            try (ResultSet resultado = sentencia.getGeneratedKeys()) {

                if (resultado.next()) {
                    periodo.setIdPeriodo(resultado.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo obtener el ID del periodo creado."
                    );
                }
            }

            return periodo;
        }
    }


    // =====================================================
    // BUSCAR PERIODO POR ID
    // =====================================================

    public Optional<PeriodoEscolar> buscarPorId(int id)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return buscarPorId(conexion, id);
        }
    }

    public Optional<PeriodoEscolar> buscarPorId(
            Connection conexion, int id) throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_ID)) {

            sentencia.setInt(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearPeriodo(resultado));
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // LISTAR TODOS LOS PERIODOS
    // =====================================================

    public List<PeriodoEscolar> listarTodos() throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return listarTodos(conexion);
        }
    }

    public List<PeriodoEscolar> listarTodos(Connection conexion)
            throws SQLException {

        List<PeriodoEscolar> periodos = new ArrayList<>();

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                periodos.add(mapearPeriodo(resultado));
            }
        }

        return periodos;
    }


    // =====================================================
    // BUSCAR POR NIVEL Y CICLO
    // =====================================================

    public List<PeriodoEscolar> buscarPorNivelYCiclo(
            int idNivel, int idCiclo) throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return buscarPorNivelYCiclo(conexion, idNivel, idCiclo);
        }
    }

    public List<PeriodoEscolar> buscarPorNivelYCiclo(
            Connection conexion,
            int idNivel,
            int idCiclo) throws SQLException {

        List<PeriodoEscolar> periodos = new ArrayList<>();

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_NIVEL_CICLO)) {

            sentencia.setInt(1, idNivel);
            sentencia.setInt(2, idCiclo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    periodos.add(mapearPeriodo(resultado));
                }
            }
        }

        return periodos;
    }


    // =====================================================
    // BUSCAR POR ESTADO
    // =====================================================

    public List<PeriodoEscolar> buscarPorEstado(
            PeriodoEscolar.Estado estado) throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion()) {
            return buscarPorEstado(conexion, estado);
        }
    }

    public List<PeriodoEscolar> buscarPorEstado(
            Connection conexion,
            PeriodoEscolar.Estado estado) throws SQLException {

        List<PeriodoEscolar> periodos = new ArrayList<>();

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_ESTADO)) {

            sentencia.setString(1, estado.name());

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    periodos.add(mapearPeriodo(resultado));
                }
            }
        }

        return periodos;
    }


    // =====================================================
    // ACTUALIZAR PERIODO
    // =====================================================

    public boolean actualizar(
            Connection conexion,
            PeriodoEscolar periodo) throws SQLException {

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(ACTUALIZAR)) {

            sentencia.setInt(1, periodo.getIdNivel());
            sentencia.setInt(2, periodo.getIdCiclo());
            sentencia.setInt(3, periodo.getNumeroPeriodo());
            sentencia.setString(4, periodo.getNombre());

            establecerFecha(sentencia, 5, periodo.getFechaInicio());
            establecerFecha(sentencia, 6, periodo.getFechaFin());
            establecerFecha(sentencia, 7, periodo.getFechaLimiteCaptura());

            sentencia.setInt(8, periodo.getVersionFechaLimite());
            sentencia.setString(9, periodo.getEstado().name());
            sentencia.setInt(10, periodo.getIdPeriodo());

            return sentencia.executeUpdate() > 0;
        }
    }


    // =====================================================
    // ESTABLECER PARAMETROS
    // =====================================================

    private void establecerParametros(
            PreparedStatement sentencia,
            PeriodoEscolar periodo) throws SQLException {

        sentencia.setInt(1, periodo.getIdNivel());
        sentencia.setInt(2, periodo.getIdCiclo());
        sentencia.setInt(3, periodo.getNumeroPeriodo());
        sentencia.setString(4, periodo.getNombre());

        establecerFecha(sentencia, 5, periodo.getFechaInicio());
        establecerFecha(sentencia, 6, periodo.getFechaFin());
        establecerFecha(sentencia, 7, periodo.getFechaLimiteCaptura());

        sentencia.setInt(8, periodo.getVersionFechaLimite());
        sentencia.setString(9, periodo.getEstado().name());
    }


    // =====================================================
    // CONVERTIR FECHAS
    // =====================================================

    private void establecerFecha(
            PreparedStatement sentencia,
            int posicion,
            java.time.LocalDate fecha) throws SQLException {

        if (fecha == null) {
            sentencia.setNull(posicion, java.sql.Types.DATE);
        } else {
            sentencia.setDate(posicion, Date.valueOf(fecha));
        }
    }


    // =====================================================
    // CONVERTIR RESULTADO SQL A MODELO
    // =====================================================

    private PeriodoEscolar mapearPeriodo(ResultSet resultado)
            throws SQLException {

        PeriodoEscolar periodo = new PeriodoEscolar();

        periodo.setIdPeriodo(resultado.getInt("id_periodo"));
        periodo.setIdNivel(resultado.getInt("id_nivel"));
        periodo.setIdCiclo(resultado.getInt("id_ciclo"));
        periodo.setNumeroPeriodo(resultado.getInt("numero_periodo"));
        periodo.setNombre(resultado.getString("nombre"));

        Date fechaInicio = resultado.getDate("fecha_inicio");
        Date fechaFin = resultado.getDate("fecha_fin");
        Date fechaLimite = resultado.getDate("fecha_limite_captura");

        periodo.setFechaInicio(
                fechaInicio != null ? fechaInicio.toLocalDate() : null
        );

        periodo.setFechaFin(
                fechaFin != null ? fechaFin.toLocalDate() : null
        );

        periodo.setFechaLimiteCaptura(
                fechaLimite != null ? fechaLimite.toLocalDate() : null
        );

        periodo.setVersionFechaLimite(
                resultado.getInt("version_fecha_limite")
        );

        periodo.setEstado(
                PeriodoEscolar.Estado.valueOf(
                        resultado.getString("estado")
                )
        );

        java.sql.Timestamp fechaCreacion =
                resultado.getTimestamp("fecha_creacion");

        periodo.setFechaCreacion(
                fechaCreacion != null
                        ? fechaCreacion.toLocalDateTime()
                        : null
        );

        periodo.setIdUsuarioCreacion(
                resultado.getInt("id_usuario_creacion")
        );

        return periodo;
    }

    public Optional<PeriodoEscolar> buscarPorIdParaActualizar(
            Connection conexion, int idPeriodo) throws SQLException {

        String sql = """
            SELECT *
            FROM periodos
            WHERE id_periodo = ?
            FOR UPDATE
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idPeriodo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearPeriodo(rs));
                }

                return Optional.empty();
            }
        }
    }

    public boolean existeSolapamiento(
            Connection conexion,
            int idNivel,
            int idCiclo,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Integer idPeriodoExcluir) throws SQLException {

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Las fechas de inicio y fin son obligatorias para comprobar solapamientos."
            );
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio."
            );
        }

        StringBuilder sql = new StringBuilder("""
            SELECT 1
            FROM periodos
            WHERE id_nivel = ?
              AND id_ciclo = ?
              AND estado <> 'ELIMINADO'
              AND fecha_inicio IS NOT NULL
              AND fecha_fin IS NOT NULL
              AND fecha_inicio <= ?
              AND fecha_fin >= ?
            """);

        if (idPeriodoExcluir != null) {
            sql.append(" AND id_periodo <> ?");
        }

        sql.append(" LIMIT 1");

        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {

            ps.setInt(1, idNivel);
            ps.setInt(2, idCiclo);
            ps.setDate(3, Date.valueOf(fechaFin));
            ps.setDate(4, Date.valueOf(fechaInicio));

            if (idPeriodoExcluir != null) {
                ps.setInt(5, idPeriodoExcluir);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean actualizarNombre(
            Connection conexion,
            int idPeriodo,
            String nombre) throws SQLException {

        String sql = """
            UPDATE periodos
            SET nombre = ?
            WHERE id_periodo = ?
              AND estado <> 'ELIMINADO'
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setInt(2, idPeriodo);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarFechas(
            Connection conexion,
            int idPeriodo,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            LocalDate fechaLimiteCaptura) throws SQLException {

        String sql = """
            UPDATE periodos
            SET fecha_inicio = ?,
                fecha_fin = ?,
                fecha_limite_captura = ?
            WHERE id_periodo = ?
              AND estado <> 'ELIMINADO'
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            establecerFecha(ps, 1, fechaInicio);
            establecerFecha(ps, 2, fechaFin);
            establecerFecha(ps, 3, fechaLimiteCaptura);

            ps.setInt(4, idPeriodo);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarFechaLimite(
            Connection conexion,
            int idPeriodo,
            LocalDate nuevaFechaLimite,
            int nuevaVersion) throws SQLException {

        String sql = """
            UPDATE periodos
            SET fecha_limite_captura = ?,
                version_fecha_limite = ?
            WHERE id_periodo = ?
              AND estado = 'ABIERTO'
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            establecerFecha(ps, 1, nuevaFechaLimite);
            ps.setInt(2, nuevaVersion);
            ps.setInt(3, idPeriodo);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarEstado(
            Connection conexion,
            int idPeriodo,
            PeriodoEscolar.Estado nuevoEstado) throws SQLException {

        String sql = """
            UPDATE periodos
            SET estado = ?
            WHERE id_periodo = ?
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, idPeriodo);

            return ps.executeUpdate() > 0;
        }
    }

    public List<PeriodoEscolar> buscarProgramadosParaActivar(
            Connection conexion,
            LocalDate fechaActual) throws SQLException {

        List<PeriodoEscolar> periodos = new ArrayList<>();

        String sql = """
            SELECT *
            FROM periodos
            WHERE estado = 'PROGRAMADO'
              AND fecha_inicio <= ?
            ORDER BY fecha_inicio
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fechaActual));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    periodos.add(mapearPeriodo(rs));
                }
            }
        }

        return periodos;
    }

    public List<PeriodoEscolar> buscarPeriodosConCapturaVencida(
            Connection conexion,
            LocalDate fechaActual) throws SQLException {

        List<PeriodoEscolar> periodos = new ArrayList<>();

        String sql = """
            SELECT *
            FROM periodos
            WHERE estado = 'ABIERTO'
              AND fecha_limite_captura < ?
            ORDER BY fecha_limite_captura
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fechaActual));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    periodos.add(mapearPeriodo(rs));
                }
            }
        }

        return periodos;
    }

    public void bloquearNivel(
            Connection conexion,
            int idNivel) throws SQLException {

        String sql = """
        SELECT id_nivel
        FROM niveles_educativos
        WHERE id_nivel = ?
        FOR UPDATE
        """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idNivel);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "No se encontró el nivel educativo."
                    );
                }
            }
        }
    }
}