package com.ric.ric.service.director;

import com.ric.ric.dao.director.ProfesorDirectorDAO;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.director.ProfesorDirector;

import java.sql.Connection;
import java.sql.SQLException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public class ProfesorDirectorService {

    // =====================================================
    // ATRIBUTOS Y CONSTANTES
    // =====================================================

    private final ProfesorDirectorDAO profesorDAO;

    private static final int MAX_NOMBRE = 100;

    private static final int MAX_CORREO = 120;

    private static final int MAX_NUMERO_EMPLEADO = 30;

    private static final Pattern PATRON_CORREO =
            Pattern.compile(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
            );


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public ProfesorDirectorService() {

        this(new ProfesorDirectorDAO());
    }

    public ProfesorDirectorService(
            ProfesorDirectorDAO profesorDAO) {

        if (profesorDAO == null) {

            throw new IllegalArgumentException(
                    "El DAO de profesores es obligatorio."
            );
        }

        this.profesorDAO = profesorDAO;
    }


    // =====================================================
    // BUSCAR PROFESOR POR ID
    // =====================================================

    public Optional<ProfesorDirector> buscarPorId(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        return profesorDAO.buscarPorId(
                idProfesor
        );
    }


    // =====================================================
    // BUSCAR PROFESOR POR ID DE USUARIO
    // =====================================================

    public Optional<ProfesorDirector> buscarPorIdUsuario(
            int idUsuario)
            throws SQLException {

        validarId(
                idUsuario,
                "usuario"
        );

        return profesorDAO.buscarPorIdUsuario(
                idUsuario
        );
    }


    // =====================================================
    // BUSCAR PROFESOR POR CORREO
    // =====================================================

    public Optional<ProfesorDirector> buscarPorCorreo(
            String correo)
            throws SQLException {

        return profesorDAO.buscarPorCorreo(
                normalizarCorreo(correo)
        );
    }


    // =====================================================
    // BUSCAR PROFESOR POR NUMERO DE EMPLEADO
    // =====================================================

    public Optional<ProfesorDirector>
    buscarPorNumeroEmpleado(
            String numeroEmpleado)
            throws SQLException {

        String numeroNormalizado =
                normalizarNumeroEmpleado(
                        numeroEmpleado
                );

        if (numeroNormalizado == null) {

            throw new IllegalArgumentException(
                    "El número de empleado es obligatorio "
                            + "para realizar la búsqueda."
            );
        }

        return profesorDAO.buscarPorNumeroEmpleado(
                numeroNormalizado
        );
    }


    // =====================================================
    // LISTAR TODOS LOS PROFESORES
    // =====================================================

    public List<ProfesorDirector> listarProfesores()
            throws SQLException {

        return profesorDAO.listarTodos();
    }


    // =====================================================
    // LISTAR PROFESORES POR ESTADO
    // =====================================================

    public List<ProfesorDirector> listarProfesoresPorEstado(
            boolean estado)
            throws SQLException {

        return profesorDAO.listarPorEstado(
                estado
        );
    }


    // =====================================================
    // LISTAR PROFESORES ACTIVOS
    // =====================================================

    public List<ProfesorDirector> listarProfesoresActivos()
            throws SQLException {

        return listarProfesoresPorEstado(
                ProfesorDirector.ACTIVO
        );
    }


    // =====================================================
    // LISTAR PROFESORES INACTIVOS
    // =====================================================

    public List<ProfesorDirector> listarProfesoresInactivos()
            throws SQLException {

        return listarProfesoresPorEstado(
                ProfesorDirector.INACTIVO
        );
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE CORREO
    // =====================================================

    public boolean existeCorreo(
            String correo)
            throws SQLException {

        return profesorDAO.existeCorreo(
                normalizarCorreo(correo)
        );
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE NUMERO DE EMPLEADO
    // =====================================================

    public boolean existeNumeroEmpleado(
            String numeroEmpleado)
            throws SQLException {

        String numeroNormalizado =
                normalizarNumeroEmpleado(
                        numeroEmpleado
                );

        if (numeroNormalizado == null) {

            return false;
        }

        return profesorDAO.existeNumeroEmpleado(
                numeroNormalizado
        );
    }


    // =====================================================
    // VALIDAR DATOS DEL PROFESOR
    // =====================================================

    public void validarDatosProfesor(
            ProfesorDirector profesor) {

        if (profesor == null) {

            throw new IllegalArgumentException(
                    "Los datos del profesor son obligatorios."
            );
        }

        normalizarNombre(
                profesor.getNombre()
        );

        normalizarCorreo(
                profesor.getCorreo()
        );

        normalizarNumeroEmpleado(
                profesor.getNumeroEmpleado()
        );
    }


    // =====================================================
    // MODIFICAR DATOS DEL PROFESOR
    // =====================================================

    public ProfesorDirector modificarProfesor(
            int idProfesor,
            String nombre,
            String correo,
            String numeroEmpleado)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        String nombreNormalizado =
                normalizarNombre(nombre);

        String correoNormalizado =
                normalizarCorreo(correo);

        String numeroNormalizado =
                normalizarNumeroEmpleado(
                        numeroEmpleado
                );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                ProfesorDirector profesor =
                        obtenerProfesorBloqueado(
                                conexion,
                                idProfesor
                        );

                boolean cambioNombre =
                        !Objects.equals(
                                profesor.getNombre(),
                                nombreNormalizado
                        );

                boolean cambioCorreo =
                        !Objects.equals(
                                profesor.getCorreo(),
                                correoNormalizado
                        );

                boolean cambioNumeroEmpleado =
                        !Objects.equals(
                                profesor.getNumeroEmpleado(),
                                numeroNormalizado
                        );

                // No realizar actualizaciones innecesarias.

                if (!cambioNombre
                        && !cambioCorreo
                        && !cambioNumeroEmpleado) {

                    conexion.commit();

                    return profesor;
                }

                // Validar que el correo no pertenezca
                // a otro usuario.

                if (cambioCorreo
                        && profesorDAO.existeCorreoDuplicado(
                        conexion,
                        correoNormalizado,
                        profesor.getIdUsuario())) {

                    throw new IllegalArgumentException(
                            "El correo electrónico "
                                    + "ya está registrado."
                    );
                }

                // Validar que el número de empleado
                // no pertenezca a otro profesor.

                if (cambioNumeroEmpleado
                        && profesorDAO
                        .existeNumeroEmpleadoDuplicado(
                                conexion,
                                numeroNormalizado,
                                idProfesor)) {

                    throw new IllegalArgumentException(
                            "El número de empleado "
                                    + "ya está registrado."
                    );
                }

                // Actualizar los datos de la tabla usuarios.

                if (cambioNombre || cambioCorreo) {

                    boolean actualizado =
                            profesorDAO.modificarUsuario(
                                    conexion,
                                    profesor.getIdUsuario(),
                                    nombreNormalizado,
                                    correoNormalizado
                            );

                    if (!actualizado) {

                        throw new SQLException(
                                "No se pudieron actualizar "
                                        + "los datos del usuario."
                        );
                    }
                }

                // Actualizar los datos de la tabla profesores.

                if (cambioNumeroEmpleado) {

                    boolean actualizado =
                            profesorDAO.modificarProfesor(
                                    conexion,
                                    idProfesor,
                                    numeroNormalizado
                            );

                    if (!actualizado) {

                        throw new SQLException(
                                "No se pudo actualizar "
                                        + "el número de empleado."
                        );
                    }
                }

                ProfesorDirector resultado =
                        obtenerProfesorActualizado(
                                conexion,
                                idProfesor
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
    // ACTIVAR PROFESOR
    // =====================================================

    public ProfesorDirector activarProfesor(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                ProfesorDirector profesor =
                        obtenerProfesorBloqueado(
                                conexion,
                                idProfesor
                        );

                // Si ya está activo, no modificar el registro.

                if (profesor.estaActivo()) {

                    conexion.commit();

                    return profesor;
                }

                boolean actualizado =
                        profesorDAO.cambiarEstado(
                                conexion,
                                profesor.getIdUsuario(),
                                ProfesorDirector.ACTIVO
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo activar al profesor."
                    );
                }

                ProfesorDirector resultado =
                        obtenerProfesorActualizado(
                                conexion,
                                idProfesor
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
    // DESACTIVAR PROFESOR
    //
    // OPCION A: BLOQUEO ESTRICTO
    //
    // No se permite desactivar profesores con
    // asignaciones docentes PROGRAMADAS o ACTIVAS,
    // incluso cuando estas se encuentren vencidas.
    // =====================================================

    public ProfesorDirector desactivarProfesor(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        try (Connection conexion =
                     ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Bloquear primero el registro del profesor.

                ProfesorDirector profesor =
                        obtenerProfesorBloqueado(
                                conexion,
                                idProfesor
                        );

                // Si ya está inactivo, no realizar cambios.

                if (profesor.estaInactivo()) {

                    conexion.commit();

                    return profesor;
                }

                // NUEVA VALIDACION:
                // Comprobar asignaciones activas o programadas
                // mediante una lectura transaccional.

                if (profesorDAO
                        .tieneAsignacionesDocentesPendientes(
                                conexion,
                                idProfesor)) {

                    throw new IllegalArgumentException(
                            "No se puede desactivar al profesor "
                                    + profesor.getNombre()
                                    + " porque tiene asignaciones "
                                    + "docentes activas o programadas. "
                                    + "Debe finalizar o cancelar "
                                    + "las asignaciones pendientes "
                                    + "antes de continuar."
                    );
                }

                // Cambiar el estado únicamente cuando
                // no existan asignaciones pendientes.

                boolean actualizado =
                        profesorDAO.cambiarEstado(
                                conexion,
                                profesor.getIdUsuario(),
                                ProfesorDirector.INACTIVO
                        );

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo desactivar al profesor."
                    );
                }

                ProfesorDirector resultado =
                        obtenerProfesorActualizado(
                                conexion,
                                idProfesor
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
    // COMPROBAR ASIGNACIONES DOCENTES ACTIVAS
    //
    // Se conserva el comportamiento anterior
    // para mantener la compatibilidad.
    // =====================================================

    public boolean tieneAsignacionesDocentesActivas(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        return profesorDAO.tieneAsignacionesDocentesActivas(
                idProfesor
        );
    }


    // =====================================================
    // NUEVO: COMPROBAR ASIGNACIONES DOCENTES PENDIENTES
    //
    // Detecta asignaciones PROGRAMADAS o ACTIVAS,
    // independientemente de sus fechas.
    // =====================================================

    public boolean tieneAsignacionesDocentesPendientes(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        return profesorDAO
                .tieneAsignacionesDocentesPendientes(
                        idProfesor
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
    // OBTENER PROFESOR ACTUALIZADO
    // =====================================================

    private ProfesorDirector obtenerProfesorActualizado(
            Connection conexion,
            int idProfesor)
            throws SQLException {

        return profesorDAO.buscarPorId(
                conexion,
                idProfesor
        ).orElseThrow(
                () -> new SQLException(
                        "No se pudo recuperar "
                                + "el profesor actualizado."
                )
        );
    }


    // =====================================================
    // NORMALIZAR Y VALIDAR NOMBRE
    // =====================================================

    private String normalizarNombre(
            String nombre) {

        if (nombre == null
                || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del profesor es obligatorio."
            );
        }

        String nombreNormalizado =
                nombre.strip();

        if (nombreNormalizado.length() > MAX_NOMBRE) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar "
                            + MAX_NOMBRE
                            + " caracteres."
            );
        }

        return nombreNormalizado;
    }


    // =====================================================
    // NORMALIZAR Y VALIDAR CORREO
    // =====================================================

    private String normalizarCorreo(
            String correo) {

        if (correo == null
                || correo.isBlank()) {

            throw new IllegalArgumentException(
                    "El correo electrónico es obligatorio."
            );
        }

        String correoNormalizado =
                correo.strip();

        if (correoNormalizado.length() > MAX_CORREO) {

            throw new IllegalArgumentException(
                    "El correo electrónico no puede superar "
                            + MAX_CORREO
                            + " caracteres."
            );
        }

        if (!PATRON_CORREO.matcher(
                correoNormalizado).matches()) {

            throw new IllegalArgumentException(
                    "El formato del correo electrónico "
                            + "no es válido."
            );
        }

        return correoNormalizado;
    }


    // =====================================================
    // NORMALIZAR Y VALIDAR NUMERO DE EMPLEADO
    // =====================================================

    private String normalizarNumeroEmpleado(
            String numeroEmpleado) {

        // El número de empleado es opcional
        // según la estructura oficial de MySQL.

        if (numeroEmpleado == null
                || numeroEmpleado.isBlank()) {

            return null;
        }

        String numeroNormalizado =
                numeroEmpleado.strip();

        if (numeroNormalizado.length()
                > MAX_NUMERO_EMPLEADO) {

            throw new IllegalArgumentException(
                    "El número de empleado no puede superar "
                            + MAX_NUMERO_EMPLEADO
                            + " caracteres."
            );
        }

        return numeroNormalizado;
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