
package com.ric.ric.dao.calificaciones;

import com.ric.ric.model.calificaciones.HistorialCalificacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface HistorialCalificacionDAO {

    HistorialCalificacion guardar(HistorialCalificacion historial);

    Optional<HistorialCalificacion> buscarPorId(Long idHistorial);

    List<HistorialCalificacion> buscarPorCalificacion(
            Long idCalificacion);

    List<HistorialCalificacion> listarTodos();

    // Operaciones que reutilizan una conexión externa.
    HistorialCalificacion guardar(
            Connection conn, HistorialCalificacion historial)
            throws SQLException;

    List<HistorialCalificacion> buscarPorCalificacion(
            Connection conn, Long idCalificacion)
            throws SQLException;
}
