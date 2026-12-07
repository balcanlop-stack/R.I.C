package com.ric.ric.model.director;

import java.time.LocalDateTime;

public class HistorialAlumnoDirector {

    // =====================================================
    // CONSTANTES DE TIPOS DE MODIFICACION
    // =====================================================

    public static final String MODIFICACION_DATOS =
            "MODIFICACION_DATOS";

    public static final String BAJA_TEMPORAL =
            "BAJA_TEMPORAL";

    public static final String BAJA_DEFINITIVA =
            "BAJA_DEFINITIVA";

    public static final String REINCORPORACION =
            "REINCORPORACION";


    // =====================================================
    // CONSTANTES DE CAMPOS MODIFICABLES
    // =====================================================

    public static final String CAMPO_MATRICULA =
            "matricula";

    public static final String CAMPO_NOMBRES =
            "nombres";

    public static final String CAMPO_APELLIDOS =
            "apellidos";

    public static final String CAMPO_FECHA_NACIMIENTO =
            "fecha_nacimiento";

    public static final String CAMPO_ESTADO =
            "estado";


    // =====================================================
    // ATRIBUTOS DE LA TABLA historial_alumnos
    // =====================================================

    private Integer idHistorial;

    private int idAlumno;

    private int idUsuario;

    private String tipoModificacion;

    private String campoModificado;

    private String valorAnterior;

    private String valorNuevo;

    private String motivo;

    private LocalDateTime fechaModificacion;


    // =====================================================
    // ATRIBUTOS COMPLEMENTARIOS PARA CONSULTAS
    //
    // No son columnas de historial_alumnos.
    // Se obtendran mediante JOIN.
    // =====================================================

    private String matriculaAlumno;

    private String nombreAlumno;

    private String nombreUsuario;


    // =====================================================
    // CONSTRUCTOR VACIO
    // =====================================================

    public HistorialAlumnoDirector() {
    }


    // =====================================================
    // CONSTRUCTOR COMPLETO
    // =====================================================

    public HistorialAlumnoDirector(
            Integer idHistorial,
            int idAlumno,
            int idUsuario,
            String tipoModificacion,
            String campoModificado,
            String valorAnterior,
            String valorNuevo,
            String motivo,
            LocalDateTime fechaModificacion) {

        this.idHistorial = idHistorial;

        this.idAlumno = idAlumno;

        this.idUsuario = idUsuario;

        this.tipoModificacion = tipoModificacion;

        this.campoModificado = campoModificado;

        this.valorAnterior = valorAnterior;

        this.valorNuevo = valorNuevo;

        this.motivo = motivo;

        this.fechaModificacion = fechaModificacion;
    }


    // =====================================================
    // CONSTRUCTOR PARA NUEVOS REGISTROS
    //
    // MySQL genera el ID y la fecha de modificacion.
    // =====================================================

    public HistorialAlumnoDirector(
            int idAlumno,
            int idUsuario,
            String tipoModificacion,
            String campoModificado,
            String valorAnterior,
            String valorNuevo,
            String motivo) {

        this(
                null,
                idAlumno,
                idUsuario,
                tipoModificacion,
                campoModificado,
                valorAnterior,
                valorNuevo,
                motivo,
                null
        );
    }


    // =====================================================
    // GETTERS Y SETTERS
    // =====================================================

    public Integer getIdHistorial() {
        return idHistorial;
    }

    public void setIdHistorial(Integer idHistorial) {
        this.idHistorial = idHistorial;
    }

    public int getIdAlumno() {
        return idAlumno;
    }

