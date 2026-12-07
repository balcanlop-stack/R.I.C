package com.ric.ric.model.director;

import java.time.LocalDateTime;

public class ProfesorDirector {

    // =====================================================
    // CONSTANTES DE ESTADO
    // =====================================================

    public static final boolean ACTIVO = true;
    public static final boolean INACTIVO = false;


    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private Integer idProfesor;
    private Integer idUsuario;

    private String nombre;
    private String correo;
    private String numeroEmpleado;

    private boolean estado = ACTIVO;

    private LocalDateTime fechaCreacion;


    // =====================================================
    // CONSTRUCTOR VACIO
    // =====================================================

    public ProfesorDirector() {
    }


    // =====================================================
    // CONSTRUCTOR COMPLETO
    // =====================================================

    public ProfesorDirector(
            Integer idProfesor,
            Integer idUsuario,
            String nombre,
            String correo,
            String numeroEmpleado,
            boolean estado,
            LocalDateTime fechaCreacion) {

        this.idProfesor = idProfesor;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.numeroEmpleado = numeroEmpleado;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }


    // =====================================================
    // GETTERS Y SETTERS
    // =====================================================

    public Integer getIdProfesor() {
        return idProfesor;
    }

    public void setIdProfesor(Integer idProfesor) {
        this.idProfesor = idProfesor;
    }


    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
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


    public String getNumeroEmpleado() {
        return numeroEmpleado;
    }

    public void setNumeroEmpleado(
            String numeroEmpleado) {

        this.numeroEmpleado = numeroEmpleado;
    }


    public boolean getEstado() {
        return estado;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }


    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(
            LocalDateTime fechaCreacion) {

        this.fechaCreacion = fechaCreacion;
    }


    // =====================================================
    // METODOS AUXILIARES DE ESTADO
    // =====================================================

    public boolean estaActivo() {
        return estado == ACTIVO;
    }

    public boolean estaInactivo() {
        return estado == INACTIVO;
    }


    // =====================================================
    // REPRESENTACION DEL PROFESOR
    // =====================================================

    @Override
    public String toString() {

        if (nombre == null || nombre.isBlank()) {

            return "Profesor sin nombre";
        }

        if (numeroEmpleado == null
                || numeroEmpleado.isBlank()) {

            return nombre;
        }

        return nombre + " (" + numeroEmpleado + ")";
    }
}