package com.ric.ric.profesor.model;

public class Grupo {
    private int id; // Corresponde a grupos.id_grupo
    private int idAsignacion; // Corresponde a asignaciones_docentes.id_asignacion
    private int idGrado;
    private String nombreGrado;
    private int idCiclo;
    private String nombreCiclo;
    private String nombreNivel;
    private String nombre; // Corresponde a grupos.nombre (ej. "A", "1° A")
    private boolean estado;

    public Grupo() {
    }

    public Grupo(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.estado = true;
    }

    public Grupo(int id, int idAsignacion, int idGrado, String nombreGrado,
                 int idCiclo, String nombreCiclo, String nombreNivel,
                 String nombre, boolean estado) {
        this.id = id;
        this.idAsignacion = idAsignacion;
        this.idGrado = idGrado;
        this.nombreGrado = nombreGrado;
        this.idCiclo = idCiclo;
        this.nombreCiclo = nombreCiclo;
        this.nombreNivel = nombreNivel;
        this.nombre = nombre;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(int idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public int getIdGrado() {
        return idGrado;
    }

    public void setIdGrado(int idGrado) {
        this.idGrado = idGrado;
    }

    public String getNombreGrado() {
        return nombreGrado;
    }

    public void setNombreGrado(String nombreGrado) {
        this.nombreGrado = nombreGrado;
    }

    public int getIdCiclo() {
        return idCiclo;
    }

    public void setIdCiclo(int idCiclo) {
        this.idCiclo = idCiclo;
    }

    public String getNombreCiclo() {
        return nombreCiclo;
    }

    public void setNombreCiclo(String nombreCiclo) {
        this.nombreCiclo = nombreCiclo;
    }

    public String getNombreNivel() {
        return nombreNivel;
    }

    public void setNombreNivel(String nombreNivel) {
        this.nombreNivel = nombreNivel;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    // Mantiene la visualización directa en ComboBox de JavaFX
    @Override
    public String toString() {
        if (nombreGrado != null && !nombreGrado.isBlank()) {
            return nombreGrado + " - " + nombre;
        }
        return nombre;
    }
}