    public void setIdAlumno(int idAlumno) {
        this.idAlumno = idAlumno;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTipoModificacion() {
        return tipoModificacion;
    }

    public void setTipoModificacion(
            String tipoModificacion) {

        this.tipoModificacion = tipoModificacion;
    }

    public String getCampoModificado() {
        return campoModificado;
    }

    public void setCampoModificado(
            String campoModificado) {

        this.campoModificado = campoModificado;
    }

    public String getValorAnterior() {
        return valorAnterior;
    }

    public void setValorAnterior(
            String valorAnterior) {

        this.valorAnterior = valorAnterior;
    }

    public String getValorNuevo() {
        return valorNuevo;
    }

    public void setValorNuevo(
            String valorNuevo) {

        this.valorNuevo = valorNuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(
            LocalDateTime fechaModificacion) {

        this.fechaModificacion = fechaModificacion;
    }


    // =====================================================
    // GETTERS Y SETTERS COMPLEMENTARIOS
    // =====================================================

    public String getMatriculaAlumno() {
        return matriculaAlumno;
    }

    public void setMatriculaAlumno(
            String matriculaAlumno) {

        this.matriculaAlumno = matriculaAlumno;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(
            String nombreAlumno) {

        this.nombreAlumno = nombreAlumno;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(
            String nombreUsuario) {

        this.nombreUsuario = nombreUsuario;
    }


    // =====================================================
    // IDENTIFICAR TIPO DE MODIFICACION
    // =====================================================

    public boolean esModificacionDatos() {

        return MODIFICACION_DATOS.equals(
                tipoModificacion
        );
    }

    public boolean esBajaTemporal() {

        return BAJA_TEMPORAL.equals(
                tipoModificacion
        );
    }

    public boolean esBajaDefinitiva() {

        return BAJA_DEFINITIVA.equals(
                tipoModificacion
        );
    }

    public boolean esReincorporacion() {

        return REINCORPORACION.equals(
                tipoModificacion
        );
    }

    public boolean esCambioEstado() {

        return CAMPO_ESTADO.equals(
                campoModificado
        );
    }


    // =====================================================
    // COMPROBAR SI EXISTE UN CAMBIO REAL
    // =====================================================

    public boolean tieneCambio() {

        return !java.util.Objects.equals(
                valorAnterior,
                valorNuevo
        );
    }


    // =====================================================
    // OBTENER NOMBRE LEGIBLE DEL TIPO DE MODIFICACION
    // =====================================================

    public String getNombreTipoModificacion() {

        if (tipoModificacion == null) {

            return "No especificado";
        }

        return switch (tipoModificacion) {

            case MODIFICACION_DATOS ->
                    "Modificación de datos";

            case BAJA_TEMPORAL ->
                    "Baja temporal";

            case BAJA_DEFINITIVA ->
                    "Baja definitiva";

            case REINCORPORACION ->
                    "Reincorporación";

            default -> tipoModificacion;
        };
    }


    // =====================================================
    // OBTENER NOMBRE LEGIBLE DEL CAMPO MODIFICADO
    // =====================================================

    public String getNombreCampoModificado() {

        if (campoModificado == null) {

            return "No especificado";
        }

        return switch (campoModificado) {

            case CAMPO_MATRICULA ->
                    "Matrícula";

            case CAMPO_NOMBRES ->
                    "Nombres";

            case CAMPO_APELLIDOS ->
                    "Apellidos";

            case CAMPO_FECHA_NACIMIENTO ->
                    "Fecha de nacimiento";

            case CAMPO_ESTADO ->
                    "Estado";

            default -> campoModificado;
        };
    }


    // =====================================================
    // REPRESENTACION DEL VALOR ANTERIOR
    // =====================================================

    public String getValorAnteriorVisible() {

        return obtenerValorVisible(
                valorAnterior
        );
    }


    // =====================================================
    // REPRESENTACION DEL VALOR NUEVO
    // =====================================================

    public String getValorNuevoVisible() {

        return obtenerValorVisible(
                valorNuevo
        );
    }


    // =====================================================
    // FORMATEAR VALORES PARA LA INTERFAZ
    // =====================================================

    private String obtenerValorVisible(String valor) {

        if (valor == null) {

            return "Sin información";
        }

        if (esCambioEstado()) {

            if ("1".equals(valor)
                    || "true".equalsIgnoreCase(valor)) {

                return "Activo";
            }

            if ("0".equals(valor)
                    || "false".equalsIgnoreCase(valor)) {

                return "Inactivo";
            }
        }

        return valor;
    }


    // =====================================================
    // RESUMEN DEL CAMBIO REALIZADO
    // =====================================================

    public String getResumenCambio() {

        return getNombreCampoModificado()
                + ": "
                + getValorAnteriorVisible()
                + " -> "
                + getValorNuevoVisible();
    }


    // =====================================================
    // REPRESENTACION DEL REGISTRO
    // =====================================================

    @Override
    public String toString() {

        String alumno =
                nombreAlumno == null
                        || nombreAlumno.isBlank()

                        ? "Alumno #" + idAlumno
                        : nombreAlumno;

        return alumno
                + " | "
                + getNombreTipoModificacion()
                + " | "
                + getResumenCambio();
    }
}