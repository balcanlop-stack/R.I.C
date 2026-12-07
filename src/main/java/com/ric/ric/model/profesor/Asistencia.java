package com.ric.ric.model.profesor;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Asistencia {

    public enum Estado {
        ASISTENCIA,
        FALTA,
        RETARDO
    }

    private int idAsistencia;
    private int idAlumnoGrupo;
    private LocalDate fecha;
    private Estado estado;
    private String observaciones;
    private int idUsuarioRegistro;
    private LocalDateTime fechaRegistro;

    // Campos informativos obtenidos por JOIN con alumnos_grupos y alumnos
    private int idAlumno;
    private String matricula;
    private String nombreAlumno;
    private int idGrupo;

    public Asistencia() {
    }

    public Asistencia(int idAlumnoGrupo, LocalDate fecha, Estado estado, String observaciones, int idUsuarioRegistro) {
        this.idAlumnoGrupo = idAlumnoGrupo;
        this.fecha = fecha;
        this.estado = estado;
        this.observaciones = observaciones;
        this.idUsuarioRegistro = idUsuarioRegistro;
    }

    public int getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public int getIdAlumnoGrupo() {
        return idAlumnoGrupo;
    }

    public void setIdAlumnoGrupo(int idAlumnoGrupo) {
        this.idAlumnoGrupo = idAlumnoGrupo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public int getIdUsuarioRegistro() {
        return idUsuarioRegistro;
    }

    public void setIdUsuarioRegistro(int idUsuarioRegistro) {
        this.idUsuarioRegistro = idUsuarioRegistro;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public int getIdAlumno() {
        return idAlumno;
    }

    public void setIdAlumno(int idAlumno) {
        this.idAlumno = idAlumno;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        this.nombreAlumno = nombreAlumno;
    }

    public int getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(int idGrupo) {
        this.idGrupo = idGrupo;
    }
}