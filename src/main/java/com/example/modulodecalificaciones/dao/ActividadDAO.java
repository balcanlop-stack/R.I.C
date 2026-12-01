
package com.example.modulodecalificaciones.dao;

import com.example.modulodecalificaciones.model.Actividad;

import java.util.List;

public interface ActividadDAO
        extends RepositorioDAO<Actividad, Long> {

    List<Actividad> buscarPorCriterio(String nombreCriterio);
}
