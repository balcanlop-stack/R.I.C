package com.ric.ric.service.director;

import com.ric.ric.dao.director.AsignacionDocenteDirectorDAO;
import com.ric.ric.dao.director.ProfesorDirectorDAO;
import com.ric.ric.dao.director.GrupoDirectorDAO;
import com.ric.ric.dao.director.MateriaAsignadaDirectorDAO;

import com.ric.ric.database.ConexionDB;

import com.ric.ric.model.director.AsignacionDocenteDirector;
import com.ric.ric.model.director.ProfesorDirector;
import com.ric.ric.model.director.GrupoDirector;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class AsignacionDocenteDirectorService {

    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private final AsignacionDocenteDirectorDAO asignacionDAO;

    private final ProfesorDirectorDAO profesorDAO;

    private final GrupoDirectorDAO grupoDAO;

    private final MateriaAsignadaDirectorDAO materiaAsignadaDAO;


    // =====================================================
    // CONSTRUCTOR PREDETERMINADO
    // =====================================================

    public AsignacionDocenteDirectorService() {

        this(
                new AsignacionDocenteDirectorDAO(),
                new ProfesorDirectorDAO(),
                new GrupoDirectorDAO(),
                new MateriaAsignadaDirectorDAO()
        );
    }


    // =====================================================
    // CONSTRUCTOR COMPATIBLE CON LA VERSION ANTERIOR
    // =====================================================

    public AsignacionDocenteDirectorService(
            AsignacionDocenteDirectorDAO asignacionDAO,
            ProfesorDirectorDAO profesorDAO,
            GrupoDirectorDAO grupoDAO) {

        this(
                asignacionDAO,
                profesorDAO,
                grupoDAO,
                new MateriaAsignadaDirectorDAO()
        );
    }


    // =====================================================
    // CONSTRUCTOR COMPLETO
    // =====================================================

    public AsignacionDocenteDirectorService(
            AsignacionDocenteDirectorDAO asignacionDAO,
            ProfesorDirectorDAO profesorDAO,
            GrupoDirectorDAO grupoDAO,
            MateriaAsignadaDirectorDAO materiaAsignadaDAO) {

        this.asignacionDAO = Objects.requireNonNull(
                asignacionDAO,
                "El DAO de asignaciones es obligatorio."
        );

        this.profesorDAO = Objects.requireNonNull(
                profesorDAO,
                "El DAO de profesores es obligatorio."
        );

        this.grupoDAO = Objects.requireNonNull(
                grupoDAO,
                "El DAO de grupos es obligatorio."
        );

        this.materiaAsignadaDAO = Objects.requireNonNull(
                materiaAsignadaDAO,
                "El DAO de materias asignadas es obligatorio."
        );
    }


    // =====================================================
    // REGISTRAR ASIGNACION DOCENTE
    // =====================================================

    public AsignacionDocenteDirector registrarAsignacion(
            int idProfesor,
            int idGrupo,
            LocalDate fechaAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        validarId(idProfesor, "profesor");

        validarId(idGrupo, "grupo");

        validarFechas(
                fechaAsignacion,
                fechaFin
        );

        LocalDate hoy = LocalDate.now();

        if (fechaFin != null
                && fechaFin.isBefore(hoy)) {

            throw new IllegalArgumentException(
                    "No se puede registrar una "
                            + "asignación completamente vencida."
            );
        }

        int estadoInicial =
                fechaAsignacion.isAfter(hoy)
                        ? AsignacionDocenteDirector.PROGRAMADA
                        : AsignacionDocenteDirector.ACTIVA;

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                ProfesorDirector profesor =
                        obtenerProfesorBloqueado(
                                conexion,
                                idProfesor
                        );

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                idGrupo
                        );

                validarProfesorActivo(profesor);

                validarGrupoActivo(grupo);

                if (asignacionDAO.existeSolapamiento(
                        conexion,
                        idProfesor,
                        idGrupo,
                        fechaAsignacion,
                        fechaFin)) {

                    throw new IllegalArgumentException(
                            "El profesor ya tiene una "
                                    + "asignación para este grupo "
                                    + "durante las fechas indicadas."
                    );
                }

                AsignacionDocenteDirector asignacion =
                        new AsignacionDocenteDirector(
                                null,
                                idProfesor,
                                idGrupo,
                                fechaAsignacion,
                                fechaFin,
                                estadoInicial
                        );

                AsignacionDocenteDirector registrada =
                        asignacionDAO.guardar(
                                conexion,
                                asignacion
                        );

                conexion.commit();

                return registrada;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(
                        conexion,
                        e
                );

                throw e;
            }
        }
    }


    // =====================================================
    // REGISTRAR ASIGNACION DESDE HOY
    // SIN FECHA DE FINALIZACION
    // =====================================================

    public AsignacionDocenteDirector registrarAsignacion(
            int idProfesor,
            int idGrupo)
            throws SQLException {

        return registrarAsignacion(
                idProfesor,
                idGrupo,
                LocalDate.now(),
                null
        );
    }


    // =====================================================
    // ACTIVAR ASIGNACION PROGRAMADA
    // =====================================================

    public AsignacionDocenteDirector activarAsignacion(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación"
        );

        AsignacionDocenteDirector referencia =
                obtenerAsignacion(idAsignacion);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                ProfesorDirector profesor =
                        obtenerProfesorBloqueado(
                                conexion,
                                referencia.getIdProfesor()
                        );

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                referencia.getIdGrupo()
                        );

                AsignacionDocenteDirector asignacion =
                        obtenerAsignacionBloqueada(
                                conexion,
                                idAsignacion
                        );

                validarIdentidadAsignacion(
                        referencia,
                        asignacion
                );

                validarProfesorActivo(profesor);

                validarGrupoActivo(grupo);

                LocalDate hoy = LocalDate.now();

                if (asignacion.estaActiva()) {

                    if (!asignacion.estaVigente(hoy)) {

                        throw new IllegalArgumentException(
                                "La asignación está activa, "
                                        + "pero no está vigente."
                        );
                    }

                    conexion.commit();

                    return asignacion;
                }

                if (!asignacion.estaProgramada()) {

                    throw new IllegalArgumentException(
                            "Solo se pueden activar "
                                    + "asignaciones programadas."
                    );
                }

                validarFechas(
                        asignacion.getFechaAsignacion(),
                        asignacion.getFechaFin()
                );

                if (asignacion.getFechaAsignacion()
                        .isAfter(hoy)) {

                    throw new IllegalArgumentException(
                            "Todavía no llega la fecha "
                                    + "de inicio de la asignación."
                    );
                }

                if (asignacion.haVencido(hoy)) {

                    throw new IllegalArgumentException(
                            "La asignación programada "
                                    + "ya ha vencido."
                    );
                }

                if (asignacionDAO.existeSolapamiento(
                        conexion,
                        asignacion.getIdProfesor(),
                        asignacion.getIdGrupo(),
                        asignacion.getFechaAsignacion(),
                        asignacion.getFechaFin(),
                        idAsignacion)) {

                    throw new IllegalArgumentException(
                            "Existe otra asignación "
                                    + "con fechas coincidentes."
                    );
                }

                boolean actualizado =
                        asignacionDAO.actualizarEstadoYFechaFin(
                                conexion,
                                idAsignacion,
                                AsignacionDocenteDirector.PROGRAMADA,
                                AsignacionDocenteDirector.ACTIVA,
                                asignacion.getFechaFin()
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo activar "
                                    + "la asignación docente."
                    );
                }

                AsignacionDocenteDirector resultado =
                        obtenerAsignacionActualizada(
                                conexion,
                                idAsignacion
                        );

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(
                        conexion,
                        e
                );

                throw e;
            }
        }
    }


    // =====================================================
    // FINALIZAR ASIGNACION ACTIVA
    // =====================================================

    public AsignacionDocenteDirector finalizarAsignacion(
            int idAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación"
        );

        if (fechaFin == null) {

            throw new IllegalArgumentException(
                    "La fecha de finalización es obligatoria."
            );
        }

        if (fechaFin.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de finalización "
                            + "no puede ser futura."
            );
        }

        AsignacionDocenteDirector referencia =
                obtenerAsignacion(idAsignacion);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                obtenerProfesorBloqueado(
                        conexion,
                        referencia.getIdProfesor()
                );

                obtenerGrupoBloqueado(
                        conexion,
                        referencia.getIdGrupo()
                );

                AsignacionDocenteDirector asignacion =
                        obtenerAsignacionBloqueada(
                                conexion,
                                idAsignacion
                        );

                validarIdentidadAsignacion(
                        referencia,
                        asignacion
                );

                if (asignacion.estaInactiva()) {

                    if (!Objects.equals(
                            asignacion.getFechaFin(),
                            fechaFin)) {

                        throw new IllegalArgumentException(
                                "La asignación ya fue finalizada "
                                        + "con una fecha diferente."
                        );
                    }

                    conexion.commit();

                    return asignacion;
                }

                if (!asignacion.estaActiva()) {

                    throw new IllegalArgumentException(
                            "Solo se pueden finalizar "
                                    + "asignaciones activas."
                    );
                }

                validarFechas(
                        asignacion.getFechaAsignacion(),
                        fechaFin
                );

                if (asignacion.getFechaFin() != null
                        && fechaFin.isAfter(
                        asignacion.getFechaFin())) {

                    throw new IllegalArgumentException(
                            "La finalización no puede "
                                    + "extender la vigencia original."
                    );
                }

                // Consultar las materias mediante
                // su DAO correspondiente.

                if (materiaAsignadaDAO.tieneMateriasPendientes(
                        conexion,
                        idAsignacion)) {

                    throw new IllegalArgumentException(
                            "No se puede finalizar la asignación "
                                    + "porque tiene materias "
                                    + "activas o programadas."
                    );
                }

                validarFechasMateriasHistoricas(
                        conexion,
                        idAsignacion,
                        fechaFin
                );

                boolean actualizado =
                        asignacionDAO.actualizarEstadoYFechaFin(
                                conexion,
                                idAsignacion,
                                AsignacionDocenteDirector.ACTIVA,
                                AsignacionDocenteDirector.INACTIVA,
                                fechaFin
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo finalizar "
                                    + "la asignación docente."
                    );
                }

                AsignacionDocenteDirector resultado =
                        obtenerAsignacionActualizada(
                                conexion,
                                idAsignacion
                        );

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(
                        conexion,
                        e
                );

                throw e;
            }
        }
    }


    // =====================================================
    // FINALIZAR ASIGNACION CON FECHA ACTUAL
    // =====================================================

    public AsignacionDocenteDirector finalizarAsignacion(
            int idAsignacion)
            throws SQLException {

        return finalizarAsignacion(
                idAsignacion,
                LocalDate.now()
        );
    }


    // =====================================================
    // CANCELAR ASIGNACION PROGRAMADA
    // =====================================================

    public AsignacionDocenteDirector cancelarAsignacion(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación"
        );

        AsignacionDocenteDirector referencia =
                obtenerAsignacion(idAsignacion);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                obtenerProfesorBloqueado(
                        conexion,
                        referencia.getIdProfesor()
                );

                obtenerGrupoBloqueado(
                        conexion,
                        referencia.getIdGrupo()
                );

                AsignacionDocenteDirector asignacion =
                        obtenerAsignacionBloqueada(
                                conexion,
                                idAsignacion
                        );

                validarIdentidadAsignacion(
                        referencia,
                        asignacion
                );

                if (asignacion.estaCancelada()) {

                    conexion.commit();

                    return asignacion;
                }

                if (!asignacion.estaProgramada()) {

                    throw new IllegalArgumentException(
                            "Solo se pueden cancelar "
                                    + "asignaciones programadas."
                    );
                }

                // Consultar materias pendientes
                // dentro de la misma transaccion.

                if (materiaAsignadaDAO.tieneMateriasPendientes(
                        conexion,
                        idAsignacion)) {

                    throw new IllegalArgumentException(
                            "No se puede cancelar la asignación "
                                    + "porque tiene materias "
                                    + "activas o programadas."
                    );
                }

                validarCancelacionSinMateriasHistoricas(
                        conexion,
                        idAsignacion
                );

                boolean actualizado =
                        asignacionDAO.actualizarEstadoYFechaFin(
                                conexion,
                                idAsignacion,
                                AsignacionDocenteDirector.PROGRAMADA,
                                AsignacionDocenteDirector.CANCELADA,
                                asignacion.getFechaFin()
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo cancelar "
                                    + "la asignación docente."
                    );
                }

                AsignacionDocenteDirector resultado =
                        obtenerAsignacionActualizada(
                                conexion,
                                idAsignacion
                        );

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(
                        conexion,
                        e
                );

                throw e;
            }
        }
    }


    // =====================================================
    // BUSCAR ASIGNACION POR ID
    // =====================================================

    public Optional<AsignacionDocenteDirector> buscarPorId(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación"
        );

        return asignacionDAO.buscarPorId(
                idAsignacion
        );
    }


    // =====================================================
    // LISTAR TODAS LAS ASIGNACIONES
    // =====================================================

    public List<AsignacionDocenteDirector> listarAsignaciones()
            throws SQLException {

        return asignacionDAO.listarTodos();
    }


    // =====================================================
    // LISTAR ASIGNACIONES POR PROFESOR
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesPorProfesor(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        return asignacionDAO.listarPorProfesor(
                idProfesor
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES POR GRUPO
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesPorGrupo(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        return asignacionDAO.listarPorGrupo(
                idGrupo
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES POR ESTADO
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesPorEstado(
            int estado)
            throws SQLException {

        if (!AsignacionDocenteDirector.esEstadoValido(
                estado)) {

            throw new IllegalArgumentException(
                    "El estado de la asignación no es válido."
            );
        }

        return asignacionDAO.listarPorEstado(
                estado
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES PROGRAMADAS
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesProgramadas()
            throws SQLException {

        return listarAsignacionesPorEstado(
                AsignacionDocenteDirector.PROGRAMADA
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES ACTIVAS
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesActivas()
            throws SQLException {

        return listarAsignacionesPorEstado(
                AsignacionDocenteDirector.ACTIVA
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES INACTIVAS
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesInactivas()
            throws SQLException {

        return listarAsignacionesPorEstado(
                AsignacionDocenteDirector.INACTIVA
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES CANCELADAS
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesCanceladas()
            throws SQLException {

        return listarAsignacionesPorEstado(
                AsignacionDocenteDirector.CANCELADA
        );
    }


    // =====================================================
    // LISTAR ASIGNACIONES VIGENTES
    // =====================================================

    public List<AsignacionDocenteDirector>
    listarAsignacionesVigentes()
            throws SQLException {

        return asignacionDAO.listarVigentes();
    }

    public List<AsignacionDocenteDirector>
    listarAsignacionesVigentes(
            LocalDate fechaReferencia)
            throws SQLException {

        if (fechaReferencia == null) {

            throw new IllegalArgumentException(
                    "La fecha de referencia es obligatoria."
            );
        }

        return asignacionDAO.listarVigentes(
                fechaReferencia
        );
    }


    // =====================================================
    // OBTENER ASIGNACION VIGENTE
    // =====================================================

    public AsignacionDocenteDirector obtenerAsignacionVigente(
            int idAsignacion)
            throws SQLException {

        AsignacionDocenteDirector asignacion =
                obtenerAsignacion(idAsignacion);

        if (!asignacion.estaVigente()) {

            throw new IllegalArgumentException(
                    "La asignación docente no está vigente."
            );
        }

        return asignacion;
    }


    // =====================================================
    // CONSULTAR SI TIENE MATERIAS PENDIENTES
    //
    // Metodo disponible para los futuros Controllers.
    // No sustituye la validacion transaccional.
    // =====================================================

    public boolean tieneMateriasPendientes(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación"
        );

        return materiaAsignadaDAO.tieneMateriasPendientes(
                idAsignacion
        );
    }


    // =====================================================
    // OBTENER PROFESOR BLOQUEADO
    // =====================================================

    private ProfesorDirector obtenerProfesorBloqueado(
            Connection conexion,
            int idProfesor)
            throws SQLException {

        return profesorDAO.buscarPorIdParaActualizar(
                conexion,
                idProfesor
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe un profesor con el ID: "
                                + idProfesor
                )
        );
    }


    // =====================================================
    // OBTENER GRUPO BLOQUEADO
    // =====================================================

    private GrupoDirector obtenerGrupoBloqueado(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        return grupoDAO.buscarPorIdParaActualizar(
                conexion,
                idGrupo
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe un grupo con el ID: "
                                + idGrupo
                )
        );
    }


    // =====================================================
    // OBTENER ASIGNACION
    // =====================================================

    private AsignacionDocenteDirector obtenerAsignacion(
            int idAsignacion)
            throws SQLException {

        return buscarPorId(
                idAsignacion
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe una asignación con el ID: "
                                + idAsignacion
                )
        );
    }


    // =====================================================
    // OBTENER ASIGNACION BLOQUEADA
    // =====================================================

    private AsignacionDocenteDirector
    obtenerAsignacionBloqueada(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        return asignacionDAO.buscarPorIdParaActualizar(
                conexion,
                idAsignacion
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe la asignación docente."
                )
        );
    }


    // =====================================================
    // OBTENER ASIGNACION ACTUALIZADA
    // =====================================================

    private AsignacionDocenteDirector
    obtenerAsignacionActualizada(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        return asignacionDAO.buscarPorId(
                conexion,
                idAsignacion
        ).orElseThrow(
                () -> new SQLException(
                        "No se pudo recuperar "
                                + "la asignación actualizada."
                )
        );
    }


    // =====================================================
    // VALIDAR IDENTIDAD DE LA ASIGNACION
    // =====================================================

    private void validarIdentidadAsignacion(
            AsignacionDocenteDirector referencia,
            AsignacionDocenteDirector actual)
            throws SQLException {

        if (!Objects.equals(
                referencia.getIdAsignacion(),
                actual.getIdAsignacion())

                || referencia.getIdProfesor()
                != actual.getIdProfesor()

                || referencia.getIdGrupo()
                != actual.getIdGrupo()) {

            throw new SQLException(
                    "La relación de profesor y grupo "
                            + "cambió durante la operación."
            );
        }
    }


    // =====================================================
    // VALIDAR PROFESOR ACTIVO
    // =====================================================

    private void validarProfesorActivo(
            ProfesorDirector profesor) {

        if (profesor.estaInactivo()) {

            throw new IllegalArgumentException(
                    "El profesor "
                            + profesor.getNombre()
                            + " se encuentra inactivo."
            );
        }
    }


    // =====================================================
    // VALIDAR GRUPO ACTIVO
    // =====================================================

    private void validarGrupoActivo(
            GrupoDirector grupo) {

        if (grupo.estaInactivo()) {

            throw new IllegalArgumentException(
                    "El grupo "
                            + grupo.getNombreCompleto()
                            + " se encuentra inactivo."
            );
        }
    }


    // =====================================================
    // VALIDAR FECHAS
    // =====================================================

    private void validarFechas(
            LocalDate fechaAsignacion,
            LocalDate fechaFin) {

        if (fechaAsignacion == null) {

            throw new IllegalArgumentException(
                    "La fecha de asignación es obligatoria."
            );
        }

        if (fechaFin != null
                && fechaFin.isBefore(fechaAsignacion)) {

            throw new IllegalArgumentException(
                    "La fecha de finalización no puede "
                            + "ser anterior a la asignación."
            );
        }
    }


    // =====================================================
    // PROTEGER INTERVALOS HISTORICOS DE MATERIAS
    //
    // La consulta SQL pertenece al DAO de materias.
    // =====================================================

    private void validarFechasMateriasHistoricas(
            Connection conexion,
            int idAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        if (materiaAsignadaDAO
                .existenMateriasHistoricasFueraDeFecha(
                        conexion,
                        idAsignacion,
                        fechaFin)) {

            throw new IllegalArgumentException(
                    "La fecha de finalización entra "
                            + "en conflicto con el historial "
                            + "de las materias asignadas."
            );
        }
    }


    // =====================================================
    // PROTEGER HISTORIAL AL CANCELAR
    //
    // La consulta SQL pertenece al DAO de materias.
    // =====================================================

    private void validarCancelacionSinMateriasHistoricas(
            Connection conexion,
            int idAsignacion)
            throws SQLException {

        if (materiaAsignadaDAO.tieneMateriasHistoricas(
                conexion,
                idAsignacion)) {

            throw new IllegalArgumentException(
                    "No se puede cancelar una asignación "
                            + "que contiene materias históricas."
            );
        }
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
    // REVERTIR TRANSACCION
    // =====================================================

    private void revertirTransaccion(
            Connection conexion,
            Exception excepcionOriginal) {

        try {

            conexion.rollback();

        } catch (SQLException errorRollback) {

            excepcionOriginal.addSuppressed(
                    errorRollback
            );
        }
    }
}