
package com.ric.ric.dao.calificaciones;

import com.ric.ric.dao.RepositorioDAO;
import com.ric.ric.model.calificaciones.Actividad;

import java.util.List;

public interface ActividadDAO
        extends RepositorioDAO<Actividad, Long> {

    List<Actividad> buscarPorCriterio(String nombreCriterio);
}
