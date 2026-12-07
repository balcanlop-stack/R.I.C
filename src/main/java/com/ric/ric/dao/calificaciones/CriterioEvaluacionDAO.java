
package com.ric.ric.dao.calificaciones;

import com.ric.ric.dao.RepositorioDAO;
import com.ric.ric.model.calificaciones.CriterioEvaluacion;

import java.util.List;

public interface CriterioEvaluacionDAO
        extends RepositorioDAO<CriterioEvaluacion, Long> {

    List<CriterioEvaluacion> buscarPorConfiguracion(Long idConfiguracion);
}
