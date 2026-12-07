package com.ric.ric.model.director;

public class MateriaDirector {

    // =====================================================
    // CONSTANTES DE ESTADO
    // =====================================================

    public static final boolean ACTIVA = true;

    public static final boolean INACTIVA = false;


    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private Integer idMateria;

    private String nombre;

    private String descripcion;

    private int idUsuarioRegistro;

    private boolean estado = ACTIVA;


    // =====================================================
    // CONSTRUCTOR VACIO
    // =====================================================

    public MateriaDirector() {
    }


    // =====================================================
    // CONSTRUCTOR COMPLETO
    // =====================================================

    public MateriaDirector(
            Integer idMateria,
            String nombre,
            String descripcion,
            int idUsuarioRegistro,
            boolean estado) {

        this.idMateria = idMateria;

        this.nombre = nombre;

        this.descripcion = descripcion;

        this.idUsuarioRegistro = idUsuarioRegistro;

        this.estado = estado;
    }


    // =====================================================
    // GETTERS Y SETTERS
    // =====================================================

    public Integer getIdMateria() {

        return idMateria;
    }

    public void setIdMateria(Integer idMateria) {

        this.idMateria = idMateria;
    }


    public String getNombre() {

        return nombre;
    }

    public void setNombre(String nombre) {

        this.nombre = nombre;
    }


    public String getDescripcion() {

        return descripcion;
    }

    public void setDescripcion(String descripcion) {

        this.descripcion = descripcion;
    }


    public int getIdUsuarioRegistro() {

        return idUsuarioRegistro;
    }

    public void setIdUsuarioRegistro(
            int idUsuarioRegistro) {

        this.idUsuarioRegistro = idUsuarioRegistro;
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


    // =====================================================
    // METODOS AUXILIARES DE ESTADO
    // =====================================================

    public boolean estaActiva() {

        return estado == ACTIVA;
    }

    public boolean estaInactiva() {

        return estado == INACTIVA;
    }


    // =====================================================
    // OBTENER NOMBRE DEL ESTADO
    // =====================================================

    public String getNombreEstado() {

        return estaActiva()
                ? "ACTIVA"
                : "INACTIVA";
    }


    // =====================================================
    // COMPROBAR SI TIENE DESCRIPCION
    // =====================================================

    public boolean tieneDescripcion() {

        return descripcion != null
                && !descripcion.isBlank();
    }


    // =====================================================
    // REPRESENTACION DEL OBJETO
    // =====================================================

    @Override
    public String toString() {

        if (nombre == null || nombre.isBlank()) {

            return "Materia sin nombre";
        }

        return nombre;
    }
}