
package com.ric.ric.dao.calificaciones;

import com.ric.ric.dao.RepositorioDAO;
import com.ric.ric.model.calificaciones.Calificacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CalificacionDAO
        extends RepositorioDAO<Calificacion, Long> {

    List<Calificacion> buscarPorInscripcion(Long idInscripcion);

    List<Calificacion> buscarPorActividad(Long idActividad);

    // Operaciones que reutilizan una conexión externa.
    Calificacion guardar(Connection conn, Calificacion calificacion)
            throws SQLException;

    Optional<Calificacion> buscarPorId(Connection conn, Long id)
            throws SQLException;

    boolean actualizar(Connection conn, Calificacion calificacion)
            throws SQLException;

    List<Calificacion> buscarPorInscripcion(
            Connection conn, Long idInscripcion) throws SQLException;

    List<Calificacion> buscarPorActividad(
            Connection conn, Long idActividad) throws SQLException;
}
