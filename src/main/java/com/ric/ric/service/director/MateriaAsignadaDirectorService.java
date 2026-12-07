package com.ric.ric.service.director;

import com.ric.ric.dao.director.AsignacionDocenteDirectorDAO;
import com.ric.ric.dao.director.GrupoDirectorDAO;
import com.ric.ric.dao.director.MateriaAsignadaDirectorDAO;
import com.ric.ric.dao.director.MateriaDirectorDAO;
import com.ric.ric.dao.director.ProfesorDirectorDAO;

import com.ric.ric.database.ConexionDB;

import com.ric.ric.model.director.AsignacionDocenteDirector;
import com.ric.ric.model.director.GrupoDirector;
import com.ric.ric.model.director.MateriaAsignadaDirector;
import com.ric.ric.model.director.MateriaDirector;
import com.ric.ric.model.director.ProfesorDirector;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.LocalDate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MateriaAsignadaDirectorService {

    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private final MateriaAsignadaDirectorDAO materiaAsignadaDAO;

    private final AsignacionDocenteDirectorDAO asignacionDAO;

    private final MateriaDirectorDAO materiaDAO;

    private final ProfesorDirectorDAO profesorDAO;

    private final GrupoDirectorDAO grupoDAO;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public MateriaAsignadaDirectorService() {

        this(
                new MateriaAsignadaDirectorDAO(),
                new AsignacionDocenteDirectorDAO(),
                new MateriaDirectorDAO(),
                new ProfesorDirectorDAO(),
                new GrupoDirectorDAO()
        );
    }

    public MateriaAsignadaDirectorService(
            MateriaAsignadaDirectorDAO materiaAsignadaDAO,
            AsignacionDocenteDirectorDAO asignacionDAO,
            MateriaDirectorDAO materiaDAO,
            ProfesorDirectorDAO profesorDAO,
            GrupoDirectorDAO grupoDAO) {

        this.materiaAsignadaDAO =
                Objects.requireNonNull(materiaAsignadaDAO);

        this.asignacionDAO =
                Objects.requireNonNull(asignacionDAO);

        this.materiaDAO =
                Objects.requireNonNull(materiaDAO);

        this.profesorDAO =
                Objects.requireNonNull(profesorDAO);

        this.grupoDAO =
                Objects.requireNonNull(grupoDAO);
    }


    // =====================================================
    // REGISTRAR MATERIA ASIGNADA
    //
    // OPCION B:
    // Se permiten varios profesores responsables
    // de una misma materia en el mismo grupo.
    //
    // No se permiten duplicados dentro de la misma
    // asignacion docente con fechas coincidentes.
    // =====================================================

    public MateriaAsignadaDirector registrarMateriaAsignada(
            int idAsignacion,
            int idMateria,
            LocalDate fechaAsignacion,
            LocalDate fechaFin)
            throws SQLException {

        validarId(idAsignacion, "asignación docente");

        validarId(idMateria, "materia");

        validarFechas(fechaAsignacion, fechaFin);

        LocalDate hoy = LocalDate.now();

        if (fechaFin != null
                && fechaFin.isBefore(hoy)) {

            throw new IllegalArgumentException(
                    "No se puede registrar una materia "
                            + "cuyo intervalo ya ha finalizado."
            );
        }

        AsignacionDocenteDirector referencia =
                obtenerAsignacion(idAsignacion);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Orden de bloqueo:
                // profesor -> grupo -> asignacion -> materia.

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

                MateriaDirector materia =
                        obtenerMateriaBloqueada(
                                conexion,
                                idMateria
                        );

                validarProfesorActivo(profesor);

                validarGrupoActivo(grupo);

                validarMateriaActiva(materia);

                validarAsignacionDisponible(
                        asignacion,
                        hoy
                );

                validarIntervaloDentroDeAsignacion(
                        asignacion,
                        fechaAsignacion,
                        fechaFin
                );

                int estadoInicial;

                if (fechaAsignacion.isAfter(hoy)) {

                    estadoInicial =
                            MateriaAsignadaDirector.PROGRAMADA;

                } else {

                    if (!asignacion.estaVigente(hoy)) {

                        throw new IllegalArgumentException(
                                "La asignación docente debe "
                                        + "estar vigente para "
                                        + "registrar una materia "
                                        + "activa."
                        );
                    }

                    estadoInicial =
                            MateriaAsignadaDirector.ACTIVA;
                }

                // Solo se comprueba el solapamiento
                // dentro de la misma asignacion docente.
                //
                // No se utiliza existeSolapamientoEnGrupo()
                // porque elegimos la opcion B.

                if (materiaAsignadaDAO
                        .existeSolapamientoEnAsignacion(
                                conexion,
                                idAsignacion,
                                idMateria,
                                fechaAsignacion,
                                fechaFin)) {

                    throw new IllegalArgumentException(
                            "La materia ya está registrada "
                                    + "en esta asignación docente "
                                    + "durante un intervalo "
                                    + "de fechas coincidente."
                    );
                }

                MateriaAsignadaDirector nuevaMateria =
                        new MateriaAsignadaDirector(
                                null,
                                idAsignacion,
                                idMateria,
                                fechaAsignacion,
                                fechaFin,
                                estadoInicial
                        );

                MateriaAsignadaDirector resultado =
                        materiaAsignadaDAO.guardar(
                                conexion,
                                nuevaMateria
                        );

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }


    // =====================================================
    // REGISTRAR MATERIA DESDE LA FECHA ACTUAL
    //
    // Si la asignacion docente tiene fecha de fin,
    // se utiliza esa misma fecha como limite.
    // =====================================================

    public MateriaAsignadaDirector registrarMateriaAsignada(
            int idAsignacion,
            int idMateria)
            throws SQLException {

        validarId(idAsignacion, "asignación docente");

        validarId(idMateria, "materia");

        AsignacionDocenteDirector asignacion =
                obtenerAsignacion(idAsignacion);

        return registrarMateriaAsignada(
                idAsignacion,
                idMateria,
                LocalDate.now(),
                asignacion.getFechaFin()
        );
    }


    // =====================================================
    // ACTIVAR MATERIA ASIGNADA
    //
    // PROGRAMADA -> ACTIVA
    // =====================================================

    public MateriaAsignadaDirector activarMateriaAsignada(
            int idMateriaAsignada)
            throws SQLException {

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        MateriaAsignadaDirector referencia =
                obtenerMateriaAsignada(idMateriaAsignada);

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
                                referencia.getIdAsignacion()
                        );

                validarRelacionConAsignacion(
                        referencia,
                        asignacion
                );

                MateriaDirector materia =
                        obtenerMateriaBloqueada(
                                conexion,
                                referencia.getIdMateria()
                        );

                MateriaAsignadaDirector materiaAsignada =
                        obtenerMateriaAsignadaBloqueada(
                                conexion,
                                idMateriaAsignada
                        );

                validarIdentidadMateriaAsignada(
                        referencia,
                        materiaAsignada
                );

                validarProfesorActivo(profesor);

                validarGrupoActivo(grupo);

                validarMateriaActiva(materia);

                LocalDate hoy = LocalDate.now();

                if (!asignacion.estaVigente(hoy)) {

                    throw new IllegalArgumentException(
                            "La asignación docente principal "
                                    + "no está vigente."
                    );
                }

                validarFechas(
                        materiaAsignada.getFechaAsignacion(),
                        materiaAsignada.getFechaFin()
                );

                validarIntervaloDentroDeAsignacion(
                        asignacion,
                        materiaAsignada.getFechaAsignacion(),
                        materiaAsignada.getFechaFin()
                );

                if (materiaAsignada.estaActiva()) {

                    if (!materiaAsignada.estaVigente(hoy)) {

                        throw new IllegalArgumentException(
                                "La materia está activa, "
                                        + "pero no está vigente."
                        );
                    }

                    conexion.commit();

                    return materiaAsignada;
                }

                if (!materiaAsignada.estaProgramada()) {

                    throw new IllegalArgumentException(
                            "Solamente se pueden activar "
                                    + "materias programadas."
                    );
                }

                if (materiaAsignada.getFechaAsignacion()
                        .isAfter(hoy)) {

                    throw new IllegalArgumentException(
                            "Todavía no ha llegado la fecha "
                                    + "de inicio de la materia."
                    );
                }

                if (materiaAsignada.haVencido(hoy)) {

                    throw new IllegalArgumentException(
                            "No se puede activar una "
                                    + "materia vencida."
                    );
                }

                if (materiaAsignadaDAO
                        .existeSolapamientoEnAsignacion(
                                conexion,
                                materiaAsignada.getIdAsignacion(),
                                materiaAsignada.getIdMateria(),
                                materiaAsignada.getFechaAsignacion(),
                                materiaAsignada.getFechaFin(),
                                idMateriaAsignada)) {

                    throw new IllegalArgumentException(
                            "Existe otra asignación de esta "
                                    + "materia con fechas "
                                    + "coincidentes."
                    );
                }

                boolean actualizado =
                        materiaAsignadaDAO
                                .actualizarEstadoYFechaFin(
                                        conexion,
                                        idMateriaAsignada,
                                        MateriaAsignadaDirector.PROGRAMADA,
                                        MateriaAsignadaDirector.ACTIVA,
                                        materiaAsignada.getFechaFin()
                                );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo activar "
                                    + "la materia asignada."
                    );
                }

                MateriaAsignadaDirector resultado =
                        obtenerMateriaAsignadaActualizada(
                                conexion,
                                idMateriaAsignada
                        );

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }


    // =====================================================
    // FINALIZAR MATERIA ASIGNADA
    //
    // ACTIVA -> INACTIVA
    //
    // Se conserva el registro historico.
    // =====================================================

    public MateriaAsignadaDirector finalizarMateriaAsignada(
            int idMateriaAsignada,
            LocalDate fechaFin)
            throws SQLException {

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        validarFechaFinalizacion(fechaFin);

        MateriaAsignadaDirector referencia =
                obtenerMateriaAsignada(idMateriaAsignada);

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
                                referencia.getIdAsignacion()
                        );

                validarRelacionConAsignacion(
                        referencia,
                        asignacion
                );

                obtenerMateriaBloqueada(
                        conexion,
                        referencia.getIdMateria()
                );

                MateriaAsignadaDirector materiaAsignada =
                        obtenerMateriaAsignadaBloqueada(
                                conexion,
                                idMateriaAsignada
                        );

                validarIdentidadMateriaAsignada(
                        referencia,
                        materiaAsignada
                );

                // Permitir una finalizacion repetida
                // solamente si no cambia la fecha.

                if (materiaAsignada.estaInactiva()) {

                    if (Objects.equals(
                            materiaAsignada.getFechaFin(),
                            fechaFin)) {

                        conexion.commit();

                        return materiaAsignada;
                    }

                    throw new IllegalArgumentException(
                            "La materia ya fue finalizada. "
                                    + "No se puede modificar "
                                    + "su fecha histórica."
                    );
                }

                if (!materiaAsignada.estaActiva()) {

                    throw new IllegalArgumentException(
                            "Solamente se pueden finalizar "
                                    + "materias activas."
                    );
                }

                validarFechas(
                        materiaAsignada.getFechaAsignacion(),
                        fechaFin
                );

                if (materiaAsignada.getFechaFin() != null
                        && fechaFin.isAfter(
                        materiaAsignada.getFechaFin())) {

                    throw new IllegalArgumentException(
                            "La fecha de finalización no "
                                    + "puede superar la fecha "
                                    + "de fin establecida."
                    );
                }

                validarIntervaloDentroDeAsignacion(
                        asignacion,
                        materiaAsignada.getFechaAsignacion(),
                        fechaFin
                );

                boolean actualizado =
                        materiaAsignadaDAO
                                .actualizarEstadoYFechaFin(
                                        conexion,
                                        idMateriaAsignada,
                                        MateriaAsignadaDirector.ACTIVA,
                                        MateriaAsignadaDirector.INACTIVA,
                                        fechaFin
                                );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo finalizar "
                                    + "la materia asignada."
                    );
                }

                MateriaAsignadaDirector resultado =
                        obtenerMateriaAsignadaActualizada(
                                conexion,
                                idMateriaAsignada
                        );

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }


    // =====================================================
    // FINALIZAR MATERIA EN LA FECHA ACTUAL
    // =====================================================

    public MateriaAsignadaDirector finalizarMateriaAsignada(
            int idMateriaAsignada)
            throws SQLException {

        return finalizarMateriaAsignada(
                idMateriaAsignada,
                LocalDate.now()
        );
    }


    // =====================================================
    // CANCELAR MATERIA ASIGNADA
    //
    // PROGRAMADA -> CANCELADA
    // =====================================================

    public MateriaAsignadaDirector cancelarMateriaAsignada(
            int idMateriaAsignada)
            throws SQLException {

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        MateriaAsignadaDirector referencia =
                obtenerMateriaAsignada(idMateriaAsignada);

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
                                referencia.getIdAsignacion()
                        );

                validarRelacionConAsignacion(
                        referencia,
                        asignacion
                );

                obtenerMateriaBloqueada(
                        conexion,
                        referencia.getIdMateria()
                );

                MateriaAsignadaDirector materiaAsignada =
                        obtenerMateriaAsignadaBloqueada(
                                conexion,
                                idMateriaAsignada
                        );

                validarIdentidadMateriaAsignada(
                        referencia,
                        materiaAsignada
                );

                if (materiaAsignada.estaCancelada()) {

                    conexion.commit();

                    return materiaAsignada;
                }

                if (!materiaAsignada.estaProgramada()) {

                    throw new IllegalArgumentException(
                            "Solamente se pueden cancelar "
                                    + "materias programadas. "
                                    + "Las materias activas "
                                    + "deben finalizarse."
                    );
                }

                boolean actualizado =
                        materiaAsignadaDAO
                                .actualizarEstadoYFechaFin(
                                        conexion,
                                        idMateriaAsignada,
                                        MateriaAsignadaDirector.PROGRAMADA,
                                        MateriaAsignadaDirector.CANCELADA,
                                        materiaAsignada.getFechaFin()
                                );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo cancelar "
                                    + "la materia asignada."
                    );
                }

                MateriaAsignadaDirector resultado =
                        obtenerMateriaAsignadaActualizada(
                                conexion,
                                idMateriaAsignada
                        );

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }


    // =====================================================
    // BUSCAR MATERIA ASIGNADA POR ID
    // =====================================================

    public Optional<MateriaAsignadaDirector> buscarPorId(
            int idMateriaAsignada)
            throws SQLException {

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        return materiaAsignadaDAO.buscarPorId(
                idMateriaAsignada
        );
    }


    // =====================================================
    // LISTAR TODAS LAS MATERIAS ASIGNADAS
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasAsignadas()
            throws SQLException {

        return materiaAsignadaDAO.listarTodas();
    }


    // =====================================================
    // LISTAR POR ASIGNACION DOCENTE
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasPorAsignacion(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación docente"
        );

        return materiaAsignadaDAO.listarPorAsignacion(
                idAsignacion
        );
    }


    // =====================================================
    // LISTAR POR PROFESOR
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasPorProfesor(
            int idProfesor)
            throws SQLException {

        validarId(idProfesor, "profesor");

        return materiaAsignadaDAO.listarPorProfesor(
                idProfesor
        );
    }


    // =====================================================
    // LISTAR POR GRUPO
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasPorGrupo(
            int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        return materiaAsignadaDAO.listarPorGrupo(
                idGrupo
        );
    }


    // =====================================================
    // LISTAR POR MATERIA DEL CATALOGO
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarAsignacionesPorMateria(
            int idMateria)
            throws SQLException {

        validarId(idMateria, "materia");

        return materiaAsignadaDAO.listarPorMateria(
                idMateria
        );
    }


    // =====================================================
    // LISTAR POR ESTADO
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasPorEstado(
            int estado)
            throws SQLException {

        if (!MateriaAsignadaDirector.esEstadoValido(
                estado)) {

            throw new IllegalArgumentException(
                    "El estado de la materia "
                            + "asignada no es válido."
            );
        }

        return materiaAsignadaDAO.listarPorEstado(
                estado
        );
    }


    // =====================================================
    // LISTAR MATERIAS PROGRAMADAS
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasProgramadas()
            throws SQLException {

        return listarMateriasPorEstado(
                MateriaAsignadaDirector.PROGRAMADA
        );
    }


    // =====================================================
    // LISTAR MATERIAS ACTIVAS
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasActivas()
            throws SQLException {

        return listarMateriasPorEstado(
                MateriaAsignadaDirector.ACTIVA
        );
    }


    // =====================================================
    // LISTAR MATERIAS INACTIVAS
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasInactivas()
            throws SQLException {

        return listarMateriasPorEstado(
                MateriaAsignadaDirector.INACTIVA
        );
    }


    // =====================================================
    // LISTAR MATERIAS CANCELADAS
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasCanceladas()
            throws SQLException {

        return listarMateriasPorEstado(
                MateriaAsignadaDirector.CANCELADA
        );
    }


    // =====================================================
    // LISTAR MATERIAS VIGENTES
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasVigentes()
            throws SQLException {

        return listarMateriasVigentes(
                LocalDate.now()
        );
    }

    public List<MateriaAsignadaDirector>
    listarMateriasVigentes(
            LocalDate fechaReferencia)
            throws SQLException {

        if (fechaReferencia == null) {

            throw new IllegalArgumentException(
                    "La fecha de referencia es obligatoria."
            );
        }

        return materiaAsignadaDAO.listarVigentes(
                fechaReferencia
        );
    }


    // =====================================================
    // LISTAR MATERIAS PENDIENTES
    // =====================================================

    public List<MateriaAsignadaDirector>
    listarMateriasPendientesPorAsignacion(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación docente"
        );

        return materiaAsignadaDAO
                .listarPendientesPorAsignacion(
                        idAsignacion
                );
    }


    // =====================================================
    // COMPROBAR MATERIAS PENDIENTES
    // =====================================================

    public boolean tieneMateriasPendientes(
            int idAsignacion)
            throws SQLException {

        validarId(
                idAsignacion,
                "asignación docente"
        );

        return materiaAsignadaDAO
                .tieneMateriasPendientes(
                        idAsignacion
                );
    }


    // =====================================================
    // OBTENER MATERIA ASIGNADA VIGENTE
    // =====================================================

    public MateriaAsignadaDirector
    obtenerMateriaAsignadaVigente(
            int idMateriaAsignada)
            throws SQLException {

        validarId(
                idMateriaAsignada,
                "materia asignada"
        );

        return listarMateriasVigentes()
                .stream()
                .filter(materia ->
                        Objects.equals(
                                materia.getIdMateriaAsignada(),
                                idMateriaAsignada
                        ))
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "La materia asignada no existe "
                                        + "o no está vigente."
                        )
                );
    }


    // =====================================================
    // OBTENER ASIGNACION DOCENTE
    // =====================================================

    private AsignacionDocenteDirector obtenerAsignacion(
            int idAsignacion)
            throws SQLException {

        return asignacionDAO.buscarPorId(
                idAsignacion
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe la asignación docente "
                                + "con ID: "
                                + idAsignacion
                )
        );
    }


    // =====================================================
    // OBTENER ASIGNACION DOCENTE BLOQUEADA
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
                        "No existe la asignación docente "
                                + "con ID: "
                                + idAsignacion
                )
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
                        "No existe el profesor "
                                + "con ID: "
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
                        "No existe el grupo "
                                + "con ID: "
                                + idGrupo
                )
        );
    }


    // =====================================================
    // OBTENER MATERIA DEL CATALOGO BLOQUEADA
    // =====================================================

    private MateriaDirector obtenerMateriaBloqueada(
            Connection conexion,
            int idMateria)
            throws SQLException {

        return materiaDAO.buscarPorIdParaActualizar(
                conexion,
                idMateria
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe la materia "
                                + "con ID: "
                                + idMateria
                )
        );
    }


    // =====================================================
    // OBTENER MATERIA ASIGNADA
    // =====================================================

    private MateriaAsignadaDirector obtenerMateriaAsignada(
            int idMateriaAsignada)
            throws SQLException {

        return buscarPorId(
                idMateriaAsignada
        ).orElseThrow(
                () -> new IllegalArgumentException(
                        "No existe la materia asignada "
                                + "con ID: "
                                + idMateriaAsignada
                )
        );
    }


    // =====================================================
    // OBTENER MATERIA ASIGNADA BLOQUEADA
    // =====================================================

    private MateriaAsignadaDirector
    obtenerMateriaAsignadaBloqueada(
            Connection conexion,
            int idMateriaAsignada)
            throws SQLException {

        return materiaAsignadaDAO
                .buscarPorIdParaActualizar(
                        conexion,
                        idMateriaAsignada
                ).orElseThrow(
                        () -> new IllegalArgumentException(
                                "No existe la materia asignada "
                                        + "con ID: "
                                        + idMateriaAsignada
                        )
                );
    }


    // =====================================================
    // OBTENER MATERIA ASIGNADA ACTUALIZADA
    // =====================================================

    private MateriaAsignadaDirector
    obtenerMateriaAsignadaActualizada(
            Connection conexion,
            int idMateriaAsignada)
            throws SQLException {

        return materiaAsignadaDAO
                .buscarPorIdParaActualizar(
                        conexion,
                        idMateriaAsignada
                ).orElseThrow(
                        () -> new SQLException(
                                "No se pudo recuperar "
                                        + "la materia actualizada."
                        )
                );
    }


    // =====================================================
    // VALIDAR IDENTIDAD DE ASIGNACION DOCENTE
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
                    "La asignación docente cambió "
                            + "durante la operación. "
                            + "Intente nuevamente."
            );
        }
    }


    // =====================================================
    // VALIDAR RELACION ENTRE MATERIA Y ASIGNACION
    // =====================================================

    private void validarRelacionConAsignacion(
            MateriaAsignadaDirector materia,
            AsignacionDocenteDirector asignacion)
            throws SQLException {

        if (!Objects.equals(
                materia.getIdAsignacion(),
                asignacion.getIdAsignacion())
                || materia.getIdProfesor()
                != asignacion.getIdProfesor()
                || materia.getIdGrupo()
                != asignacion.getIdGrupo()) {

            throw new SQLException(
                    "La relación entre la materia "
                            + "y la asignación docente cambió."
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIDAD DE MATERIA ASIGNADA
    // =====================================================

    private void validarIdentidadMateriaAsignada(
            MateriaAsignadaDirector referencia,
            MateriaAsignadaDirector actual)
            throws SQLException {

        if (!Objects.equals(
                referencia.getIdMateriaAsignada(),
                actual.getIdMateriaAsignada())
                || referencia.getIdAsignacion()
                != actual.getIdAsignacion()
                || referencia.getIdMateria()
                != actual.getIdMateria()
                || referencia.getIdProfesor()
                != actual.getIdProfesor()
                || referencia.getIdGrupo()
                != actual.getIdGrupo()) {

            throw new SQLException(
                    "La materia asignada cambió "
                            + "durante la operación. "
                            + "Intente nuevamente."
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
                            + " está inactivo."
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
                            + " está inactivo."
            );
        }
    }


    // =====================================================
    // VALIDAR MATERIA ACTIVA
    // =====================================================

    private void validarMateriaActiva(
            MateriaDirector materia) {

        if (materia.estaInactiva()) {

            throw new IllegalArgumentException(
                    "La materia "
                            + materia.getNombre()
                            + " está inactiva."
            );
        }
    }


    // =====================================================
    // VALIDAR ASIGNACION DOCENTE DISPONIBLE
    // =====================================================

    private void validarAsignacionDisponible(
            AsignacionDocenteDirector asignacion,
            LocalDate fechaReferencia) {

        if (!asignacion.estaProgramada()
                && !asignacion.estaActiva()) {

            throw new IllegalArgumentException(
                    "La asignación docente debe estar "
                            + "programada o activa."
            );
        }

        if (!asignacion.tieneFechasValidas()) {

            throw new IllegalArgumentException(
                    "La asignación docente contiene "
                            + "fechas inválidas."
            );
        }

        if (asignacion.haVencido(fechaReferencia)) {

            throw new IllegalArgumentException(
                    "La asignación docente ha vencido."
            );
        }
    }


    // =====================================================
    // VALIDAR INTERVALO DENTRO DE ASIGNACION DOCENTE
    // =====================================================

    private void validarIntervaloDentroDeAsignacion(
            AsignacionDocenteDirector asignacion,
            LocalDate fechaAsignacion,
            LocalDate fechaFin) {

        validarFechas(
                fechaAsignacion,
                fechaFin
        );

        if (!asignacion.tieneFechasValidas()) {

            throw new IllegalArgumentException(
                    "Las fechas de la asignación "
                            + "docente no son válidas."
            );
        }

        if (fechaAsignacion.isBefore(
                asignacion.getFechaAsignacion())) {

            throw new IllegalArgumentException(
                    "La materia no puede comenzar "
                            + "antes de la asignación docente."
            );
        }

        LocalDate fechaFinAsignacion =
                asignacion.getFechaFin();

        if (fechaFinAsignacion != null) {

            if (fechaAsignacion.isAfter(
                    fechaFinAsignacion)) {

                throw new IllegalArgumentException(
                        "La materia no puede comenzar "
                                + "después de finalizar "
                                + "la asignación docente."
                );
            }

            if (fechaFin == null) {

                throw new IllegalArgumentException(
                        "La materia debe tener una fecha "
                                + "de finalización porque "
                                + "la asignación docente "
                                + "tiene una fecha límite."
                );
            }

            if (fechaFin.isAfter(
                    fechaFinAsignacion)) {

                throw new IllegalArgumentException(
                        "La materia no puede finalizar "
                                + "después de la asignación "
                                + "docente."
                );
            }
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
                            + "ser anterior a la fecha "
                            + "de asignación."
            );
        }
    }


    // =====================================================
    // VALIDAR FECHA DE FINALIZACION
    // =====================================================

    private void validarFechaFinalizacion(
            LocalDate fechaFin) {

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