package com.ric.ric.model.director;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AlumnoDirector {

    // Estados funcionales del alumno
    public static final int ACTIVO = 1;
    public static final int BAJA_TEMPORAL = 2;
    public static final int BAJA_DEFINITIVA = 3;

    // Atributos
    private Integer idAlumno;
    private String matricula;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private int estado;
    private LocalDateTime fechaRegistro;

    // Constructor vacío
    public AlumnoDirector() {
    }

    // Constructor con todos los atributos
    public AlumnoDirector(
            Integer idAlumno,
            String matricula,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            int estado,
            LocalDateTime fechaRegistro) {

        this.idAlumno = idAlumno;
        this.matricula = matricula;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    // Getters y setters

    public Integer getIdAlumno() {
        return idAlumno;
    }

    public void setIdAlumno(Integer idAlumno) {
        this.idAlumno = idAlumno;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    // Métodos auxiliares

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public boolean estaActivo() {
        return estado == ACTIVO;
    }

    public boolean tieneBajaTemporal() {
        return estado == BAJA_TEMPORAL;
    }

    public boolean tieneBajaDefinitiva() {
        return estado == BAJA_DEFINITIVA;
    }
}