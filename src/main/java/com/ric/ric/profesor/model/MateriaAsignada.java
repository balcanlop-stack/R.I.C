package com.ric.ric.profesor.model;

import java.time.LocalDate;

public class MateriaAsignada {
    private int idMateriaAsignada;
    private int idAsignacion;
    private int idGrupo;
    private String nombreGrupo;
    private int idMateria;
    private String nombreMateria;
    private String descripcionMateria;
    private LocalDate fechaAsignacion;
    private LocalDate fechaFin;
    private int estado; // 1 = PROGRAMADA, 2 = ACTIVA, 3 = INACTIVA, 4 = CANCELADA

    public MateriaAsignada() {
    }

    public MateriaAsignada(int idMateriaAsignada, int idAsignacion, int idGrupo, String nombreGrupo,
                           int idMateria, String nombreMateria, String descripcionMateria,
                           LocalDate fechaAsignacion, LocalDate fechaFin, int estado) {
        this.idMateriaAsignada = idMateriaAsignada;
        this.idAsignacion = idAsignacion;
        this.idGrupo = idGrupo;
        this.nombreGrupo = nombreGrupo;
        this.idMateria = idMateria;
        this.nombreMateria = nombreMateria;
        this.descripcionMateria = descripcionMateria;
        this.fechaAsignacion = fechaAsignacion;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }

    public int getIdMateriaAsignada() {
        return idMateriaAsignada;
    }

    public void setIdMateriaAsignada(int idMateriaAsignada) {
        this.idMateriaAsignada = idMateriaAsignada;
    }

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public int getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(int idGrupo) {
        this.idGrupo = idGrupo;
    }

    public String getNombreGrupo() {
        return nombreGrupo;
    }

    public void setNombreGrupo(String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    public String getNombreMateria() {
        return nombreMateria;
    }

    public void setNombreMateria(String nombreMateria) {
        this.nombreMateria = nombreMateria;
    }

    public String getDescripcionMateria() {
        return descripcionMateria;
    }

    public void setDescripcionMateria(String descripcionMateria) {
        this.descripcionMateria = descripcionMateria;
    }

    public LocalDate getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDate fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return nombreMateria;
    }
}