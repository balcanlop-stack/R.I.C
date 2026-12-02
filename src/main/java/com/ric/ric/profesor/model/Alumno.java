package com.ric.ric.profesor.model;

import java.time.LocalDate;

public class Alumno {
    private int idAlumno;
    private String matricula;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private boolean estado;
    private int idGrupo;

    public Alumno() {
    }

    public Alumno(String matricula, String nombre) {
        this.matricula = matricula;
        this.nombres = nombre;
        this.apellidos = "";
        this.estado = true;
    }

    public Alumno(String matricula, String nombre, int idGrupo) {
        this(matricula, nombre);
        this.idGrupo = idGrupo;
    }

    public Alumno(int idAlumno, String matricula, String nombres, String apellidos,
                  LocalDate fechaNacimiento, boolean estado, int idGrupo) {
        this.idAlumno = idAlumno;
        this.matricula = matricula;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.estado = estado;
        this.idGrupo = idGrupo;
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

    // Mantiene compatibilidad con PropertyValueFactory("nombre") en JavaFX
    public String getNombre() {
        String n = (nombres != null) ? nombres.trim() : "";
        String a = (apellidos != null) ? apellidos.trim() : "";
        return (n + " " + a).trim();
    }

    public void setNombre(String nombre) {
        this.nombres = nombre;
        this.apellidos = "";
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public int getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(int idGrupo) {
        this.idGrupo = idGrupo;
    }

    @Override
    public String toString() {
        return matricula + " - " + getNombre();
    }
}