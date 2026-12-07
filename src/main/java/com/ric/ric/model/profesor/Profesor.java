package com.ric.ric.model.profesor;

public class Profesor {

    private int idProfesor;
    private int idUsuario;
    private String numeroEmpleado;
    private String nombre;
    private String correo;
    private boolean estado;

    public Profesor() {
    }

    public Profesor(int idProfesor, int idUsuario, String numeroEmpleado, String nombre, String correo, boolean estado) {
        this.idProfesor = idProfesor;
        this.idUsuario = idUsuario;
        this.numeroEmpleado = numeroEmpleado;
        this.nombre = nombre;
        this.correo = correo;
        this.estado = estado;
    }

    public int getIdProfesor() {
        return idProfesor;
    }

    public void setIdProfesor(int idProfesor) {
        this.idProfesor = idProfesor;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNumeroEmpleado() {
        return numeroEmpleado;
    }

    public void setNumeroEmpleado(String numeroEmpleado) {
        this.numeroEmpleado = numeroEmpleado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return numeroEmpleado != null && !numeroEmpleado.isBlank()
                ? nombre + " (" + numeroEmpleado + ")"
                : nombre;
    }
}