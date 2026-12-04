
package com.ric.ric.controller.calificaciones;

import com.ric.ric.model.calificaciones.ConfiguracionEvaluacion;
import com.ric.ric.service.calificaciones.ConfiguracionEvaluacionService;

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
