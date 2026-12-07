package com.ric.ric.model.director;

import java.time.LocalDate;

public class AsignacionDocenteDirector {

    // =====================================================
    // CONSTANTES DE ESTADO
    // =====================================================

    public static final int PROGRAMADA = 1;

    public static final int ACTIVA = 2;

    public static final int INACTIVA = 3;

    public static final int CANCELADA = 4;


    // =====================================================
    // ATRIBUTOS PRINCIPALES
    // =====================================================

    private Integer idAsignacion;

    private int idProfesor;

    private int idGrupo;

    private LocalDate fechaAsignacion;

    private LocalDate fechaFin;

    private int estado = ACTIVA;


    // =====================================================
    // ATRIBUTOS AUXILIARES PARA CONSULTAS
    // =====================================================

    private String nombreProfesor;

    private String nombreGrupo;

    private String nombreGrado;

    private String nombreCiclo;


    // =====================================================
    // CONSTRUCTOR VACIO
    // =====================================================

    public AsignacionDocenteDirector() {
    }


    // =====================================================
    // CONSTRUCTOR PRINCIPAL
    // =====================================================

    public AsignacionDocenteDirector(
            Integer idAsignacion,
            int idProfesor,
            int idGrupo,
            LocalDate fechaAsignacion,
            LocalDate fechaFin,
            int estado) {

        this.idAsignacion = idAsignacion;

        this.idProfesor = idProfesor;

        this.idGrupo = idGrupo;

        this.fechaAsignacion = fechaAsignacion;

        this.fechaFin = fechaFin;

        setEstado(estado);
    }


    // =====================================================
    // GETTERS Y SETTERS PRINCIPALES
    // =====================================================

    public Integer getIdAsignacion() {

        return idAsignacion;
    }

    public void setIdAsignacion(
            Integer idAsignacion) {

        this.idAsignacion = idAsignacion;
    }


    public int getIdProfesor() {

        return idProfesor;
    }

    public void setIdProfesor(
            int idProfesor) {

        this.idProfesor = idProfesor;
    }


    public int getIdGrupo() {

        return idGrupo;
    }

    public void setIdGrupo(
            int idGrupo) {

        this.idGrupo = idGrupo;
    }


    public LocalDate getFechaAsignacion() {

        return fechaAsignacion;
    }

    public void setFechaAsignacion(
            LocalDate fechaAsignacion) {

        this.fechaAsignacion = fechaAsignacion;
    }


    public LocalDate getFechaFin() {

        return fechaFin;
    }

    public void setFechaFin(
            LocalDate fechaFin) {

        this.fechaFin = fechaFin;
    }


    public int getEstado() {

        return estado;
    }

    public void setEstado(int estado) {

        if (!esEstadoValido(estado)) {

            throw new IllegalArgumentException(
                    "El estado de la asignación "
                            + "docente no es válido."
            );
        }

        this.estado = estado;
    }


    // =====================================================
    // GETTERS Y SETTERS AUXILIARES
    // =====================================================

    public String getNombreProfesor() {

        return nombreProfesor;
    }

    public void setNombreProfesor(
            String nombreProfesor) {

        this.nombreProfesor = nombreProfesor;
    }


    public String getNombreGrupo() {

        return nombreGrupo;
    }

    public void setNombreGrupo(
            String nombreGrupo) {

        this.nombreGrupo = nombreGrupo;
    }


    public String getNombreGrado() {

        return nombreGrado;
    }

    public void setNombreGrado(
            String nombreGrado) {

        this.nombreGrado = nombreGrado;
    }


    public String getNombreCiclo() {

        return nombreCiclo;
    }

    public void setNombreCiclo(
            String nombreCiclo) {

        this.nombreCiclo = nombreCiclo;
    }


    // =====================================================
    // VALIDAR ESTADO
    // =====================================================

    public static boolean esEstadoValido(
            int estado) {

        return estado == PROGRAMADA
                || estado == ACTIVA
                || estado == INACTIVA
                || estado == CANCELADA;
    }


    // =====================================================
    // METODOS AUXILIARES DE ESTADO
    // =====================================================

    public boolean estaProgramada() {

        return estado == PROGRAMADA;
    }

    public boolean estaActiva() {

        return estado == ACTIVA;
    }

    public boolean estaInactiva() {

        return estado == INACTIVA;
    }

    public boolean estaCancelada() {

        return estado == CANCELADA;
    }


    // =====================================================
    // OBTENER NOMBRE DEL ESTADO
    // =====================================================

    public String getNombreEstado() {

        return switch (estado) {

            case PROGRAMADA -> "PROGRAMADA";

            case ACTIVA -> "ACTIVA";

            case INACTIVA -> "INACTIVA";

            case CANCELADA -> "CANCELADA";

            default -> "DESCONOCIDO";
        };
    }


    // =====================================================
    // COMPROBAR SI TIENE FECHA DE FINALIZACION
    // =====================================================

    public boolean tieneFechaFin() {

        return fechaFin != null;
    }


    // =====================================================
    // VALIDAR COHERENCIA DE FECHAS
    // =====================================================

    public boolean tieneFechasValidas() {

        if (fechaAsignacion == null) {

            return false;
        }

        return fechaFin == null
                || !fechaFin.isBefore(
                fechaAsignacion
        );
    }


    // =====================================================
    // COMPROBAR SI LA ASIGNACION HA VENCIDO
    // =====================================================

    public boolean haVencido() {

        return haVencido(
                LocalDate.now()
        );
    }

    public boolean haVencido(
            LocalDate fechaReferencia) {

        if (fechaReferencia == null) {

            throw new IllegalArgumentException(
                    "La fecha de referencia "
                            + "es obligatoria."
            );
        }

        return fechaFin != null
                && fechaFin.isBefore(
                fechaReferencia
        );
    }


    // =====================================================
    // COMPROBAR VIGENCIA DE LA ASIGNACION
    // =====================================================

    public boolean estaVigente() {

        return estaVigente(
                LocalDate.now()
        );
    }

    public boolean estaVigente(
            LocalDate fechaReferencia) {

        if (fechaReferencia == null) {

            throw new IllegalArgumentException(
                    "La fecha de referencia "
                            + "es obligatoria."
            );
        }

        if (!estaActiva()
                || !tieneFechasValidas()) {

            return false;
        }

        if (fechaReferencia.isBefore(
                fechaAsignacion)) {

            return false;
        }

        return fechaFin == null
                || !fechaReferencia.isAfter(
                fechaFin
        );
    }


    // =====================================================
    // OBTENER NOMBRE COMPLETO DEL GRUPO
    // =====================================================

    public String getNombreCompletoGrupo() {

        String grupo =
                nombreGrupo == null
                        || nombreGrupo.isBlank()
                        ? "Grupo " + idGrupo
                        : nombreGrupo;

        if (nombreGrado == null
                || nombreGrado.isBlank()) {

            return grupo;
        }

        return nombreGrado
                + " - "
                + grupo;
    }


    // =====================================================
    // REPRESENTACION DEL OBJETO
    // =====================================================

    @Override
    public String toString() {

        String profesor =
                nombreProfesor == null
                        || nombreProfesor.isBlank()
                        ? "Profesor " + idProfesor
                        : nombreProfesor;

        return profesor
                + " | "
                + getNombreCompletoGrupo()
                + " | "
                + getNombreEstado();
    }
}