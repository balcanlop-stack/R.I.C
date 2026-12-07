package com.ric.ric.model.director;

import java.time.LocalDate;

public class MateriaAsignadaDirector {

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

    private Integer idMateriaAsignada;

    private int idAsignacion;

    private int idMateria;

    private LocalDate fechaAsignacion;

    private LocalDate fechaFin;

    private int estado = ACTIVA;


    // =====================================================
    // ATRIBUTOS COMPLEMENTARIOS PARA CONSULTAS
    //
    // Se obtendran mediante JOIN.
    // No representan columnas adicionales en
    // la tabla materias_asignadas.
    // =====================================================

    private int idProfesor;

    private int idGrupo;

    private String nombreMateria;

    private String nombreProfesor;

    private String nombreGrupo;

    private String nombreGrado;

    private String nombreCiclo;


    // =====================================================
    // CONSTRUCTOR VACIO
    // =====================================================

    public MateriaAsignadaDirector() {
    }


    // =====================================================
    // CONSTRUCTOR PRINCIPAL
    // =====================================================

    public MateriaAsignadaDirector(
            Integer idMateriaAsignada,
            int idAsignacion,
            int idMateria,
            LocalDate fechaAsignacion,
            LocalDate fechaFin,
            int estado) {

        this.idMateriaAsignada = idMateriaAsignada;

        this.idAsignacion = idAsignacion;

        this.idMateria = idMateria;

        this.fechaAsignacion = fechaAsignacion;

        this.fechaFin = fechaFin;

        setEstado(estado);
    }


    // =====================================================
    // GETTERS Y SETTERS
    // =====================================================

    public Integer getIdMateriaAsignada() {

        return idMateriaAsignada;
    }

    public void setIdMateriaAsignada(
            Integer idMateriaAsignada) {

        this.idMateriaAsignada = idMateriaAsignada;
    }


    public int getIdAsignacion() {

        return idAsignacion;
    }

    public void setIdAsignacion(
            int idAsignacion) {

        this.idAsignacion = idAsignacion;
    }


    public int getIdMateria() {

        return idMateria;
    }

    public void setIdMateria(
            int idMateria) {

        this.idMateria = idMateria;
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
                    "El estado de la materia asignada "
                            + "no es válido."
            );
        }

        this.estado = estado;
    }


    // =====================================================
    // GETTERS Y SETTERS COMPLEMENTARIOS
    // =====================================================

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


    public String getNombreMateria() {

        return nombreMateria;
    }

    public void setNombreMateria(
            String nombreMateria) {

        this.nombreMateria = nombreMateria;
    }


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
    // COMPROBAR ESTADOS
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
    // COMPROBAR SI ESTA PENDIENTE
    //
    // Compatible con la opcion A:
    // bloqueo estricto.
    // =====================================================

    public boolean estaPendiente() {

        return estaProgramada()
                || estaActiva();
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
    // COMPROBAR EXISTENCIA DE FECHA DE FIN
    // =====================================================

    public boolean tieneFechaFin() {

        return fechaFin != null;
    }


    // =====================================================
    // VALIDAR INTERVALO DE FECHAS
    // =====================================================

    public boolean tieneFechasValidas() {

        if (fechaAsignacion == null) {

            return false;
        }

        return fechaFin == null
                || !fechaFin.isBefore(fechaAsignacion);
    }


    // =====================================================
    // COMPROBAR SI LA MATERIA ASIGNADA HA VENCIDO
    // =====================================================

    public boolean haVencido() {

        return haVencido(LocalDate.now());
    }

    public boolean haVencido(
            LocalDate fechaReferencia) {

        if (fechaReferencia == null) {

            throw new IllegalArgumentException(
                    "La fecha de referencia es obligatoria."
            );
        }

        return fechaFin != null
                && fechaFin.isBefore(fechaReferencia);
    }


    // =====================================================
    // COMPROBAR VIGENCIA PROPIA DE LA MATERIA ASIGNADA
    //
    // El Service debera comprobar tambien la vigencia
    // de la asignacion docente principal.
    // =====================================================

    public boolean estaVigente() {

        return estaVigente(LocalDate.now());
    }

    public boolean estaVigente(
            LocalDate fechaReferencia) {

        if (fechaReferencia == null) {

            throw new IllegalArgumentException(
                    "La fecha de referencia es obligatoria."
            );
        }

        if (!estaActiva()
                || !tieneFechasValidas()) {

            return false;
        }

        if (fechaAsignacion.isAfter(
                fechaReferencia)) {

            return false;
        }

        return !haVencido(fechaReferencia);
    }


    // =====================================================
    // OBTENER NOMBRE COMPLETO DEL GRUPO
    // =====================================================

    public String getNombreCompletoGrupo() {

        if (nombreGrupo == null
                || nombreGrupo.isBlank()) {

            return "Grupo no especificado";
        }

        if (nombreGrado == null
                || nombreGrado.isBlank()) {

            return nombreGrupo;
        }

        return nombreGrado
                + " - "
                + nombreGrupo;
    }


    // =====================================================
    // REPRESENTACION DEL OBJETO
    // =====================================================

    @Override
    public String toString() {

        String materia =
                nombreMateria == null
                        || nombreMateria.isBlank()
                        ? "Materia #" + idMateria
                        : nombreMateria;

        String profesor =
                nombreProfesor == null
                        || nombreProfesor.isBlank()
                        ? "Profesor no especificado"
                        : nombreProfesor;

        return materia
                + " | "
                + profesor
                + " | "
                + getNombreCompletoGrupo()
                + " | "
                + getNombreEstado();
    }
}