package com.ric.ric.service.director;

import com.ric.ric.dao.director.GrupoDirectorDAO;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.GrupoDirector;

import java.sql.Connection;
import java.sql.SQLException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GrupoDirectorService {

    // =====================================================
    // ATRIBUTOS Y CONSTANTES
    // =====================================================

    private final GrupoDirectorDAO grupoDAO;

    private static final int MAX_NOMBRE = 20;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public GrupoDirectorService() {

        this(new GrupoDirectorDAO());
    }

    public GrupoDirectorService(
            GrupoDirectorDAO grupoDAO) {

        if (grupoDAO == null) {

            throw new IllegalArgumentException(
                    "El DAO de grupos es obligatorio."
            );
        }

        this.grupoDAO = grupoDAO;
    }


    // =====================================================
    // REGISTRAR GRUPO
    // =====================================================

    public GrupoDirector registrarGrupo(
            GrupoDirector grupo)
            throws SQLException {

        validarGrupo(grupo);

        String nombreNormalizado =
                validarNombre(grupo.getNombre());

        if (!grupoDAO.existeGrado(
                grupo.getIdGrado())) {

            throw new IllegalArgumentException(
                    "El grado seleccionado no existe."
            );
        }

        if (!grupoDAO.existeCiclo(
                grupo.getIdCiclo())) {

            throw new IllegalArgumentException(
                    "El ciclo escolar seleccionado no existe."
            );
        }

        if (grupoDAO.buscarPorNombreGradoCiclo(
                nombreNormalizado,
                grupo.getIdGrado(),
                grupo.getIdCiclo()).isPresent()) {

            throw new IllegalArgumentException(
                    "Ya existe un grupo con ese nombre "
                            + "en el grado y ciclo escolar "
                            + "seleccionados."
            );
        }

        grupo.setNombre(nombreNormalizado);

        grupo.setEstado(GrupoDirector.ACTIVO);

        return grupoDAO.guardar(grupo);
    }


    // =====================================================
    // BUSCAR GRUPO POR ID
    // =====================================================

    public Optional<GrupoDirector> buscarPorId(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        return grupoDAO.buscarPorId(idGrupo);
    }


    // =====================================================
    // BUSCAR GRUPO POR NOMBRE, GRADO Y CICLO
    // =====================================================

    public Optional<GrupoDirector>
    buscarPorNombreGradoCiclo(
            String nombre,
            int idGrado,
            int idCiclo)
            throws SQLException {

        String nombreNormalizado =
                validarNombre(nombre);

        validarId(
                idGrado,
                "grado"
        );

        validarId(
                idCiclo,
                "ciclo escolar"
        );

        return grupoDAO.buscarPorNombreGradoCiclo(
                nombreNormalizado,
                idGrado,
                idCiclo
        );
    }


    // =====================================================
    // LISTAR TODOS LOS GRUPOS
    // =====================================================

    public List<GrupoDirector> listarGrupos()
            throws SQLException {

        return grupoDAO.listarTodos();
    }


    // =====================================================
    // LISTAR GRUPOS POR CICLO ESCOLAR
    // =====================================================

    public List<GrupoDirector> listarGruposPorCiclo(
            int idCiclo)
            throws SQLException {

        validarId(
                idCiclo,
                "ciclo escolar"
        );

        return grupoDAO.listarPorCiclo(idCiclo);
    }


    // =====================================================
    // LISTAR GRUPOS POR GRADO
    // =====================================================

    public List<GrupoDirector> listarGruposPorGrado(
            int idGrado)
            throws SQLException {

        validarId(
                idGrado,
                "grado"
        );

        return grupoDAO.listarPorGrado(idGrado);
    }


    // =====================================================
    // LISTAR GRUPOS POR ESTADO
    // =====================================================

    public List<GrupoDirector> listarGruposPorEstado(
            boolean estado)
            throws SQLException {

        return grupoDAO.listarPorEstado(estado);
    }


    // =====================================================
    // LISTAR GRUPOS ACTIVOS
    // =====================================================

    public List<GrupoDirector> listarGruposActivos()
            throws SQLException {

        return listarGruposPorEstado(
                GrupoDirector.ACTIVO
        );
    }


    // =====================================================
    // LISTAR GRUPOS INACTIVOS
    // =====================================================

    public List<GrupoDirector> listarGruposInactivos()
            throws SQLException {

        return listarGruposPorEstado(
                GrupoDirector.INACTIVO
        );
    }


    // =====================================================
    // MODIFICAR NOMBRE DEL GRUPO
    //
    // No se modifica el grado ni el ciclo escolar
    // para conservar las relaciones academicas.
    // =====================================================

    public GrupoDirector modificarGrupo(
            int idGrupo,
            String nombre)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        String nombreNormalizado =
                validarNombre(nombre);

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                idGrupo
                        );

                // Evitar actualizaciones innecesarias.

                if (Objects.equals(
                        grupo.getNombre(),
                        nombreNormalizado)) {

                    conexion.commit();

                    return grupo;
                }

                // Comprobar que el nuevo nombre no exista
                // en el mismo grado y ciclo escolar.

                if (grupoDAO.existeNombreDuplicado(
                        conexion,
                        nombreNormalizado,
                        grupo.getIdGrado(),
                        grupo.getIdCiclo(),
                        idGrupo)) {

                    throw new IllegalArgumentException(
                            "Ya existe otro grupo con ese "
                                    + "nombre en el mismo "
                                    + "grado y ciclo escolar."
                    );
                }

                boolean actualizado =
                        grupoDAO.modificarGrupo(
                                conexion,
                                idGrupo,
                                nombreNormalizado
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo modificar el grupo."
                    );
                }

                GrupoDirector resultado =
                        obtenerGrupoActualizado(
                                conexion,
                                idGrupo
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
    // ACTIVAR GRUPO
    // =====================================================

    public GrupoDirector activarGrupo(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                idGrupo
                        );

                // Si ya esta activo, no realizar cambios.

                if (grupo.estaActivo()) {

                    conexion.commit();

                    return grupo;
                }

                // Validar las relaciones academicas.

                if (!grupoDAO.existeGrado(
                        conexion,
                        grupo.getIdGrado())) {

                    throw new IllegalArgumentException(
                            "El grado asociado al grupo "
                                    + "no existe."
                    );
                }

                if (!grupoDAO.existeCiclo(
                        conexion,
                        grupo.getIdCiclo())) {

                    throw new IllegalArgumentException(
                            "El ciclo escolar asociado "
                                    + "al grupo no existe."
                    );
                }

                boolean actualizado =
                        grupoDAO.cambiarEstado(
                                conexion,
                                idGrupo,
                                GrupoDirector.ACTIVO
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo activar el grupo."
                    );
                }

                GrupoDirector resultado =
                        obtenerGrupoActualizado(
                                conexion,
                                idGrupo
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
    // DESACTIVAR GRUPO
    //
    // OPCION A: BLOQUEO ESTRICTO
    //
    // No se permite desactivar grupos con:
    //
    // 1. Inscripciones activas de alumnos.
    // 2. Asignaciones docentes programadas.
    // 3. Asignaciones docentes activas.
    //
    // Las asignaciones vencidas tambien bloquean
    // si conservan el estado PROGRAMADA o ACTIVA.
    // =====================================================

    public GrupoDirector desactivarGrupo(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Bloquear primero el registro del grupo.

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                idGrupo
                        );

                // Si ya esta inactivo, no realizar cambios.

                if (grupo.estaInactivo()) {

                    conexion.commit();

                    return grupo;
                }

                // PRIMERA VALIDACION:
                // Comprobar inscripciones activas.

                if (grupoDAO.tieneInscripcionesActivas(
                        conexion,
                        idGrupo)) {

                    throw new IllegalArgumentException(
                            "No se puede desactivar el grupo "
                                    + grupo.getNombreCompleto()
                                    + " porque tiene alumnos "
                                    + "con inscripciones activas. "
                                    + "Debe retirar o cambiar "
                                    + "de grupo a los alumnos "
                                    + "antes de continuar."
                    );
                }

                // SEGUNDA VALIDACION:
                // Comprobar asignaciones docentes
                // programadas o activas.

                if (grupoDAO
                        .tieneAsignacionesDocentesPendientes(
                                conexion,
                                idGrupo)) {

                    throw new IllegalArgumentException(
                            "No se puede desactivar el grupo "
                                    + grupo.getNombreCompleto()
                                    + " porque tiene asignaciones "
                                    + "docentes activas o programadas. "
                                    + "Debe finalizar o cancelar "
                                    + "las asignaciones pendientes "
                                    + "antes de continuar."
                    );
                }

                // Cambiar el estado solamente cuando
                // ambas validaciones sean satisfactorias.

                boolean actualizado =
                        grupoDAO.cambiarEstado(
                                conexion,
                                idGrupo,
                                GrupoDirector.INACTIVO
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo desactivar el grupo."
                    );
                }

                GrupoDirector resultado =
                        obtenerGrupoActualizado(
                                conexion,
                                idGrupo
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
    // COMPROBAR INSCRIPCIONES ACTIVAS
    // =====================================================

    public boolean tieneInscripcionesActivas(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        return grupoDAO.tieneInscripcionesActivas(
                idGrupo
        );
    }


    // =====================================================
    // COMPROBAR ASIGNACIONES DOCENTES ACTIVAS
    //
    // Se conserva el comportamiento anterior
    // para mantener la compatibilidad.
    // =====================================================

    public boolean tieneAsignacionesDocentesActivas(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        return grupoDAO.tieneAsignacionesDocentesActivas(
                idGrupo
        );
    }


    // =====================================================
    // NUEVO: COMPROBAR ASIGNACIONES DOCENTES PENDIENTES
    //
    // Detecta asignaciones PROGRAMADAS o ACTIVAS,
    // independientemente de sus fechas.
    // =====================================================

    public boolean tieneAsignacionesDocentesPendientes(
            int idGrupo)
            throws SQLException {

        validarId(
                idGrupo,
                "grupo"
        );

        return grupoDAO
                .tieneAsignacionesDocentesPendientes(
                        idGrupo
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
    // OBTENER GRUPO ACTUALIZADO
    // =====================================================

    private GrupoDirector obtenerGrupoActualizado(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        return grupoDAO.buscarPorIdParaActualizar(
                conexion,
                idGrupo
        ).orElseThrow(
                () -> new SQLException(
                        "No se pudo recuperar "
                                + "el grupo actualizado."
                )
        );
    }


    // =====================================================
    // VALIDAR DATOS DEL GRUPO
    // =====================================================

    private void validarGrupo(
            GrupoDirector grupo) {

        if (grupo == null) {

            throw new IllegalArgumentException(
                    "Los datos del grupo son obligatorios."
            );
        }

        validarNombre(
                grupo.getNombre()
        );

        validarId(
                grupo.getIdGrado(),
                "grado"
        );

        validarId(
                grupo.getIdCiclo(),
                "ciclo escolar"
        );
    }


    // =====================================================
    // VALIDAR Y NORMALIZAR NOMBRE
    // =====================================================

    private String validarNombre(
            String nombre) {

        if (nombre == null
                || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del grupo es obligatorio."
            );
        }

        String nombreNormalizado =
                nombre.strip();

        if (nombreNormalizado.length() > MAX_NOMBRE) {

            throw new IllegalArgumentException(
                    "El nombre del grupo no puede superar "
                            + MAX_NOMBRE
                            + " caracteres."
            );
        }

        return nombreNormalizado;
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