package com.ric.ric.service.director;

import com.ric.ric.dao.director.AlumnoDirectorDAO;
import com.ric.ric.dao.director.GrupoDirectorDAO;
import com.ric.ric.dao.director.InscripcionDirectorDAO;

import com.ric.ric.model.director.AlumnoDirector;
import com.ric.ric.model.director.GrupoDirector;
import com.ric.ric.model.calificaciones.InscripcionAlumno;

import com.ric.ric.database.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class InscripcionDirectorService {

    private final AlumnoDirectorDAO alumnoDAO;
    private final GrupoDirectorDAO grupoDAO;
    private final InscripcionDirectorDAO inscripcionDAO;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public InscripcionDirectorService() {

        this(
                new AlumnoDirectorDAO(),
                new GrupoDirectorDAO(),
                new InscripcionDirectorDAO()
        );
    }

    public InscripcionDirectorService(
            AlumnoDirectorDAO alumnoDAO,
            GrupoDirectorDAO grupoDAO,
            InscripcionDirectorDAO inscripcionDAO) {

        this.alumnoDAO =
                Objects.requireNonNull(alumnoDAO);

        this.grupoDAO =
                Objects.requireNonNull(grupoDAO);

        this.inscripcionDAO =
                Objects.requireNonNull(inscripcionDAO);
    }


    // =====================================================
    // REGISTRAR INSCRIPCION
    // =====================================================

    public InscripcionAlumno inscribirAlumno(
            int idAlumno,
            int idGrupo,
            LocalDate fechaAsignacion)
            throws SQLException {

        validarId(idAlumno, "alumno");
        validarId(idGrupo, "grupo");
        validarFechaAsignacion(fechaAsignacion);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                bloquearAlumno(conexion, idAlumno);
                bloquearGrupo(conexion, idGrupo);

                AlumnoDirector alumno =
                        alumnoDAO.buscarPorId(
                                conexion, idAlumno
                        ).orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El alumno no existe."
                                ));

                if (!alumno.estaActivo()) {

                    throw new IllegalArgumentException(
                            "No se puede inscribir "
                                    + "un alumno inactivo."
                    );
                }

                GrupoDirector grupo =
                        grupoDAO.buscarPorId(
                                conexion, idGrupo
                        ).orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El grupo no existe."
                                ));

                if (!grupo.estaActivo()) {

                    throw new IllegalArgumentException(
                            "No se puede inscribir un alumno "
                                    + "en un grupo inactivo."
                    );
                }

                Optional<InscripcionAlumno> existente =
                        inscripcionDAO.buscarInscripcionActiva(
                                conexion,
                                idAlumno,
                                idGrupo
                        );

                if (existente.isPresent()) {

                    throw new IllegalArgumentException(
                            "El alumno ya se encuentra "
                                    + "inscrito en este grupo."
                    );
                }

                InscripcionAlumno inscripcion =
                        new InscripcionAlumno(
                                null,
                                (long) idAlumno,
                                (long) idGrupo,
                                fechaAsignacion,
                                null,
                                true
                        );

                InscripcionAlumno registrada =
                        inscripcionDAO.guardar(
                                conexion,
                                inscripcion
                        );

                conexion.commit();

                return registrada;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }

    public InscripcionAlumno inscribirAlumno(
            int idAlumno,
            int idGrupo)
            throws SQLException {

        return inscribirAlumno(
                idAlumno,
                idGrupo,
                LocalDate.now()
        );
    }


    // =====================================================
    // RETIRAR ALUMNO DE UN GRUPO
    // =====================================================

    public InscripcionAlumno retirarAlumno(
            long idInscripcion,
            LocalDate fechaRetiro)
            throws SQLException {

        validarId(idInscripcion, "inscripción");
        validarFechaRetiro(fechaRetiro);

        InscripcionAlumno referencia =
                obtenerInscripcion(idInscripcion);

        int idAlumno =
                Math.toIntExact(referencia.getIdAlumno());

        int idGrupo =
                Math.toIntExact(referencia.getIdGrupo());

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                bloquearAlumno(conexion, idAlumno);
                bloquearGrupo(conexion, idGrupo);

                InscripcionAlumno inscripcion =
                        inscripcionDAO.buscarPorIdParaActualizar(
                                conexion,
                                idInscripcion
                        ).orElseThrow(() ->
                                new IllegalArgumentException(
                                        "La inscripción no existe."
                                ));

                validarIdentidadInscripcion(
                        inscripcion,
                        idAlumno,
                        idGrupo
                );

                validarInscripcionActiva(inscripcion);

                validarFechaRetiro(
                        inscripcion,
                        fechaRetiro
                );

                boolean retirada =
                        inscripcionDAO.retirarInscripcion(
                                conexion,
                                idInscripcion,
                                fechaRetiro
                        );

                if (!retirada) {

                    throw new SQLException(
                            "No se pudo retirar al alumno "
                                    + "del grupo."
                    );
                }

                InscripcionAlumno actualizada =
                        inscripcionDAO.buscarPorId(
                                conexion,
                                idInscripcion
                        ).orElseThrow(() ->
                                new SQLException(
                                        "No se pudo recuperar "
                                                + "la inscripción actualizada."
                                ));

                conexion.commit();

                return actualizada;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }

    public InscripcionAlumno retirarAlumno(
            long idInscripcion)
            throws SQLException {

        return retirarAlumno(
                idInscripcion,
                LocalDate.now()
        );
    }


    // =====================================================
    // CAMBIAR ALUMNO DE GRUPO
    // =====================================================

    public InscripcionAlumno cambiarGrupo(
            long idInscripcion,
            int idGrupoDestino,
            LocalDate fechaCambio)
            throws SQLException {

        validarId(idInscripcion, "inscripción");
        validarId(idGrupoDestino, "grupo de destino");

        validarFechaRetiro(fechaCambio);

        InscripcionAlumno referencia =
                obtenerInscripcion(idInscripcion);

        int idAlumno =
                Math.toIntExact(referencia.getIdAlumno());

        int idGrupoOrigen =
                Math.toIntExact(referencia.getIdGrupo());

        if (idGrupoOrigen == idGrupoDestino) {

            throw new IllegalArgumentException(
                    "El grupo de destino no puede ser "
                            + "igual al grupo de origen."
            );
        }

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Bloquear primero al alumno.

                bloquearAlumno(
                        conexion,
                        idAlumno
                );

                // Bloquear ambos grupos en orden.

                bloquearGrupos(
                        conexion,
                        idGrupoOrigen,
                        idGrupoDestino
                );

                // Recuperar y bloquear la inscripción.

                InscripcionAlumno inscripcionActual =
                        inscripcionDAO.buscarPorIdParaActualizar(
                                conexion,
                                idInscripcion
                        ).orElseThrow(() ->
                                new IllegalArgumentException(
                                        "La inscripción original "
                                                + "no existe."
                                ));

                validarIdentidadInscripcion(
                        inscripcionActual,
                        idAlumno,
                        idGrupoOrigen
                );

                validarInscripcionActiva(
                        inscripcionActual
                );

                validarFechaRetiro(
                        inscripcionActual,
                        fechaCambio
                );

                // Validar el estado del alumno.

                AlumnoDirector alumno =
                        alumnoDAO.buscarPorId(
                                conexion,
                                idAlumno
                        ).orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El alumno no existe."
                                ));

                if (!alumno.estaActivo()) {

                    throw new IllegalArgumentException(
                            "No se puede cambiar de grupo "
                                    + "a un alumno inactivo."
                    );
                }

                // Recuperar el grupo de origen.

                GrupoDirector grupoOrigen =
                        grupoDAO.buscarPorId(
                                conexion,
                                idGrupoOrigen
                        ).orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El grupo de origen no existe."
                                ));

                // Recuperar el grupo de destino.

                GrupoDirector grupoDestino =
                        grupoDAO.buscarPorId(
                                conexion,
                                idGrupoDestino
                        ).orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El grupo de destino no existe."
                                ));

                if (!grupoDestino.estaActivo()) {

                    throw new IllegalArgumentException(
                            "El grupo de destino "
                                    + "se encuentra inactivo."
                    );
                }

                // Validar que ambos grupos pertenezcan
                // al mismo ciclo escolar.

                if (grupoOrigen.getIdCiclo()
                        != grupoDestino.getIdCiclo()) {

                    throw new IllegalArgumentException(
                            "No se permite cambiar de grupo "
                                    + "entre diferentes ciclos escolares."
                    );
                }

                // Evitar una inscripción activa duplicada.

                Optional<InscripcionAlumno> existente =
                        inscripcionDAO.buscarInscripcionActiva(
                                conexion,
                                idAlumno,
                                idGrupoDestino
                        );

                if (existente.isPresent()) {

                    throw new IllegalArgumentException(
                            "El alumno ya se encuentra "
                                    + "inscrito en el grupo de destino."
                    );
                }

                // Cerrar la inscripción anterior.

                boolean retirada =
                        inscripcionDAO.retirarInscripcion(
                                conexion,
                                idInscripcion,
                                fechaCambio
                        );

                if (!retirada) {

                    throw new SQLException(
                            "No se pudo cerrar "
                                    + "la inscripción original."
                    );
                }

                // Crear una nueva inscripción.

                InscripcionAlumno nuevaInscripcion =
                        new InscripcionAlumno(
                                null,
                                (long) idAlumno,
                                (long) idGrupoDestino,
                                fechaCambio,
                                null,
                                true
                        );

                InscripcionAlumno registrada =
                        inscripcionDAO.guardar(
                                conexion,
                                nuevaInscripcion
                        );

                // Confirmar ambas operaciones.

                conexion.commit();

                return registrada;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }

    public InscripcionAlumno cambiarGrupo(
            long idInscripcion,
            int idGrupoDestino)
            throws SQLException {

        return cambiarGrupo(
                idInscripcion,
                idGrupoDestino,
                LocalDate.now()
        );
    }


    // =====================================================
    // BUSCAR INSCRIPCION POR ID
    // =====================================================

    public Optional<InscripcionAlumno> buscarPorId(
            long idInscripcion)
            throws SQLException {

        validarId(
                idInscripcion,
                "inscripción"
        );

        return inscripcionDAO.buscarPorId(
                idInscripcion
        );
    }


    // =====================================================
    // LISTAR TODAS LAS INSCRIPCIONES
    // =====================================================

    public List<InscripcionAlumno> listarInscripciones()
            throws SQLException {

        return inscripcionDAO.listarTodos();
    }


    // =====================================================
    // LISTAR INSCRIPCIONES POR ALUMNO
    // =====================================================

    public List<InscripcionAlumno> listarInscripcionesPorAlumno(
            int idAlumno)
            throws SQLException {

        validarId(idAlumno, "alumno");

        return inscripcionDAO.listarPorAlumno(
                idAlumno
        );
    }


    // =====================================================
    // LISTAR INSCRIPCIONES POR GRUPO
    // =====================================================

    public List<InscripcionAlumno> listarInscripcionesPorGrupo(
            int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        return inscripcionDAO.listarPorGrupo(
                idGrupo
        );
    }


    // =====================================================
    // LISTAR INSCRIPCIONES ACTIVAS POR GRUPO
    // =====================================================

    public List<InscripcionAlumno>
    listarInscripcionesActivasPorGrupo(
            int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        return inscripcionDAO.listarActivasPorGrupo(
                idGrupo
        );
    }


    // =====================================================
    // LISTAR INSCRIPCIONES ACTIVAS POR ALUMNO
    // =====================================================

    public List<InscripcionAlumno>
    listarInscripcionesActivasPorAlumno(
            int idAlumno)
            throws SQLException {

        validarId(idAlumno, "alumno");

        return inscripcionDAO.listarActivasPorAlumno(
                idAlumno
        );
    }


    // =====================================================
    // COMPROBAR INSCRIPCION ACTIVA
    // =====================================================

    public boolean estaInscrito(
            int idAlumno,
            int idGrupo)
            throws SQLException {

        validarId(idAlumno, "alumno");
        validarId(idGrupo, "grupo");

        return inscripcionDAO.buscarInscripcionActiva(
                idAlumno,
                idGrupo
        ).isPresent();
    }


    // =====================================================
    // OBTENER INSCRIPCION EXISTENTE
    // =====================================================

    private InscripcionAlumno obtenerInscripcion(
            long idInscripcion)
            throws SQLException {

        return inscripcionDAO.buscarPorId(
                idInscripcion
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "La inscripción seleccionada no existe."
                ));
    }


    // =====================================================
    // BLOQUEAR ALUMNO
    // =====================================================

    private void bloquearAlumno(
            Connection conexion,
            int idAlumno)
            throws SQLException {

        String sql = """
                SELECT id_alumno
                FROM alumnos
                WHERE id_alumno = ?
                FOR UPDATE
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idAlumno);

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (!resultado.next()) {

                    throw new IllegalArgumentException(
                            "El alumno seleccionado no existe."
                    );
                }
            }
        }
    }


    // =====================================================
    // BLOQUEAR GRUPO
    // =====================================================

    private void bloquearGrupo(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        String sql = """
                SELECT id_grupo
                FROM grupos
                WHERE id_grupo = ?
                FOR UPDATE
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idGrupo);

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (!resultado.next()) {

                    throw new IllegalArgumentException(
                            "El grupo seleccionado no existe."
                    );
                }
            }
        }
    }


    // =====================================================
    // BLOQUEAR DOS GRUPOS EN ORDEN CONSISTENTE
    // =====================================================

    private void bloquearGrupos(
            Connection conexion,
            int idGrupoOrigen,
            int idGrupoDestino)
            throws SQLException {

        int primerGrupo =
                Math.min(
                        idGrupoOrigen,
                        idGrupoDestino
                );

        int segundoGrupo =
                Math.max(
                        idGrupoOrigen,
                        idGrupoDestino
                );

        bloquearGrupo(
                conexion,
                primerGrupo
        );

        if (primerGrupo != segundoGrupo) {

            bloquearGrupo(
                    conexion,
                    segundoGrupo
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIFICADOR
    // =====================================================

    private void validarId(
            long id,
            String entidad) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "El ID de " + entidad
                            + " debe ser mayor que cero."
            );
        }
    }


    // =====================================================
    // VALIDAR FECHA DE ASIGNACION
    // =====================================================

    private void validarFechaAsignacion(
            LocalDate fechaAsignacion) {

        if (fechaAsignacion == null) {

            throw new IllegalArgumentException(
                    "La fecha de asignación es obligatoria."
            );
        }

        if (fechaAsignacion.isAfter(
                LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de asignación "
                            + "no puede ser futura."
            );
        }
    }


    // =====================================================
    // VALIDAR FECHA DE RETIRO
    // =====================================================

    private void validarFechaRetiro(
            LocalDate fechaRetiro) {

        if (fechaRetiro == null) {

            throw new IllegalArgumentException(
                    "La fecha de retiro es obligatoria."
            );
        }

        if (fechaRetiro.isAfter(
                LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de retiro "
                            + "no puede ser futura."
            );
        }
    }

    private void validarFechaRetiro(
            InscripcionAlumno inscripcion,
            LocalDate fechaRetiro) {

        validarFechaRetiro(fechaRetiro);

        if (fechaRetiro.isBefore(
                inscripcion.getFechaAsignacion())) {

            throw new IllegalArgumentException(
                    "La fecha de retiro no puede ser "
                            + "anterior a la fecha de asignación."
            );
        }
    }


    // =====================================================
    // VALIDAR INSCRIPCION ACTIVA
    // =====================================================

    private void validarInscripcionActiva(
            InscripcionAlumno inscripcion) {

        if (!inscripcion.isActiva()
                || inscripcion.getFechaRetiro() != null) {

            throw new IllegalArgumentException(
                    "La inscripción ya no se encuentra activa."
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIDAD DE LA INSCRIPCION
    // =====================================================

    private void validarIdentidadInscripcion(
            InscripcionAlumno inscripcion,
            int idAlumno,
            int idGrupo) {

        if (inscripcion.getIdAlumno().longValue()
                != idAlumno
                || inscripcion.getIdGrupo().longValue()
                != idGrupo) {

            throw new IllegalArgumentException(
                    "La inscripción fue modificada "
                            + "durante la operación. "
                            + "Actualice los datos e intente nuevamente."
            );
        }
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
}