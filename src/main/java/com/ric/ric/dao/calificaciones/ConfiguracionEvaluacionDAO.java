
package com.ric.ric.dao.calificaciones;

import com.ric.ric.dao.RepositorioDAO;
import com.ric.ric.model.calificaciones.ConfiguracionEvaluacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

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

    List<ConfiguracionEvaluacion> buscarVersiones(
            Long idMateriaAsignada,
            Long idPeriodo
    );

    ConfiguracionEvaluacion buscarVersionVigente(
            Long idMateriaAsignada,
            Long idPeriodo
    );

    ConfiguracionEvaluacion guardar(
            Connection conexion,
            ConfiguracionEvaluacion configuracion
    ) throws SQLException;

    Optional<ConfiguracionEvaluacion> buscarPorId(
            Connection conexion,
            Long id
    ) throws SQLException;

    ConfiguracionEvaluacion buscarVersionVigente(
            Connection conexion,
            Long idMateriaAsignada,
            Long idPeriodo
    ) throws SQLException;

    int obtenerSiguienteVersion(
            Connection conexion,
            Long idMateriaAsignada,
            Long idPeriodo
    ) throws SQLException;

    boolean marcarHistorica(
            Connection conexion,
            Long idConfiguracion
    ) throws SQLException;
}
