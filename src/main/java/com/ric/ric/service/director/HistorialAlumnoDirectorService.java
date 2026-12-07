package com.ric.ric.service.director;

import com.ric.ric.dao.director.HistorialAlumnoDirectorDAO;

import com.ric.ric.model.director.HistorialAlumnoDirector;
import com.ric.ric.model.director.AlumnoDirector;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class HistorialAlumnoDirectorService {

    // =====================================================
    // CONSTANTES
    // =====================================================

    private static final int MAX_MOTIVO = 255;

    private static final int MAX_TIPO_MODIFICACION = 50;

    private static final int MAX_CAMPO_MODIFICADO = 50;


    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private final HistorialAlumnoDirectorDAO historialDAO;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public HistorialAlumnoDirectorService() {

        this(new HistorialAlumnoDirectorDAO());
    }

    public HistorialAlumnoDirectorService(
            HistorialAlumnoDirectorDAO historialDAO) {

        this.historialDAO = Objects.requireNonNull(
                historialDAO,
                "El DAO de historial es obligatorio."
        );
    }


    // =====================================================
    // VALIDAR DIRECTOR RESPONSABLE
    // =====================================================

    public void validarDirectorResponsable(
            Connection conexion,
            int idUsuario)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idUsuario,
                "usuario"
        );

        if (!historialDAO.esDirectorActivo(
                conexion,
                idUsuario)) {

            throw new IllegalArgumentException(
                    "El usuario responsable debe ser "
                            + "un Director activo."
            );
        }
    }


    // =====================================================
    // VALIDAR MOTIVO DE MODIFICACION
    // =====================================================

    public String validarMotivo(String motivo) {

        return validarTextoObligatorio(
                motivo,
                MAX_MOTIVO,
                "motivo"
        );
    }


    // =====================================================
    // REGISTRAR CAMBIOS DE DATOS PERSONALES
    //
    // Debe ejecutarse dentro de la misma transaccion
    // que actualiza los datos del alumno.
    // =====================================================

    List<HistorialAlumnoDirector> registrarCambiosDatos(
            Connection conexion,
            AlumnoDirector alumnoAnterior,
            AlumnoDirector alumnoActualizado,
            int idUsuario,
            String motivo)
            throws SQLException {

        validarTransaccion(conexion);

        validarAlumnos(
                alumnoAnterior,
                alumnoActualizado
        );

        validarDirectorResponsable(
                conexion,
                idUsuario
        );

        String motivoValidado =
                validarMotivo(motivo);

        if (alumnoAnterior.getEstado()
                != alumnoActualizado.getEstado()) {

            throw new IllegalArgumentException(
                    "Los cambios de estado deben "
                            + "registrarse mediante "
                            + "su operación correspondiente."
            );
        }

        int idAlumno =
                alumnoAnterior.getIdAlumno();

        List<HistorialAlumnoDirector> cambios =
                new ArrayList<>();

        // Comparar matricula.

        agregarCambio(
                cambios,
                idAlumno,
                idUsuario,
                HistorialAlumnoDirector.CAMPO_MATRICULA,
                alumnoAnterior.getMatricula(),
                alumnoActualizado.getMatricula(),
                motivoValidado
        );

        // Comparar nombres.

        agregarCambio(
                cambios,
                idAlumno,
                idUsuario,
                HistorialAlumnoDirector.CAMPO_NOMBRES,
                alumnoAnterior.getNombres(),
                alumnoActualizado.getNombres(),
                motivoValidado
        );

        // Comparar apellidos.

        agregarCambio(
                cambios,
                idAlumno,
                idUsuario,
                HistorialAlumnoDirector.CAMPO_APELLIDOS,
                alumnoAnterior.getApellidos(),
                alumnoActualizado.getApellidos(),
                motivoValidado
        );

        // Comparar fecha de nacimiento.

        agregarCambio(
                cambios,
                idAlumno,
                idUsuario,
                HistorialAlumnoDirector
                        .CAMPO_FECHA_NACIMIENTO,
                convertirFecha(
                        alumnoAnterior.getFechaNacimiento()
                ),
                convertirFecha(
                        alumnoActualizado.getFechaNacimiento()
                ),
                motivoValidado
        );

        List<HistorialAlumnoDirector> registrados =
                new ArrayList<>();

        for (HistorialAlumnoDirector cambio : cambios) {

            HistorialAlumnoDirector registrado =
                    guardarRegistro(
                            conexion,
                            cambio
                    );

            registrados.add(registrado);
        }

        return List.copyOf(registrados);
    }


    // =====================================================
    // AGREGAR CAMBIO SI LOS VALORES SON DIFERENTES
    // =====================================================

    private void agregarCambio(
            List<HistorialAlumnoDirector> cambios,
            int idAlumno,
            int idUsuario,
            String campoModificado,
            String valorAnterior,
            String valorNuevo,
            String motivo) {

        if (Objects.equals(
                valorAnterior,
                valorNuevo)) {

            return;
        }

        HistorialAlumnoDirector historial =
                new HistorialAlumnoDirector(
                        idAlumno,
                        idUsuario,
                        HistorialAlumnoDirector
                                .MODIFICACION_DATOS,
                        campoModificado,
                        valorAnterior,
                        valorNuevo,
                        motivo
                );

        cambios.add(historial);
    }


    // =====================================================
    // REGISTRAR CAMBIO DE ESTADO
    //
    // Metodo interno para la futura integracion
    // de bajas y reincorporaciones.
    // =====================================================

    HistorialAlumnoDirector registrarCambioEstado(
            Connection conexion,
            int idAlumno,
            int idUsuario,
            String tipoModificacion,
            boolean estadoAnterior,
            boolean estadoNuevo,
            String motivo)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idAlumno,
                "alumno"
        );

        validarDirectorResponsable(
                conexion,
                idUsuario
        );

        String motivoValidado =
                validarMotivo(motivo);

        validarCambioEstado(
                tipoModificacion,
                estadoAnterior,
                estadoNuevo
        );

        HistorialAlumnoDirector historial =
                new HistorialAlumnoDirector(
                        idAlumno,
                        idUsuario,
                        tipoModificacion,
                        HistorialAlumnoDirector.CAMPO_ESTADO,
                        convertirEstado(estadoAnterior),
                        convertirEstado(estadoNuevo),
                        motivoValidado
                );

        return guardarRegistro(
                conexion,
                historial
        );
    }


    // =====================================================
    // VALIDAR CAMBIO DE ESTADO
    // =====================================================

    private void validarCambioEstado(
            String tipoModificacion,
            boolean estadoAnterior,
            boolean estadoNuevo) {

        if (tipoModificacion == null) {

            throw new IllegalArgumentException(
                    "El tipo de modificación es obligatorio."
            );
        }

        if (estadoAnterior == estadoNuevo) {

            throw new IllegalArgumentException(
                    "El estado anterior y el nuevo "
                            + "no pueden ser iguales."
            );
        }

        switch (tipoModificacion) {

            case HistorialAlumnoDirector.BAJA_TEMPORAL,
                 HistorialAlumnoDirector.BAJA_DEFINITIVA -> {

                if (!estadoAnterior || estadoNuevo) {

                    throw new IllegalArgumentException(
                            "Una baja debe cambiar el estado "
                                    + "de activo a inactivo."
                    );
                }
            }

            case HistorialAlumnoDirector.REINCORPORACION -> {

                if (estadoAnterior || !estadoNuevo) {

                    throw new IllegalArgumentException(
                            "Una reincorporación debe cambiar "
                                    + "el estado de inactivo "
                                    + "a activo."
                    );
                }
            }

            default -> throw new IllegalArgumentException(
                    "El tipo de cambio de estado no es válido."
            );
        }
    }


    // =====================================================
    // GUARDAR REGISTRO HISTORICO VALIDADO
    //
    // No inicia ni finaliza la transaccion.
    // =====================================================

    private HistorialAlumnoDirector guardarRegistro(
            Connection conexion,
            HistorialAlumnoDirector historial)
            throws SQLException {

        validarTransaccion(conexion);

        validarRegistro(historial);

        return historialDAO.guardar(
                conexion,
                historial
        );
    }


    // =====================================================
    // BUSCAR HISTORIAL POR ID
    // =====================================================

    public Optional<HistorialAlumnoDirector> buscarPorId(
            int idHistorial)
            throws SQLException {

        validarId(
                idHistorial,
                "historial"
        );

        return historialDAO.buscarPorId(
                idHistorial
        );
    }


    // =====================================================
    // LISTAR HISTORIAL GENERAL
    // =====================================================

    public List<HistorialAlumnoDirector> listarHistorial()
            throws SQLException {

        return historialDAO.listarTodos();
    }


    // =====================================================
    // LISTAR HISTORIAL POR ALUMNO
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarHistorialPorAlumno(
            int idAlumno)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        return historialDAO.listarPorAlumno(
                idAlumno
        );
    }


    // =====================================================
    // LISTAR HISTORIAL POR USUARIO
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarHistorialPorUsuario(
            int idUsuario)
            throws SQLException {

        validarId(
                idUsuario,
                "usuario"
        );

        return historialDAO.listarPorUsuario(
                idUsuario
        );
    }


    // =====================================================
    // LISTAR HISTORIAL POR TIPO DE MODIFICACION
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarHistorialPorTipo(
            String tipoModificacion)
            throws SQLException {

        String tipoValidado =
                validarTextoObligatorio(
                        tipoModificacion,
                        MAX_TIPO_MODIFICACION,
                        "tipo de modificación"
                );

        return historialDAO.listarPorTipoModificacion(
                tipoValidado
        );
    }


    // =====================================================
    // LISTAR HISTORIAL POR CAMPO MODIFICADO
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarHistorialPorCampo(
            String campoModificado)
            throws SQLException {

        String campoValidado =
                validarTextoObligatorio(
                        campoModificado,
                        MAX_CAMPO_MODIFICADO,
                        "campo modificado"
                );

        return historialDAO.listarPorCampoModificado(
                campoValidado
        );
    }


    // =====================================================
    // LISTAR HISTORIAL POR ALUMNO Y TIPO
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarHistorialPorAlumnoYTipo(
            int idAlumno,
            String tipoModificacion)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        String tipoValidado =
                validarTextoObligatorio(
                        tipoModificacion,
                        MAX_TIPO_MODIFICACION,
                        "tipo de modificación"
                );

        return historialDAO.listarPorAlumnoYTipo(
                idAlumno,
                tipoValidado
        );
    }


    // =====================================================
    // LISTAR MODIFICACIONES DE DATOS
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarModificacionesDatos()
            throws SQLException {

        return listarHistorialPorTipo(
                HistorialAlumnoDirector.MODIFICACION_DATOS
        );
    }


    // =====================================================
    // LISTAR BAJAS TEMPORALES
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarBajasTemporales()
            throws SQLException {

        return listarHistorialPorTipo(
                HistorialAlumnoDirector.BAJA_TEMPORAL
        );
    }


    // =====================================================
    // LISTAR BAJAS DEFINITIVAS
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarBajasDefinitivas()
            throws SQLException {

        return listarHistorialPorTipo(
                HistorialAlumnoDirector.BAJA_DEFINITIVA
        );
    }


    // =====================================================
    // LISTAR REINCORPORACIONES
    // =====================================================

    public List<HistorialAlumnoDirector>
    listarReincorporaciones()
            throws SQLException {

        return listarHistorialPorTipo(
                HistorialAlumnoDirector.REINCORPORACION
        );
    }


    // =====================================================
    // BUSCAR ULTIMO CAMBIO DE ESTADO
    // =====================================================

    public Optional<HistorialAlumnoDirector>
    buscarUltimoCambioEstado(
            int idAlumno)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        return historialDAO.buscarUltimoCambioEstado(
                idAlumno
        );
    }


    // =====================================================
    // BUSCAR ULTIMO CAMBIO DE ESTADO
    // DENTRO DE UNA TRANSACCION
    // =====================================================

    public Optional<HistorialAlumnoDirector>
    buscarUltimoCambioEstado(
            Connection conexion,
            int idAlumno)
            throws SQLException {

        validarTransaccion(conexion);

        validarId(
                idAlumno,
                "alumno"
        );

        return historialDAO.buscarUltimoCambioEstado(
                conexion,
                idAlumno
        );
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE HISTORIAL
    // =====================================================

    public boolean tieneHistorial(
            int idAlumno)
            throws SQLException {

        validarId(
                idAlumno,
                "alumno"
        );

        return historialDAO.tieneHistorial(
                idAlumno
        );
    }


    // =====================================================
    // VALIDAR ALUMNOS ANTES DE COMPARAR
    // =====================================================

    private void validarAlumnos(
            AlumnoDirector alumnoAnterior,
            AlumnoDirector alumnoActualizado) {

        if (alumnoAnterior == null
                || alumnoActualizado == null) {

            throw new IllegalArgumentException(
                    "Se requieren los datos anteriores "
                            + "y actualizados del alumno."
            );
        }

        if (alumnoAnterior.getIdAlumno() == null
                || alumnoActualizado.getIdAlumno() == null) {

            throw new IllegalArgumentException(
                    "Los alumnos deben tener "
                            + "un identificador válido."
            );
        }

        validarId(
                alumnoAnterior.getIdAlumno(),
                "alumno"
        );

        validarId(
                alumnoActualizado.getIdAlumno(),
                "alumno"
        );

        if (!Objects.equals(
                alumnoAnterior.getIdAlumno(),
                alumnoActualizado.getIdAlumno())) {

            throw new IllegalArgumentException(
                    "Los datos anteriores y actualizados "
                            + "deben pertenecer al mismo alumno."
            );
        }
    }


    // =====================================================
    // VALIDAR REGISTRO HISTORICO
    // =====================================================

    private void validarRegistro(
            HistorialAlumnoDirector historial) {

        if (historial == null) {

            throw new IllegalArgumentException(
                    "El registro histórico es obligatorio."
            );
        }

        validarId(
                historial.getIdAlumno(),
                "alumno"
        );

        validarId(
                historial.getIdUsuario(),
                "usuario"
        );

        validarTextoObligatorio(
                historial.getTipoModificacion(),
                MAX_TIPO_MODIFICACION,
                "tipo de modificación"
        );

        validarTextoObligatorio(
                historial.getCampoModificado(),
                MAX_CAMPO_MODIFICADO,
                "campo modificado"
        );

        validarMotivo(
                historial.getMotivo()
        );

        if (!historial.tieneCambio()) {

            throw new IllegalArgumentException(
                    "No se puede registrar un historial "
                            + "sin una modificación real."
            );
        }

        if (historial.esModificacionDatos()) {

            validarCampoDatosPersonales(
                    historial.getCampoModificado()
            );

        } else if (historial.esBajaTemporal()
                || historial.esBajaDefinitiva()
                || historial.esReincorporacion()) {

            if (!historial.esCambioEstado()) {

                throw new IllegalArgumentException(
                        "El movimiento debe corresponder "
                                + "al campo estado."
                );
            }

            validarCambioEstado(
                    historial.getTipoModificacion(),
                    interpretarEstado(
                            historial.getValorAnterior()
                    ),
                    interpretarEstado(
                            historial.getValorNuevo()
                    )
            );

        } else {

            throw new IllegalArgumentException(
                    "El tipo de modificación no es válido "
                            + "para registrar nuevos cambios."
            );
        }
    }


    // =====================================================
    // VALIDAR CAMPO DE DATOS PERSONALES
    // =====================================================

    private void validarCampoDatosPersonales(
            String campoModificado) {

        switch (campoModificado) {

            case HistorialAlumnoDirector.CAMPO_MATRICULA,
                 HistorialAlumnoDirector.CAMPO_NOMBRES,
                 HistorialAlumnoDirector.CAMPO_APELLIDOS,
                 HistorialAlumnoDirector
                         .CAMPO_FECHA_NACIMIENTO -> {

                // Campo permitido.
            }

            default -> throw new IllegalArgumentException(
                    "El campo no corresponde "
                            + "a los datos personales del alumno."
            );
        }
    }


    // =====================================================
    // CONVERTIR FECHA A TEXTO
    // =====================================================

    private String convertirFecha(LocalDate fecha) {

        return fecha == null
                ? null
                : fecha.toString();
    }


    // =====================================================
    // CONVERTIR ESTADO BOOLEAN A TEXTO
    // =====================================================

    private String convertirEstado(boolean estado) {

        return estado ? "1" : "0";
    }


    // =====================================================
    // INTERPRETAR ESTADO ALMACENADO
    // =====================================================

    private boolean interpretarEstado(String valor) {

        if ("1".equals(valor)
                || "true".equalsIgnoreCase(valor)) {

            return true;
        }

        if ("0".equals(valor)
                || "false".equalsIgnoreCase(valor)) {

            return false;
        }

        throw new IllegalArgumentException(
                "El valor del estado no es válido."
        );
    }


    // =====================================================
    // VALIDAR TEXTO OBLIGATORIO
    // =====================================================

    private String validarTextoObligatorio(
            String valor,
            int longitudMaxima,
            String campo) {

        if (valor == null || valor.isBlank()) {

            throw new IllegalArgumentException(
                    "El campo "
                            + campo
                            + " es obligatorio."
            );
        }

        String valorLimpio =
                valor.strip();

        if (valorLimpio.codePointCount(
                0,
                valorLimpio.length()) > longitudMaxima) {

            throw new IllegalArgumentException(
                    "El campo "
                            + campo
                            + " no puede superar "
                            + longitudMaxima
                            + " caracteres."
            );
        }

        return valorLimpio;
    }


    // =====================================================
    // VALIDAR IDENTIFICADORES
    // =====================================================

    private void validarId(
            int id,
            String entidad) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "El ID de "
                            + entidad
                            + " debe ser mayor que cero."
            );
        }
    }


    // =====================================================
    // VALIDAR TRANSACCION
    // =====================================================

    private void validarTransaccion(
            Connection conexion)
            throws SQLException {

        if (conexion == null
                || conexion.isClosed()) {

            throw new SQLException(
                    "Se requiere una conexión válida."
            );
        }

        if (conexion.getAutoCommit()) {

            throw new SQLException(
                    "La operación requiere "
                            + "una transacción activa."
            );
        }
    }
}