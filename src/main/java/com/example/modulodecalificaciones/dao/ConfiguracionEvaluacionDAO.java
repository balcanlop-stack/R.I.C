
package com.example.modulodecalificaciones.dao;

import com.example.modulodecalificaciones.model.ConfiguracionEvaluacion;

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
