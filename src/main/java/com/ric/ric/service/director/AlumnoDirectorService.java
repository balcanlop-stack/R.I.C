package com.ric.ric.service.director;

import com.ric.ric.dao.director.AlumnoDirectorDAO;
import com.ric.ric.database.ConexionDB;

import com.ric.ric.model.director.AlumnoDirector;
import com.ric.ric.model.director.HistorialAlumnoDirector;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.LocalDate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class AlumnoDirectorService {

    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private final AlumnoDirectorDAO alumnoDAO;

    private final HistorialAlumnoDirectorService historialService;


    // =====================================================
    // LIMITES ESTABLECIDOS EN LA BASE DE DATOS
    // =====================================================

    private static final int MAX_MATRICULA = 30;

    private static final int MAX_NOMBRES = 100;

    private static final int MAX_APELLIDOS = 100;


    // =====================================================
    // ESTADOS INFORMATIVOS
    //
    // No representan nuevas columnas ni valores SQL.
    // =====================================================

    public static final String SIN_BAJA =
            "SIN_BAJA";

    public static final String INACTIVO_SIN_HISTORIAL =
            "INACTIVO_SIN_HISTORIAL";

    public static final String ESTADO_INCONSISTENTE =
            "ESTADO_INCONSISTENTE";


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public AlumnoDirectorService() {

        this(
                new AlumnoDirectorDAO(),
                new HistorialAlumnoDirectorService()
        );
    }

    public AlumnoDirectorService(
            AlumnoDirectorDAO alumnoDAO) {

        this(
                alumnoDAO,
                new HistorialAlumnoDirectorService()
        );
    }

    public AlumnoDirectorService(
            AlumnoDirectorDAO alumnoDAO,
            HistorialAlumnoDirectorService historialService) {

        if (alumnoDAO == null) {

            throw new IllegalArgumentException(
                    "El DAO de alumnos no puede ser nulo."
            );
        }

        if (historialService == null) {

            throw new IllegalArgumentException(
                    "El Service de historial no puede ser nulo."
            );
        }

        this.alumnoDAO = alumnoDAO;

        this.historialService = historialService;
    }


    // =====================================================
    // REGISTRAR ALUMNO
    // =====================================================

    public AlumnoDirector registrarAlumno(
            AlumnoDirector alumno)
            throws SQLException {

        validarAlumno(alumno);

        normalizarDatosAlumno(alumno);

        Optional<AlumnoDirector> existente =
                alumnoDAO.buscarPorMatricula(
                        alumno.getMatricula()
                );

        if (existente.isPresent()) {

            throw new IllegalArgumentException(
                    "Ya existe un alumno registrado "
                            + "con esa matrícula."
            );
        }

        alumno.setEstado(
                AlumnoDirector.ACTIVO
        );

        return alumnoDAO.guardar(alumno);
    }


    // =====================================================
    // BUSCAR ALUMNO POR ID
    // =====================================================

    public Optional<AlumnoDirector> buscarPorId(
            int id)
            throws SQLException {

        validarIdAlumno(id);

        return alumnoDAO.buscarPorId(id);
    }


    // =====================================================
    // BUSCAR ALUMNO POR MATRICULA
    // =====================================================

    public Optional<AlumnoDirector> buscarPorMatricula(
            String matricula)
            throws SQLException {

        if (matricula == null || matricula.isBlank()) {

            throw new IllegalArgumentException(
                    "La matrícula es obligatoria."
            );
        }

        matricula = matricula.trim();

        if (matricula.length() > MAX_MATRICULA) {

            throw new IllegalArgumentException(
                    "La matrícula no puede superar "
                            + "los 30 caracteres."
            );
        }

        return alumnoDAO.buscarPorMatricula(
                matricula
        );
    }


    // =====================================================
    // LISTAR TODOS LOS ALUMNOS
    // =====================================================

    public List<AlumnoDirector> listarAlumnos()
            throws SQLException {

        return alumnoDAO.listarTodos();
    }


    // =====================================================
    // LISTAR ALUMNOS POR ESTADO
    // =====================================================

    public List<AlumnoDirector> listarAlumnosPorEstado(
            boolean estado)
            throws SQLException {

        return alumnoDAO.listarPorEstado(
                estado
        );
    }


    // =====================================================
    // LISTAR ALUMNOS ACTIVOS
    // =====================================================

    public List<AlumnoDirector> listarAlumnosActivos()
            throws SQLException {

        return listarAlumnosPorEstado(
                AlumnoDirector.ACTIVO
        );
    }


    // =====================================================
    // LISTAR ALUMNOS INACTIVOS
    // =====================================================

    public List<AlumnoDirector> listarAlumnosInactivos()
            throws SQLException {

        return listarAlumnosPorEstado(
                AlumnoDirector.INACTIVO
        );
    }


    // =====================================================
    // MODIFICAR DATOS PERSONALES
    //
    // La actualizacion y el historial se guardan
    // dentro de una misma transaccion.
    // =====================================================

    public AlumnoDirector modificarDatosPersonales(
            int idAlumno,
            String matricula,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            int idUsuario,
            String motivo)
            throws SQLException {

        validarIdAlumno(idAlumno);

        validarIdUsuario(idUsuario);

        String motivoValidado =
                historialService.validarMotivo(
                        motivo
                );

        AlumnoDirector nuevosDatos =
                new AlumnoDirector();

        nuevosDatos.setIdAlumno(idAlumno);

        nuevosDatos.setMatricula(matricula);

        nuevosDatos.setNombres(nombres);

        nuevosDatos.setApellidos(apellidos);

        nuevosDatos.setFechaNacimiento(
                fechaNacimiento
        );

        validarAlumno(nuevosDatos);

        normalizarDatosAlumno(nuevosDatos);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                historialService.validarDirectorResponsable(
                        conexion,
                        idUsuario
                );

                AlumnoDirector alumnoAnterior =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                nuevosDatos.setEstado(
                        alumnoAnterior.getEstado()
                );

                nuevosDatos.setFechaRegistro(
                        alumnoAnterior.getFechaRegistro()
                );

                // Comprobar cambios reales.

                if (!existenCambiosDatosPersonales(
                        alumnoAnterior,
                        nuevosDatos)) {

                    conexion.commit();

                    return alumnoAnterior;
                }

                // Comprobar matricula duplicada.

                if (!Objects.equals(
                        alumnoAnterior.getMatricula(),
                        nuevosDatos.getMatricula())) {

                    boolean matriculaDuplicada =
                            alumnoDAO.existeMatriculaDuplicada(
                                    conexion,
                                    nuevosDatos.getMatricula(),
                                    idAlumno
                            );

                    if (matriculaDuplicada) {

                        throw new IllegalArgumentException(
                                "Ya existe otro alumno "
                                        + "registrado con esa matrícula."
                        );
                    }
                }

                // Actualizar datos personales.

                boolean actualizado =
                        alumnoDAO.modificarDatosPersonales(
                                conexion,
                                idAlumno,
                                nuevosDatos.getMatricula(),
                                nuevosDatos.getNombres(),
                                nuevosDatos.getApellidos(),
                                nuevosDatos.getFechaNacimiento()
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudieron modificar "
                                    + "los datos del alumno."
                    );
                }

                AlumnoDirector alumnoActualizado =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                // Registrar historial.

                List<HistorialAlumnoDirector>
                        cambiosRegistrados =
                        historialService.registrarCambiosDatos(
                                conexion,
                                alumnoAnterior,
                                alumnoActualizado,
                                idUsuario,
                                motivoValidado
                        );

                if (cambiosRegistrados.isEmpty()) {

                    throw new SQLException(
                            "No se pudo generar el historial "
                                    + "de las modificaciones."
                    );
                }

                conexion.commit();

                return alumnoActualizado;

            } catch (SQLException | RuntimeException error) {

                revertirTransaccion(
                        conexion,
                        error
                );

                throw error;
            }
        }
    }


    // =====================================================
    // DAR BAJA TEMPORAL
    //
    // Permite una futura reincorporacion.
    // Cierra automaticamente las inscripciones activas.
    // =====================================================

    public AlumnoDirector darBajaTemporal(
            int idAlumno,
            int idUsuario,
            String motivo)
            throws SQLException {

        return procesarBaja(
                idAlumno,
                idUsuario,
                HistorialAlumnoDirector.BAJA_TEMPORAL,
                motivo
        );
    }


    // =====================================================
    // DAR BAJA DEFINITIVA
    //
    // No permite reincorporacion ordinaria.
    // Cierra automaticamente las inscripciones activas.
    // =====================================================

    public AlumnoDirector darBajaDefinitiva(
            int idAlumno,
            int idUsuario,
            String motivo)
            throws SQLException {

        return procesarBaja(
                idAlumno,
                idUsuario,
                HistorialAlumnoDirector.BAJA_DEFINITIVA,
                motivo
        );
    }


    // =====================================================
    // PROCESAR BAJA DEL ALUMNO
    //
    // Centraliza las bajas temporales y definitivas.
    //
    // Todas las operaciones utilizan la misma conexion.
    // =====================================================

    private AlumnoDirector procesarBaja(
            int idAlumno,
            int idUsuario,
            String tipoBaja,
            String motivo)
            throws SQLException {

        validarIdAlumno(idAlumno);

        validarIdUsuario(idUsuario);

        validarTipoBaja(tipoBaja);

        String motivoValidado =
                historialService.validarMotivo(
                        motivo
                );

        LocalDate fechaBaja =
                LocalDate.now();

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Validar al Director responsable.

                historialService.validarDirectorResponsable(
                        conexion,
                        idUsuario
                );

                // Bloquear al alumno.

                AlumnoDirector alumnoAnterior =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                // Solo los alumnos activos pueden
                // recibir una nueva baja.

                if (alumnoAnterior.estaInactivo()) {

                    throw new IllegalArgumentException(
                            "El alumno ya se encuentra inactivo."
                    );
                }

                // Verificar coherencia del historial.

                String tipoActual =
                        determinarTipoBaja(
                                alumnoAnterior,
                                historialService
                                        .buscarUltimoCambioEstado(
                                                conexion,
                                                idAlumno
                                        )
                        );

                if (!SIN_BAJA.equals(tipoActual)) {

                    throw new IllegalStateException(
                            "El estado del alumno no coincide "
                                    + "con su historial. "
                                    + "Se requiere una revisión."
                    );
                }


                // =========================================
                // CERRAR INSCRIPCIONES ACTIVAS
                // =========================================

                alumnoDAO.cerrarInscripcionesActivas(
                        conexion,
                        idAlumno,
                        fechaBaja
                );

                if (alumnoDAO.tieneInscripcionesActivas(
                        conexion,
                        idAlumno)) {

                    throw new SQLException(
                            "No se puede completar la baja "
                                    + "porque todavía existen "
                                    + "inscripciones activas."
                    );
                }


                // =========================================
                // CAMBIAR ESTADO DEL ALUMNO
                // =========================================

                boolean estadoActualizado =
                        alumnoDAO.cambiarEstado(
                                conexion,
                                idAlumno,
                                AlumnoDirector.ACTIVO,
                                AlumnoDirector.INACTIVO
                        );

                if (!estadoActualizado) {

                    throw new SQLException(
                            "No se pudo cambiar "
                                    + "el estado del alumno."
                    );
                }


                // =========================================
                // REGISTRAR HISTORIAL DE BAJA
                // =========================================

                historialService.registrarCambioEstado(
                        conexion,
                        idAlumno,
                        idUsuario,
                        tipoBaja,
                        AlumnoDirector.ACTIVO,
                        AlumnoDirector.INACTIVO,
                        motivoValidado
                );


                // =========================================
                // RECUPERAR ALUMNO ACTUALIZADO
                // =========================================

                AlumnoDirector alumnoActualizado =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                if (!alumnoActualizado.estaInactivo()) {

                    throw new SQLException(
                            "No se pudo verificar "
                                    + "el nuevo estado del alumno."
                    );
                }

                conexion.commit();

                return alumnoActualizado;

            } catch (SQLException | RuntimeException error) {

                revertirTransaccion(
                        conexion,
                        error
                );

                throw error;
            }
        }
    }


    // =====================================================
    // REINCORPORAR ALUMNO
    //
    // Solo permite reincorporar alumnos cuya ultima
    // modificacion de estado fue una baja temporal.
    //
    // No restaura inscripciones anteriores.
    // =====================================================

    public AlumnoDirector reincorporarAlumno(
            int idAlumno,
            int idUsuario,
            String motivo)
            throws SQLException {

        validarIdAlumno(idAlumno);

        validarIdUsuario(idUsuario);

        String motivoValidado =
                historialService.validarMotivo(
                        motivo
                );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Validar Director responsable.

                historialService.validarDirectorResponsable(
                        conexion,
                        idUsuario
                );

                // Recuperar y bloquear alumno.

                AlumnoDirector alumnoAnterior =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                // Recuperar ultimo movimiento historico.

                Optional<HistorialAlumnoDirector>
                        ultimoMovimiento =
                        historialService.buscarUltimoCambioEstado(
                                conexion,
                                idAlumno
                        );

                // Validar reglas de reincorporacion.

                validarReincorporacion(
                        alumnoAnterior,
                        ultimoMovimiento
                );

                // Una baja correcta debe haber cerrado
                // todas las inscripciones anteriores.

                if (alumnoDAO.tieneInscripcionesActivas(
                        conexion,
                        idAlumno)) {

                    throw new IllegalStateException(
                            "El alumno inactivo todavía tiene "
                                    + "inscripciones activas. "
                                    + "Se requiere revisar su situación."
                    );
                }


                // =========================================
                // REACTIVAR ALUMNO
                // =========================================

                boolean estadoActualizado =
                        alumnoDAO.cambiarEstado(
                                conexion,
                                idAlumno,
                                AlumnoDirector.INACTIVO,
                                AlumnoDirector.ACTIVO
                        );

                if (!estadoActualizado) {

                    throw new SQLException(
                            "No se pudo reincorporar al alumno."
                    );
                }


                // =========================================
                // REGISTRAR HISTORIAL
                // =========================================

                historialService.registrarCambioEstado(
                        conexion,
                        idAlumno,
                        idUsuario,
                        HistorialAlumnoDirector.REINCORPORACION,
                        AlumnoDirector.INACTIVO,
                        AlumnoDirector.ACTIVO,
                        motivoValidado
                );


                // =========================================
                // RECUPERAR ALUMNO ACTUALIZADO
                // =========================================

                AlumnoDirector alumnoActualizado =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                if (!alumnoActualizado.estaActivo()) {

                    throw new SQLException(
                            "No se pudo verificar "
                                    + "la reincorporación del alumno."
                    );
                }

                conexion.commit();

                return alumnoActualizado;

            } catch (SQLException | RuntimeException error) {

                revertirTransaccion(
                        conexion,
                        error
                );

                throw error;
            }
        }
    }


    // =====================================================
    // OBTENER TIPO DE BAJA
    //
    // Consulta informativa para el futuro Controller.
    // No modifica la base de datos.
    // =====================================================

    public String obtenerTipoBaja(
            int idAlumno)
            throws SQLException {

        validarIdAlumno(idAlumno);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                AlumnoDirector alumno =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                Optional<HistorialAlumnoDirector>
                        ultimoMovimiento =
                        historialService.buscarUltimoCambioEstado(
                                conexion,
                                idAlumno
                        );

                String tipoBaja =
                        determinarTipoBaja(
                                alumno,
                                ultimoMovimiento
                        );

                conexion.commit();

                return tipoBaja;

            } catch (SQLException | RuntimeException error) {

                revertirTransaccion(
                        conexion,
                        error
                );

                throw error;
            }
        }
    }


    // =====================================================
    // DETERMINAR TIPO DE BAJA
    //
    // Combina el estado booleano del alumno
    // con su ultimo movimiento historico.
    // =====================================================

    private String determinarTipoBaja(
            AlumnoDirector alumno,
            Optional<HistorialAlumnoDirector>
                    ultimoMovimiento) {

        // Alumno sin movimientos historicos de estado.

        if (ultimoMovimiento.isEmpty()) {

            return alumno.estaActivo()
                    ? SIN_BAJA
                    : INACTIVO_SIN_HISTORIAL;
        }

        HistorialAlumnoDirector movimiento =
                ultimoMovimiento.get();

        if (!movimiento.esCambioEstado()) {

            return ESTADO_INCONSISTENTE;
        }

        // Alumno activo.

        if (alumno.estaActivo()) {

            if (movimiento.esReincorporacion()
                    && esValorInactivo(
                    movimiento.getValorAnterior()
            )
                    && esValorActivo(
                    movimiento.getValorNuevo()
            )) {

                return SIN_BAJA;
            }

            return ESTADO_INCONSISTENTE;
        }

        // Alumno inactivo.
        // Verificar que el movimiento corresponda
        // a una transicion de activo a inactivo.

        if (!esValorActivo(
                movimiento.getValorAnterior()
        ) || !esValorInactivo(
                movimiento.getValorNuevo()
        )) {

            return ESTADO_INCONSISTENTE;
        }

        if (movimiento.esBajaTemporal()) {

            return HistorialAlumnoDirector.BAJA_TEMPORAL;
        }

        if (movimiento.esBajaDefinitiva()) {

            return HistorialAlumnoDirector.BAJA_DEFINITIVA;
        }

        return ESTADO_INCONSISTENTE;
    }


    // =====================================================
    // COMPROBAR SI PUEDE REINCORPORARSE
    //
    // Consulta informativa.
    // La operacion real vuelve a validar todo.
    // =====================================================

    public boolean puedeReincorporarse(
            int idAlumno)
            throws SQLException {

        validarIdAlumno(idAlumno);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                AlumnoDirector alumno =
                        obtenerAlumnoBloqueado(
                                conexion,
                                idAlumno
                        );

                Optional<HistorialAlumnoDirector>
                        ultimoMovimiento =
                        historialService.buscarUltimoCambioEstado(
                                conexion,
                                idAlumno
                        );

                String tipoBaja =
                        determinarTipoBaja(
                                alumno,
                                ultimoMovimiento
                        );

                boolean permitido =
                        HistorialAlumnoDirector.BAJA_TEMPORAL
                                .equals(tipoBaja)
                                && !alumnoDAO
                                .tieneInscripcionesActivas(
                                        conexion,
                                        idAlumno
                                );

                conexion.commit();

                return permitido;

            } catch (SQLException | RuntimeException error) {

                revertirTransaccion(
                        conexion,
                        error
                );

                throw error;
            }
        }
    }


    // =====================================================
    // VALIDAR REINCORPORACION
    // =====================================================

    private void validarReincorporacion(
            AlumnoDirector alumno,
            Optional<HistorialAlumnoDirector>
                    ultimoMovimiento) {

        if (alumno.estaActivo()) {

            throw new IllegalArgumentException(
                    "El alumno ya se encuentra activo."
            );
        }

        String tipoBaja =
                determinarTipoBaja(
                        alumno,
                        ultimoMovimiento
                );

        switch (tipoBaja) {

            case HistorialAlumnoDirector.BAJA_TEMPORAL -> {

                // Reincorporacion permitida.
            }

            case HistorialAlumnoDirector.BAJA_DEFINITIVA ->

                    throw new IllegalArgumentException(
                            "No se permite reincorporar "
                                    + "a un alumno con baja definitiva."
                    );

            case INACTIVO_SIN_HISTORIAL ->

                    throw new IllegalStateException(
                            "El alumno se encuentra inactivo, "
                                    + "pero no tiene un historial "
                                    + "de baja registrado. "
                                    + "Se requiere revisar su situación."
                    );

            default ->

                    throw new IllegalStateException(
                            "El estado del alumno no coincide "
                                    + "con su historial. "
                                    + "No se permite la reincorporación."
                    );
        }
    }


    // =====================================================
    // VALIDAR TIPO DE BAJA
    // =====================================================

    private void validarTipoBaja(
            String tipoBaja) {

        if (!HistorialAlumnoDirector.BAJA_TEMPORAL
                .equals(tipoBaja)

                && !HistorialAlumnoDirector.BAJA_DEFINITIVA
                .equals(tipoBaja)) {

            throw new IllegalArgumentException(
                    "El tipo de baja no es válido."
            );
        }
    }


    // =====================================================
    // INTERPRETAR VALORES HISTORICOS DE ESTADO
    // =====================================================

    private boolean esValorActivo(
            String valor) {

        return "1".equals(valor)
                || "true".equalsIgnoreCase(valor);
    }

    private boolean esValorInactivo(
            String valor) {

        return "0".equals(valor)
                || "false".equalsIgnoreCase(valor);
    }


    // =====================================================
    // COMPROBAR INSCRIPCIONES ACTIVAS
    // =====================================================

    public boolean tieneInscripcionesActivas(
            int idAlumno)
            throws SQLException {

        validarIdAlumno(idAlumno);

        return alumnoDAO.tieneInscripcionesActivas(
                idAlumno
        );
    }


    // =====================================================
    // OBTENER ALUMNO BLOQUEADO
    // =====================================================

    private AlumnoDirector obtenerAlumnoBloqueado(
            Connection conexion,
            int idAlumno)
            throws SQLException {

        return alumnoDAO.buscarPorIdParaActualizar(
                conexion,
                idAlumno
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe un alumno "
                                + "con el ID "
                                + idAlumno
                                + "."
                )
        );
    }


    // =====================================================
    // COMPROBAR CAMBIOS EN DATOS PERSONALES
    // =====================================================

    private boolean existenCambiosDatosPersonales(
            AlumnoDirector alumnoAnterior,
            AlumnoDirector nuevosDatos) {

        return !Objects.equals(
                alumnoAnterior.getMatricula(),
                nuevosDatos.getMatricula()
        )

                || !Objects.equals(
                alumnoAnterior.getNombres(),
                nuevosDatos.getNombres()
        )

                || !Objects.equals(
                alumnoAnterior.getApellidos(),
                nuevosDatos.getApellidos()
        )

                || !Objects.equals(
                alumnoAnterior.getFechaNacimiento(),
                nuevosDatos.getFechaNacimiento()
        );
    }


    // =====================================================
    // NORMALIZAR DATOS PERSONALES
    // =====================================================

    private void normalizarDatosAlumno(
            AlumnoDirector alumno) {

        alumno.setMatricula(
                alumno.getMatricula().trim()
        );

        alumno.setNombres(
                alumno.getNombres().trim()
        );

        alumno.setApellidos(
                alumno.getApellidos().trim()
        );
    }


    // =====================================================
    // REVERTIR TRANSACCION
    // =====================================================

    private void revertirTransaccion(
            Connection conexion,
            Exception errorOriginal) {

        try {

            conexion.rollback();

        } catch (SQLException errorRollback) {

            errorOriginal.addSuppressed(
                    errorRollback
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIFICADOR DEL ALUMNO
    // =====================================================

    private void validarIdAlumno(
            int idAlumno) {

        if (idAlumno <= 0) {

            throw new IllegalArgumentException(
                    "El ID del alumno debe ser "
                            + "mayor que cero."
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIFICADOR DEL USUARIO
    // =====================================================

    private void validarIdUsuario(
            int idUsuario) {

        if (idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "El ID del usuario responsable "
                            + "debe ser mayor que cero."
            );
        }
    }


    // =====================================================
    // VALIDAR INFORMACION DEL ALUMNO
    // =====================================================

    private void validarAlumno(
            AlumnoDirector alumno) {

        if (alumno == null) {

            throw new IllegalArgumentException(
                    "Los datos del alumno "
                            + "no pueden estar vacíos."
            );
        }

        // Validar matricula.

        if (alumno.getMatricula() == null
                || alumno.getMatricula().isBlank()) {

            throw new IllegalArgumentException(
                    "La matrícula es obligatoria."
            );
        }

        if (alumno.getMatricula().trim().length()
                > MAX_MATRICULA) {

            throw new IllegalArgumentException(
                    "La matrícula no puede superar "
                            + "los 30 caracteres."
            );
        }

        // Validar nombres.

        if (alumno.getNombres() == null
                || alumno.getNombres().isBlank()) {

            throw new IllegalArgumentException(
                    "Los nombres del alumno "
                            + "son obligatorios."
            );
        }

        if (alumno.getNombres().trim().length()
                > MAX_NOMBRES) {

            throw new IllegalArgumentException(
                    "Los nombres no pueden superar "
                            + "los 100 caracteres."
            );
        }

        // Validar apellidos.

        if (alumno.getApellidos() == null
                || alumno.getApellidos().isBlank()) {

            throw new IllegalArgumentException(
                    "Los apellidos del alumno "
                            + "son obligatorios."
            );
        }

        if (alumno.getApellidos().trim().length()
                > MAX_APELLIDOS) {

            throw new IllegalArgumentException(
                    "Los apellidos no pueden superar "
                            + "los 100 caracteres."
            );
        }

        // Validar fecha de nacimiento.

        if (alumno.getFechaNacimiento() != null
                && alumno.getFechaNacimiento()
                .isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de nacimiento "
                            + "no puede ser futura."
            );
        }
    }
}