
package com.example.modulodecalificaciones.controller;

import com.example.modulodecalificaciones.model.ConfiguracionEvaluacion;
import com.example.modulodecalificaciones.service.ConfiguracionEvaluacionService;

public class ConfiguracionController {

    private final ConfiguracionEvaluacionService configuracionService;

    public ConfiguracionController() {
        this.configuracionService =
                new ConfiguracionEvaluacionService();
    }

    public void validarConfiguracion(
            ConfiguracionEvaluacion configuracion
    ) {
        configuracionService.validarConfiguracion(configuracion);
    }
}
