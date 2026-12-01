
package com.example.modulodecalificaciones.dao;

import com.example.modulodecalificaciones.model.CriterioEvaluacion;

import java.util.List;

public interface CriterioEvaluacionDAO
        extends RepositorioDAO<CriterioEvaluacion, Long> {

    List<CriterioEvaluacion> buscarPorConfiguracion(Long idConfiguracion);
}
