package com.ric.ric.dao.periodos;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.periodos.HistorialPeriodo;
import com.ric.ric.model.periodos.PeriodoEscolar;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HistorialPeriodoDAO {

    private static final String INSERTAR =
            "INSERT INTO historial_periodos (" +
                    "id_periodo, tipo_movimiento, " +
                    "nombre_anterior, nombre_nuevo, " +
                    "fecha_inicio_anterior, fecha_inicio_nueva, " +
                    "fecha_fin_anterior, fecha_fin_nueva, " +
                    "fecha_limite_anterior, fecha_limite_nueva, " +
                    "version_fecha_limite, estado_anterior, estado_nuevo, " +
                    "motivo, id_usuario_responsable, origen_movimiento" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String BUSCAR_POR_ID =
            "SELECT * FROM historial_periodos " +
                    "WHERE id_historial_periodo = ?";

    private static final String LISTAR_POR_PERIODO =
            "SELECT * FROM historial_periodos " +
                    "WHERE id_periodo = ? " +
                    "ORDER BY fecha_modificacion DESC, id_historial_periodo DESC";

    private static final String BUSCAR_POR_TIPO =
            "SELECT * FROM historial_periodos " +
                    "WHERE id_periodo = ? AND tipo_movimiento = ? " +
                    "ORDER BY fecha_modificacion DESC";

    private static final String BUSCAR_POR_FECHAS =
            "SELECT * FROM historial_periodos " +
                    "WHERE id_periodo = ? " +
                    "AND fecha_modificacion >= ? " +
                    "AND fecha_modificacion < ? " +
                    "ORDER BY fecha_modificacion DESC";


    // =====================================================
    // INSERTAR MOVIMIENTO HISTORICO
    // =====================================================

    public HistorialPeriodo guardar(
            Connection conexion,
            HistorialPeriodo historial) throws SQLException {

        validarHistorial(historial);

        try (PreparedStatement sentencia = conexion.prepareStatement(
                INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setInt(1, historial.getIdPeriodo());

            sentencia.setString(
                    2, historial.getTipoMovimiento().name());

            sentencia.setString(3, historial.getNombreAnterior());
            sentencia.setString(4, historial.getNombreNuevo());

            establecerFecha(sentencia, 5,
                    historial.getFechaInicioAnterior());

            establecerFecha(sentencia, 6,
                    historial.getFechaInicioNueva());

            establecerFecha(sentencia, 7,
                    historial.getFechaFinAnterior());

            establecerFecha(sentencia, 8,
                    historial.getFechaFinNueva());

            establecerFecha(sentencia, 9,
                    historial.getFechaLimiteAnterior());

            establecerFecha(sentencia, 10,
                    historial.getFechaLimiteNueva());

            establecerInteger(sentencia, 11,
                    historial.getVersionFechaLimite());

            establecerEstado(sentencia, 12,
                    historial.getEstadoAnterior());

            establecerEstado(sentencia, 13,
                    historial.getEstadoNuevo());

            sentencia.setString(14, historial.getMotivo());

            establecerInteger(sentencia, 15,
                    historial.getIdUsuarioResponsable());

            sentencia.setString(
                    16, historial.getOrigenMovimiento().name());

            sentencia.executeUpdate();

            try (ResultSet resultado = sentencia.getGeneratedKeys()) {
                if (resultado.next()) {
                    historial.setIdHistorialPeriodo(
                            resultado.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo obtener el ID del movimiento histórico.");
                }
            }

            return historial;
        }
    }


    // =====================================================
    // BUSCAR POR IDENTIFICADOR
    // =====================================================

    public Optional<HistorialPeriodo> buscarPorId(int id)
            throws SQLException {

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_ID)) {

            sentencia.setInt(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearHistorial(resultado));
                }
            }
        }

        return Optional.empty();
    }


    // =====================================================
    // LISTAR HISTORIAL DE UN PERIODO
    // =====================================================

    public List<HistorialPeriodo> listarPorPeriodo(int idPeriodo)
            throws SQLException {

        List<HistorialPeriodo> historial = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(LISTAR_POR_PERIODO)) {

            sentencia.setInt(1, idPeriodo);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    historial.add(mapearHistorial(resultado));
                }
            }
        }

        return historial;
    }


    // =====================================================
    // BUSCAR POR TIPO DE MOVIMIENTO
    // =====================================================

    public List<HistorialPeriodo> buscarPorTipo(
            int idPeriodo,
            HistorialPeriodo.TipoMovimiento tipo) throws SQLException {

        List<HistorialPeriodo> historial = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_TIPO)) {

            sentencia.setInt(1, idPeriodo);
            sentencia.setString(2, tipo.name());

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    historial.add(mapearHistorial(resultado));
                }
            }
        }

        return historial;
    }


    // =====================================================
    // BUSCAR POR INTERVALO DE FECHAS
    // =====================================================

    public List<HistorialPeriodo> buscarPorFechas(
            int idPeriodo,
            LocalDate desde,
            LocalDate hasta) throws SQLException {

        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new IllegalArgumentException(
                    "El intervalo de fechas no es válido.");
        }

        List<HistorialPeriodo> historial = new ArrayList<>();

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_FECHAS)) {

            sentencia.setInt(1, idPeriodo);

            sentencia.setTimestamp(
                    2, Timestamp.valueOf(desde.atStartOfDay()));

            sentencia.setTimestamp(
                    3, Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    historial.add(mapearHistorial(resultado));
                }
            }
        }

        return historial;
    }


    // =====================================================
    // VALIDAR MOVIMIENTO
    // =====================================================

    private void validarHistorial(HistorialPeriodo historial) {

        if (historial == null) {
            throw new IllegalArgumentException(
                    "El movimiento histórico no puede ser nulo.");
        }

        if (historial.getIdPeriodo() <= 0
                || historial.getTipoMovimiento() == null
                || historial.getOrigenMovimiento() == null
                || historial.getMotivo() == null
                || historial.getMotivo().isBlank()) {

            throw new IllegalArgumentException(
                    "Los datos obligatorios del historial son inválidos.");
        }

        if (historial.getMotivo().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo no puede superar 500 caracteres.");
        }

        boolean esDirector =
                historial.getOrigenMovimiento()
                        == HistorialPeriodo.OrigenMovimiento.DIRECTOR;

        if (esDirector && (historial.getIdUsuarioResponsable() == null
                || historial.getIdUsuarioResponsable() <= 0)) {

            throw new IllegalArgumentException(
                    "Los movimientos del Director requieren un usuario responsable.");
        }

        if (!esDirector && historial.getIdUsuarioResponsable() != null) {
            throw new IllegalArgumentException(
                    "Los movimientos del sistema no deben tener usuario responsable.");
        }

        boolean esVencimiento =
                historial.getTipoMovimiento()
                        == HistorialPeriodo.TipoMovimiento.VENCIMIENTO_CAPTURA;

        if (esVencimiento
                && (historial.getVersionFechaLimite() == null
                || historial.getVersionFechaLimite() <= 0)) {

            throw new IllegalArgumentException(
                    "El vencimiento requiere una versión de fecha límite válida.");
        }

        if (!esVencimiento && historial.getVersionFechaLimite() != null) {
            throw new IllegalArgumentException(
                    "Solo los vencimientos deben registrar una versión de fecha límite.");
        }

        validarNombres(historial);
    }


    private void validarNombres(HistorialPeriodo historial) {

        String anterior = historial.getNombreAnterior();
        String nuevo = historial.getNombreNuevo();

        switch (historial.getTipoMovimiento()) {

            case CREACION -> {
                if (anterior != null || nuevo == null || nuevo.isBlank()) {
                    throw new IllegalArgumentException(
                            "La creación requiere nombre nuevo y ningún nombre anterior.");
                }
            }

            case MODIFICACION_NOMBRE -> {
                if (anterior == null || nuevo == null
                        || anterior.isBlank() || nuevo.isBlank()
                        || anterior.equals(nuevo)) {

                    throw new IllegalArgumentException(
                            "La modificación requiere dos nombres distintos y válidos.");
                }
            }

            default -> {
                if (anterior != null || nuevo != null) {
                    throw new IllegalArgumentException(
                            "Este movimiento no debe registrar cambios de nombre.");
                }
            }
        }
    }


    // =====================================================
    // METODOS AUXILIARES
    // =====================================================

    private void establecerFecha(
            PreparedStatement sentencia,
            int posicion,
            LocalDate fecha) throws SQLException {

        if (fecha == null) {
            sentencia.setNull(posicion, Types.DATE);
        } else {
            sentencia.setDate(posicion, Date.valueOf(fecha));
        }
    }


    private void establecerInteger(
            PreparedStatement sentencia,
            int posicion,
            Integer valor) throws SQLException {

        if (valor == null) {
            sentencia.setNull(posicion, Types.INTEGER);
        } else {
            sentencia.setInt(posicion, valor);
        }
    }


    private void establecerEstado(
            PreparedStatement sentencia,
            int posicion,
            PeriodoEscolar.Estado estado) throws SQLException {

        if (estado == null) {
            sentencia.setNull(posicion, Types.VARCHAR);
        } else {
            sentencia.setString(posicion, estado.name());
        }
    }


    // =====================================================
    // MAPEAR RESULTADO SQL
    // =====================================================

    private HistorialPeriodo mapearHistorial(ResultSet resultado)
            throws SQLException {

        HistorialPeriodo historial = new HistorialPeriodo();

        historial.setIdHistorialPeriodo(
                resultado.getInt("id_historial_periodo"));

        historial.setIdPeriodo(
                resultado.getInt("id_periodo"));

        historial.setTipoMovimiento(
                HistorialPeriodo.TipoMovimiento.valueOf(
                        resultado.getString("tipo_movimiento")));

        historial.setNombreAnterior(
                resultado.getString("nombre_anterior"));

        historial.setNombreNuevo(
                resultado.getString("nombre_nuevo"));

        historial.setFechaInicioAnterior(
                obtenerFecha(resultado, "fecha_inicio_anterior"));

        historial.setFechaInicioNueva(
                obtenerFecha(resultado, "fecha_inicio_nueva"));

        historial.setFechaFinAnterior(
                obtenerFecha(resultado, "fecha_fin_anterior"));

        historial.setFechaFinNueva(
                obtenerFecha(resultado, "fecha_fin_nueva"));

        historial.setFechaLimiteAnterior(
                obtenerFecha(resultado, "fecha_limite_anterior"));

        historial.setFechaLimiteNueva(
                obtenerFecha(resultado, "fecha_limite_nueva"));

        int version = resultado.getInt("version_fecha_limite");

        historial.setVersionFechaLimite(
                resultado.wasNull() ? null : version);

        String estadoAnterior =
                resultado.getString("estado_anterior");

        historial.setEstadoAnterior(
                estadoAnterior == null ? null
                        : PeriodoEscolar.Estado.valueOf(estadoAnterior));

        String estadoNuevo =
                resultado.getString("estado_nuevo");

        historial.setEstadoNuevo(
                estadoNuevo == null ? null
                        : PeriodoEscolar.Estado.valueOf(estadoNuevo));

        historial.setMotivo(resultado.getString("motivo"));

        Timestamp fecha = resultado.getTimestamp("fecha_modificacion");

        historial.setFechaModificacion(
                fecha != null ? fecha.toLocalDateTime() : null);

        int usuario = resultado.getInt("id_usuario_responsable");

        historial.setIdUsuarioResponsable(
                resultado.wasNull() ? null : usuario);

        historial.setOrigenMovimiento(
                HistorialPeriodo.OrigenMovimiento.valueOf(
                        resultado.getString("origen_movimiento")));

        return historial;
    }


    private LocalDate obtenerFecha(
            ResultSet resultado,
            String columna) throws SQLException {

        Date fecha = resultado.getDate(columna);

        return fecha != null ? fecha.toLocalDate() : null;
    }

    public List<HistorialPeriodo> buscarPorTipo(
            Connection conexion,
            int idPeriodo,
            HistorialPeriodo.TipoMovimiento tipo) throws SQLException {

        List<HistorialPeriodo> historial = new ArrayList<>();

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(BUSCAR_POR_TIPO)) {

            sentencia.setInt(1, idPeriodo);
            sentencia.setString(2, tipo.name());

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    historial.add(mapearHistorial(resultado));
                }
            }
        }

        return historial;
    }
}