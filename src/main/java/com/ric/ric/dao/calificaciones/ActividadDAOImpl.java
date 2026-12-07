
package com.ric.ric.dao.calificaciones;

import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.calificaciones.Actividad;
import com.ric.ric.model.calificaciones.CriterioEvaluacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ActividadDAOImpl implements ActividadDAO {

    // Registrar una actividad.
    @Override
    public Actividad guardar(Actividad actividad) {

        validarActividad(actividad);

        String sql = """
                INSERT INTO actividades (
                    id_criterio,
                    nombre,
                    descripcion,
                    puntaje_maximo,
                    fecha_registro,
                    estado
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, actividad.getCriterio().getIdCriterio());
            ps.setString(2, actividad.getNombre());
            ps.setString(3, actividad.getDescripcion());
            ps.setBigDecimal(4, actividad.getPuntajeMaximo());
            ps.setTimestamp(5,
                    Timestamp.valueOf(actividad.getFechaRegistro()));
            ps.setInt(6, actividad.isActiva() ? 1 : 0);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new SQLException(
                        "No se pudo registrar la actividad."
                );
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    actividad.setIdActividad(rs.getLong(1));
                } else {
                    throw new SQLException(
                            "No se obtuvo el ID de la actividad registrada."
                    );
                }
            }

            return actividad;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar la actividad: " + e.getMessage(), e
            );
        }
    }

    // Buscar una actividad por su identificador.
    @Override
    public Optional<Actividad> buscarPorId(Long id) {

        String sql = """
                SELECT
                    a.id_actividad,
                    a.id_criterio,
                    a.nombre,
                    a.descripcion,
                    a.puntaje_maximo,
                    a.fecha_registro,
                    a.estado,
                    ce.id_configuracion,
                    ce.nombre AS nombre_criterio,
                    ce.ponderacion,
                    ce.descripcion AS descripcion_criterio
                FROM actividades a
                INNER JOIN criterios_evaluacion ce
                    ON a.id_criterio = ce.id_criterio
                WHERE a.id_actividad = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearActividad(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la actividad: " + e.getMessage(), e
            );
        }

        return Optional.empty();
    }

    // Listar todas las actividades.
    @Override
    public List<Actividad> listarTodos() {

        List<Actividad> actividades = new ArrayList<>();

        String sql = """
                SELECT
                    a.id_actividad,
                    a.id_criterio,
                    a.nombre,
                    a.descripcion,
                    a.puntaje_maximo,
                    a.fecha_registro,
                    a.estado,
                    ce.id_configuracion,
                    ce.nombre AS nombre_criterio,
                    ce.ponderacion,
                    ce.descripcion AS descripcion_criterio
                FROM actividades a
                INNER JOIN criterios_evaluacion ce
                    ON a.id_criterio = ce.id_criterio
                ORDER BY a.id_actividad
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                actividades.add(mapearActividad(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las actividades: " + e.getMessage(), e
            );
        }

        return actividades;
    }

    // Actualizar una actividad existente.
    @Override
    public boolean actualizar(Actividad actividad) {

        validarActividad(actividad);

        if (actividad.getIdActividad() == null) {
            throw new IllegalArgumentException(
                    "La actividad debe tener un identificador."
            );
        }

        String sql = """
                UPDATE actividades
                SET
                    id_criterio = ?,
                    nombre = ?,
                    descripcion = ?,
                    puntaje_maximo = ?,
                    estado = ?
                WHERE id_actividad = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, actividad.getCriterio().getIdCriterio());
            ps.setString(2, actividad.getNombre());
            ps.setString(3, actividad.getDescripcion());
            ps.setBigDecimal(4, actividad.getPuntajeMaximo());
            ps.setInt(5, actividad.isActiva() ? 1 : 0);
            ps.setLong(6, actividad.getIdActividad());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar la actividad: " + e.getMessage(), e
            );
        }
    }

    // Eliminar una actividad.
    @Override
    public boolean eliminar(Long id) {

        String sql = """
                DELETE FROM actividades
                WHERE id_actividad = ?
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al eliminar la actividad. Puede estar relacionada "
                            + "con calificaciones existentes: " + e.getMessage(),
                    e
            );
        }
    }

    // Buscar actividades por el nombre de su criterio.
    @Override
    public List<Actividad> buscarPorCriterio(String nombreCriterio) {

        List<Actividad> actividades = new ArrayList<>();

        String sql = """
                SELECT
                    a.id_actividad,
                    a.id_criterio,
                    a.nombre,
                    a.descripcion,
                    a.puntaje_maximo,
                    a.fecha_registro,
                    a.estado,
                    ce.id_configuracion,
                    ce.nombre AS nombre_criterio,
                    ce.ponderacion,
                    ce.descripcion AS descripcion_criterio
                FROM actividades a
                INNER JOIN criterios_evaluacion ce
                    ON a.id_criterio = ce.id_criterio
                WHERE ce.nombre = ?
                ORDER BY a.id_actividad
                """;

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombreCriterio);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    actividades.add(mapearActividad(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar actividades por criterio: "
                            + e.getMessage(), e
            );
        }

        return actividades;
    }

    // Convertir el resultado SQL en un objeto Actividad.
    private Actividad mapearActividad(ResultSet rs) throws SQLException {

        CriterioEvaluacion criterio = new CriterioEvaluacion(
                rs.getLong("id_criterio"),
                rs.getLong("id_configuracion"),
                rs.getString("nombre_criterio"),
                rs.getBigDecimal("ponderacion"),
                rs.getString("descripcion_criterio")
        );

        Actividad actividad = new Actividad(
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getBigDecimal("puntaje_maximo"),
                rs.getTimestamp("fecha_registro").toLocalDateTime(),
                criterio
        );

        actividad.setIdActividad(rs.getLong("id_actividad"));
        actividad.setActiva(rs.getInt("estado") == 1);

        return actividad;
    }

    // Validaciones antes de guardar o actualizar.
    private void validarActividad(Actividad actividad) {

        if (actividad == null) {
            throw new IllegalArgumentException(
                    "La actividad no puede ser nula."
            );
        }

        if (actividad.getCriterio() == null
                || actividad.getCriterio().getIdCriterio() == null) {
            throw new IllegalArgumentException(
                    "La actividad debe tener un criterio registrado."
            );
        }

        if (actividad.getFechaRegistro() == null) {
            throw new IllegalArgumentException(
                    "La fecha de registro es obligatoria."
            );
        }
    }
}
