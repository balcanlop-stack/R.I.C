
package com.ric.ric.model.calificaciones;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConfiguracionEvaluacion {

    private Long id;
    private Long idMateriaAsignada;
    private Long idPeriodo;
    private Long idUsuarioCreacion;

    private int version;
    private String materia;
    private String grupo;
    private List<CriterioEvaluacion> criterios;
    private String profesorResponsable;
    private LocalDateTime fechaCreacion;
    private boolean vigente;

    // Constructor anterior: se conserva por compatibilidad.
    public ConfiguracionEvaluacion(
            Long id,
            int version,
            String materia,
            String grupo,
            List<CriterioEvaluacion> criterios,
            String profesorResponsable,
            LocalDateTime fechaCreacion) {

        this(id, null, null, null, version, materia, grupo,
                criterios, profesorResponsable, fechaCreacion, true);
    }

    // Constructor para persistencia en la base de datos.
    public ConfiguracionEvaluacion(
            Long id,
            Long idMateriaAsignada,
            Long idPeriodo,
            Long idUsuarioCreacion,
            int version,
            String materia,
            String grupo,
            List<CriterioEvaluacion> criterios,
            String profesorResponsable,
            LocalDateTime fechaCreacion,
            boolean vigente) {

        this.id = id;
        this.idMateriaAsignada = idMateriaAsignada;
        this.idPeriodo = idPeriodo;
        this.idUsuarioCreacion = idUsuarioCreacion;
        this.version = version;
        this.materia = materia;
        this.grupo = grupo;
        this.criterios = new ArrayList<>(
                criterios == null ? Collections.emptyList() : criterios);
        this.profesorResponsable = profesorResponsable;
        this.fechaCreacion = fechaCreacion;
        this.vigente = vigente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("El ID debe ser positivo.");
        }
        this.id = id;
    }

    public Long getIdMateriaAsignada() {
        return idMateriaAsignada;
    }

    public void setIdMateriaAsignada(Long idMateriaAsignada) {
        if (idMateriaAsignada != null && idMateriaAsignada <= 0) {
            throw new IllegalArgumentException("ID de materia asignada inválido.");
        }
        this.idMateriaAsignada = idMateriaAsignada;
    }

    public Long getIdPeriodo() {
        return idPeriodo;
    }

    public void setIdPeriodo(Long idPeriodo) {
        if (idPeriodo != null && idPeriodo <= 0) {
            throw new IllegalArgumentException("ID de periodo inválido.");
        }
        this.idPeriodo = idPeriodo;
    }

    public Long getIdUsuarioCreacion() {
        return idUsuarioCreacion;
    }

    public void setIdUsuarioCreacion(Long idUsuarioCreacion) {
        if (idUsuarioCreacion != null && idUsuarioCreacion <= 0) {
            throw new IllegalArgumentException("ID de usuario inválido.");
        }
        this.idUsuarioCreacion = idUsuarioCreacion;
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
