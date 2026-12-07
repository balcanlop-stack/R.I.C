
package com.ric.ric.dao.calificaciones;

import com.ric.ric.model.calificaciones.HistorialCalificacion;

import java.util.List;
import java.util.Optional;

public interface HistorialCalificacionDAO {

    // Registra una nueva modificación en el historial.
    HistorialCalificacion guardar(HistorialCalificacion historial);

    // Busca un registro histórico por su identificador.
    Optional<HistorialCalificacion> buscarPorId(Long idHistorial);

    // Consulta todas las modificaciones de una calificación.
    List<HistorialCalificacion> buscarPorCalificacion(
            Long idCalificacion
    );

    // Consulta todos los registros históricos.
    List<HistorialCalificacion> listarTodos();
}
