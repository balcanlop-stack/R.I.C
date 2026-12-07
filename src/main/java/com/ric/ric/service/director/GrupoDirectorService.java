package com.ric.ric.service.director;

import com.ric.ric.dao.director.GrupoDirectorDAO;
import com.ric.ric.model.director.GrupoDirector;
import com.ric.ric.database.ConexionDB;

import java.sql.Connection;
import java.sql.SQLException;

import java.util.List;
import java.util.Optional;

public class GrupoDirectorService {

    private final GrupoDirectorDAO grupoDAO;

    private static final int MAX_NOMBRE = 20;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public GrupoDirectorService() {

        this.grupoDAO = new GrupoDirectorDAO();
    }

    public GrupoDirectorService(
            GrupoDirectorDAO grupoDAO) {

        if (grupoDAO == null) {

            throw new IllegalArgumentException(
                    "El DAO de grupos no puede ser nulo."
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

        grupo.setNombre(
                grupo.getNombre().trim()
        );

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

        Optional<GrupoDirector> existente =
                grupoDAO.buscarPorNombreGradoCiclo(
                        grupo.getNombre(),
                        grupo.getIdGrado(),
                        grupo.getIdCiclo()
                );

        if (existente.isPresent()) {

            throw new IllegalArgumentException(
                    "Ya existe un grupo con ese nombre, "
                            + "grado y ciclo escolar."
            );
        }

        grupo.setEstado(
                GrupoDirector.ACTIVO
        );

        return grupoDAO.guardar(grupo);
    }


    // =====================================================
    // MODIFICAR NOMBRE DEL GRUPO
    // =====================================================

    public GrupoDirector modificarGrupo(
            int idGrupo,
            String nuevoNombre)
            throws SQLException {

        validarId(idGrupo, "grupo");
        validarNombre(nuevoNombre);

        String nombreNormalizado =
                nuevoNombre.trim();

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                idGrupo
                        );

                // Si el nombre no cambia, no es
                // necesario ejecutar una actualización.

                if (grupo.getNombre().equals(
                        nombreNormalizado)) {

                    conexion.commit();

                    return grupo;
                }

                // Comprobar nombres duplicados.

                boolean duplicado =
                        grupoDAO.existeNombreDuplicado(
                                conexion,
                                nombreNormalizado,
                                grupo.getIdGrado(),
                                grupo.getIdCiclo(),
                                idGrupo
                        );

                if (duplicado) {

                    throw new IllegalArgumentException(
                            "Ya existe otro grupo con ese "
                                    + "nombre, grado y ciclo escolar."
                    );
                }

                // Actualizar el nombre del grupo.

                boolean modificado =
                        grupoDAO.modificarGrupo(
                                conexion,
                                idGrupo,
                                nombreNormalizado
                        );

                if (!modificado) {

                    throw new SQLException(
                            "No se pudo modificar "
                                    + "el nombre del grupo."
                    );
                }

                GrupoDirector actualizado =
                        obtenerGrupoActualizado(
                                conexion,
                                idGrupo
                        );

                conexion.commit();

                return actualizado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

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

        validarId(idGrupo, "grupo");

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                idGrupo
                        );

                // Si ya está activo, devolver
                // el grupo sin modificarlo.

                if (grupo.estaActivo()) {

                    conexion.commit();

                    return grupo;
                }

                // Validar la estructura académica.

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

                // Activar el grupo.

                boolean activado =
                        grupoDAO.cambiarEstado(
                                conexion,
                                idGrupo,
                                GrupoDirector.ACTIVO
                        );

                if (!activado) {

                    throw new SQLException(
                            "No se pudo activar el grupo."
                    );
                }

                GrupoDirector actualizado =
                        obtenerGrupoActualizado(
                                conexion,
                                idGrupo
                        );

                conexion.commit();

                return actualizado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }


    // =====================================================
    // DESACTIVAR GRUPO
    // =====================================================

