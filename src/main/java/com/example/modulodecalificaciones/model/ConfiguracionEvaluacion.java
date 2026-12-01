
package com.example.modulodecalificaciones.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConfiguracionEvaluacion {

    private Long id;
    private int version;
    private String materia;
    private String grupo;
    private List<CriterioEvaluacion> criterios;
    private String profesorResponsable;
    private LocalDateTime fechaCreacion;
    private boolean vigente;

    public ConfiguracionEvaluacion(
            Long id,
            int version,
            String materia,
            String grupo,
            List<CriterioEvaluacion> criterios,
            String profesorResponsable,
            LocalDateTime fechaCreacion
    ) {
        this.id = id;
        this.version = version;
        this.materia = materia;
        this.grupo = grupo;
        this.criterios = new ArrayList<>(criterios);
        this.profesorResponsable = profesorResponsable;
        this.fechaCreacion = fechaCreacion;
        this.vigente = true;
    }

    public Long getId() {
        return id;
    }

    public int getVersion() {
        return version;
    }

    public String getMateria() {
        return materia;
    }

    public String getGrupo() {
        return grupo;
    }

    public List<CriterioEvaluacion> getCriterios() {
        return Collections.unmodifiableList(criterios);
    }

    public String getProfesorResponsable() {
        return profesorResponsable;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public boolean isVigente() {
        return vigente;
    }

    public void finalizarVigencia() {
        this.vigente = false;
    }
}
