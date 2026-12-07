package com.ric.ric.model.director;

public class GrupoDirector {

    // Estados compatibles con MySQL
    public static final boolean ACTIVO = true;
    public static final boolean INACTIVO = false;

    // Atributos correspondientes a la tabla grupos
    private Integer idGrupo;
    private int idGrado;
    private int idCiclo;
    private String nombre;
    private boolean estado = ACTIVO;

    // Atributos obtenidos mediante consultas relacionadas
    private String nombreGrado;
    private String nombreCiclo;
    private String nombreNivel;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public GrupoDirector() {
    }

    public GrupoDirector(
            Integer idGrupo,
            int idGrado,
            int idCiclo,
            String nombre,
            boolean estado) {

        this.idGrupo = idGrupo;
        this.idGrado = idGrado;
        this.idCiclo = idCiclo;
        this.nombre = nombre;
        this.estado = estado;
    }


    // =====================================================
    // GETTERS Y SETTERS
    // =====================================================

    public Integer getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Integer idGrupo) {
        this.idGrupo = idGrupo;
    }

    public int getIdGrado() {
        return idGrado;
    }

    public void setIdGrado(int idGrado) {
        this.idGrado = idGrado;
    }

    public int getIdCiclo() {
        return idCiclo;
    }

    public void setIdCiclo(int idCiclo) {
        this.idCiclo = idCiclo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public String getNombreGrado() {
        return nombreGrado;
    }

    public void setNombreGrado(String nombreGrado) {
        this.nombreGrado = nombreGrado;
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


    // =====================================================
    // MÉTODOS AUXILIARES
    // =====================================================

    public boolean estaActivo() {
        return estado;
    }

    public boolean estaInactivo() {
        return !estado;
    }

    public String getNombreCompleto() {

        if (nombreGrado != null && !nombreGrado.isBlank()) {
            return nombreGrado + " - " + nombre;
        }

        return nombre;
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}