    public GrupoDirector desactivarGrupo(
            int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                GrupoDirector grupo =
                        obtenerGrupoBloqueado(
                                conexion,
                                idGrupo
                        );

                // Si ya está inactivo, devolver
                // el grupo sin modificarlo.

                if (grupo.estaInactivo()) {

                    conexion.commit();

                    return grupo;
                }

                // Comprobar inscripciones activas.

                if (grupoDAO.tieneInscripcionesActivas(
                        conexion,
                        idGrupo)) {

                    throw new IllegalArgumentException(
                            "No se puede desactivar el grupo "
                                    + "porque tiene alumnos "
                                    + "inscritos activamente."
                    );
                }

                // Comprobar asignaciones docentes.

                if (grupoDAO.tieneAsignacionesDocentesActivas(
                        conexion,
                        idGrupo)) {

                    throw new IllegalArgumentException(
                            "No se puede desactivar el grupo "
                                    + "porque tiene asignaciones "
                                    + "docentes activas."
                    );
                }

                // Desactivar el grupo.

                boolean desactivado =
                        grupoDAO.cambiarEstado(
                                conexion,
                                idGrupo,
                                GrupoDirector.INACTIVO
                        );

                if (!desactivado) {

                    throw new SQLException(
                            "No se pudo desactivar el grupo."
                    );
                }

                GrupoDirector actualizado =
                        obtenerGrupoActualizado(
                                conexion,
                                idGrupo
                        );

                conexion.commit();

                return actualizado;

            } catch (SQLException | RuntimeException e) {

                revertirTransaccion(conexion, e);

                throw e;
            }
        }
    }


    // =====================================================
    // BUSCAR GRUPO POR ID
    // =====================================================

    public Optional<GrupoDirector> buscarPorId(
            int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        return grupoDAO.buscarPorId(
                idGrupo
        );
    }


    // =====================================================
    // BUSCAR POR NOMBRE, GRADO Y CICLO
    // =====================================================

    public Optional<GrupoDirector>
    buscarPorNombreGradoCiclo(
            String nombre,
            int idGrado,
            int idCiclo)
            throws SQLException {

        validarNombre(nombre);
        validarId(idGrado, "grado");
        validarId(idCiclo, "ciclo escolar");

        return grupoDAO.buscarPorNombreGradoCiclo(
                nombre.trim(),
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
    // LISTAR GRUPOS POR CICLO
    // =====================================================

    public List<GrupoDirector> listarGruposPorCiclo(
            int idCiclo)
            throws SQLException {

        validarId(
                idCiclo,
                "ciclo escolar"
        );

        return grupoDAO.listarPorCiclo(
                idCiclo
        );
    }


    // =====================================================
    // LISTAR GRUPOS POR GRADO
    // =====================================================

    public List<GrupoDirector> listarGruposPorGrado(
            int idGrado)
            throws SQLException {

        validarId(idGrado, "grado");

        return grupoDAO.listarPorGrado(
                idGrado
        );
    }


    // =====================================================
    // LISTAR GRUPOS POR ESTADO
    // =====================================================

    public List<GrupoDirector> listarGruposPorEstado(
            boolean estado)
            throws SQLException {

        return grupoDAO.listarPorEstado(
                estado
        );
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
    // COMPROBAR INSCRIPCIONES ACTIVAS
    // =====================================================

    public boolean tieneInscripcionesActivas(
            int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        return grupoDAO.tieneInscripcionesActivas(
                idGrupo
        );
    }


    // =====================================================
    // COMPROBAR ASIGNACIONES DOCENTES ACTIVAS
    // =====================================================

    public boolean tieneAsignacionesDocentesActivas(
            int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        return grupoDAO.tieneAsignacionesDocentesActivas(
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
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "El grupo seleccionado no existe."
                ));
    }


    // =====================================================
    // OBTENER GRUPO ACTUALIZADO
    // =====================================================

    private GrupoDirector obtenerGrupoActualizado(
            Connection conexion,
            int idGrupo)
            throws SQLException {

        return grupoDAO.buscarPorId(
                conexion,
                idGrupo
        ).orElseThrow(() ->
                new SQLException(
                        "No se pudo recuperar "
                                + "el grupo actualizado."
                ));
    }


    // =====================================================
    // VALIDAR DATOS DEL GRUPO
    // =====================================================

    private void validarGrupo(
            GrupoDirector grupo) {

        if (grupo == null) {

            throw new IllegalArgumentException(
                    "Los datos del grupo "
                            + "no pueden estar vacíos."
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
    // VALIDAR NOMBRE
    // =====================================================

    private void validarNombre(
            String nombre) {

        if (nombre == null
                || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del grupo es obligatorio."
            );
        }

        if (nombre.trim().length()
                > MAX_NOMBRE) {

            throw new IllegalArgumentException(
                    "El nombre del grupo no puede "
                            + "superar los 20 caracteres."
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIFICADOR
    // =====================================================

    private void validarId(
            int id,
            String entidad) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "El ID de " + entidad
                            + " debe ser mayor que cero."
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