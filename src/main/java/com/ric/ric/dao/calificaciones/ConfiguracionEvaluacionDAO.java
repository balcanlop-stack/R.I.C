
package com.ric.ric.dao.calificaciones;

import com.ric.ric.dao.RepositorioDAO;
import com.ric.ric.model.calificaciones.ConfiguracionEvaluacion;

import java.util.List;

public interface ConfiguracionEvaluacionDAO
        extends RepositorioDAO<ConfiguracionEvaluacion, Long> {

    List<ConfiguracionEvaluacion> buscarVersiones(
            String materia,
            String grupo,
            Long idPeriodo
    );

    ConfiguracionEvaluacion buscarVersionVigente(
            String materia,
            String grupo,
            Long idPeriodo
    );
}
