
package com.ric.ric.dao.calificaciones;

import com.ric.ric.dao.RepositorioDAO;
import com.ric.ric.model.calificaciones.Calificacion;

import java.util.List;

public interface CalificacionDAO
        extends RepositorioDAO<Calificacion, Long> {

    List<Calificacion> buscarPorInscripcion(Long idInscripcion);

    List<Calificacion> buscarPorActividad(Long idActividad);
}
