
package com.example.modulodecalificaciones.dao;

import com.example.modulodecalificaciones.model.Calificacion;

import java.util.List;

public interface CalificacionDAO
        extends RepositorioDAO<Calificacion, Long> {

    List<Calificacion> buscarPorInscripcion(Long idInscripcion);

    List<Calificacion> buscarPorActividad(Long idActividad);
}
