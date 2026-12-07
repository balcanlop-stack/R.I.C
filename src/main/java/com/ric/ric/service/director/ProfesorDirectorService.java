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
    // ATRIBUTOS
    // =====================================================

    private final ProfesorDirectorDAO profesorDAO;


    // =====================================================
    // CONSTANTES DE VALIDACION
    // =====================================================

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

        this.profesorDAO =
                new ProfesorDirectorDAO();
    }

    public ProfesorDirectorService(
            ProfesorDirectorDAO profesorDAO) {

        if (profesorDAO == null) {

            throw new IllegalArgumentException(
                    "El DAO de profesores no puede ser nulo."
            );
        }

        this.profesorDAO = profesorDAO;
    }


    // =====================================================
    // MODIFICAR PROFESOR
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

                ProfesorDirector profesorActual =
                        obtenerProfesorBloqueado(
                                conexion,
                                idProfesor
                        );

                int idUsuario =
                        profesorActual.getIdUsuario();


                // =========================================
                // COMPROBAR CAMBIOS
                // =========================================

                boolean cambioNombre =
                        !Objects.equals(
                                profesorActual.getNombre(),
                                nombreNormalizado
                        );

                boolean cambioCorreo =
                        !Objects.equals(
                                profesorActual.getCorreo(),
                                correoNormalizado
                        );

                boolean cambioNumeroEmpleado =
                        !Objects.equals(
                                profesorActual.getNumeroEmpleado(),
                                numeroNormalizado
                        );


                // Si no existen cambios, se conserva
                // el registro original.

                if (!cambioNombre
                        && !cambioCorreo
                        && !cambioNumeroEmpleado) {

                    conexion.commit();

                    return profesorActual;
                }


                // =========================================
                // VALIDAR CORREO DUPLICADO
                // =========================================

                if (cambioCorreo
                        && profesorDAO.existeCorreoDuplicado(
                        conexion,
                        correoNormalizado,
                        idUsuario)) {

                    throw new IllegalArgumentException(
                            "El correo electrónico ya está "
                                    + "registrado por otro usuario."
                    );
                }


                // =========================================
                // VALIDAR NUMERO DE EMPLEADO DUPLICADO
                // =========================================

                if (cambioNumeroEmpleado
                        && profesorDAO
                        .existeNumeroEmpleadoDuplicado(
                                conexion,
                                numeroNormalizado,
                                idProfesor)) {

                    throw new IllegalArgumentException(
                            "El número de empleado ya está "
                                    + "registrado por otro profesor."
                    );
                }


                // =========================================
                // MODIFICAR TABLA USUARIOS
                // =========================================

                if (cambioNombre || cambioCorreo) {

                    boolean usuarioModificado =
                            profesorDAO.modificarUsuario(
                                    conexion,
                                    idUsuario,
                                    nombreNormalizado,
                                    correoNormalizado
                            );

                    if (!usuarioModificado) {

                        throw new SQLException(
                                "No fue posible modificar "
                                        + "la cuenta del profesor."
                        );
                    }
                }


                // =========================================
                // MODIFICAR TABLA PROFESORES
                // =========================================

                if (cambioNumeroEmpleado) {

                    boolean profesorModificado =
                            profesorDAO.modificarProfesor(
                                    conexion,
                                    idProfesor,
                                    numeroNormalizado
                            );

                    if (!profesorModificado) {

                        throw new SQLException(
                                "No fue posible modificar "
                                        + "los datos laborales "
                                        + "del profesor."
                        );
                    }
                }


                // =========================================
                // RECUPERAR REGISTRO ACTUALIZADO
                // =========================================

                ProfesorDirector profesorActualizado =
                        obtenerProfesorActualizado(
                                conexion,
                                idProfesor
                        );

                conexion.commit();

                return profesorActualizado;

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


                // Si ya está activo, no se realizan cambios.

                if (profesor.estaActivo()) {

                    conexion.commit();

                    return profesor;
                }


                // =========================================
                // ACTIVAR CUENTA
                // =========================================

                boolean activado =
                        profesorDAO.cambiarEstado(
                                conexion,
                                profesor.getIdUsuario(),
                                ProfesorDirector.ACTIVO
                        );

                if (!activado) {

                    throw new SQLException(
                            "No fue posible activar "
                                    + "al profesor."
                    );
                }


                ProfesorDirector profesorActualizado =
                        obtenerProfesorActualizado(
                                conexion,
                                idProfesor
                        );

                conexion.commit();

                return profesorActualizado;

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

                ProfesorDirector profesor =
                        obtenerProfesorBloqueado(
                                conexion,
                                idProfesor
                        );


                // Si ya está inactivo, no se realizan cambios.

                if (profesor.estaInactivo()) {

                    conexion.commit();

                    return profesor;
                }


                // =========================================
                // VALIDAR ASIGNACIONES DOCENTES ACTIVAS
                // OPCION A
                // =========================================

                boolean tieneAsignaciones =
                        profesorDAO
                                .tieneAsignacionesDocentesActivas(
                                        conexion,
                                        idProfesor
                                );

                if (tieneAsignaciones) {

                    throw new IllegalArgumentException(
                            "No se puede desactivar al profesor "
                                    + "porque tiene asignaciones "
                                    + "docentes activas. "
                                    + "Primero deben resolverse "
                                    + "sus asignaciones."
                    );
                }


                // =========================================
                // DESACTIVAR CUENTA
                // =========================================

                boolean desactivado =
                        profesorDAO.cambiarEstado(
                                conexion,
                                profesor.getIdUsuario(),
                                ProfesorDirector.INACTIVO
                        );

                if (!desactivado) {

                    throw new SQLException(
                            "No fue posible desactivar "
                                    + "al profesor."
                    );
                }


                ProfesorDirector profesorActualizado =
                        obtenerProfesorActualizado(
                                conexion,
                                idProfesor
                        );

                conexion.commit();

                return profesorActualizado;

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
    // =====================================================

    public boolean tieneAsignacionesDocentesActivas(
            int idProfesor)
            throws SQLException {

        validarId(
                idProfesor,
                "profesor"
        );

        return profesorDAO
                .tieneAsignacionesDocentesActivas(
                        idProfesor
                );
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

        String correoNormalizado =
                normalizarCorreo(correo);

        return profesorDAO.buscarPorCorreo(
                correoNormalizado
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
                    "Debe proporcionar un número "
                            + "de empleado para realizar la búsqueda."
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

        String correoNormalizado =
                normalizarCorreo(correo);

        return profesorDAO.existeCorreo(
                correoNormalizado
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
    // VALIDAR DATOS ADMINISTRATIVOS DEL PROFESOR
    // =====================================================

    public void validarDatosProfesor(
            ProfesorDirector profesor) {

        if (profesor == null) {

            throw new IllegalArgumentException(
                    "Los datos del profesor "
                            + "no pueden estar vacíos."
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
    // OBTENER PROFESOR BLOQUEADO
    // =====================================================

    private ProfesorDirector obtenerProfesorBloqueado(
            Connection conexion,
            int idProfesor)
            throws SQLException {

        return profesorDAO
                .buscarPorIdParaActualizar(
                        conexion,
                        idProfesor
                )
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "No existe un profesor "
                                        + "con el ID: "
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

        return profesorDAO
                .buscarPorId(
                        conexion,
                        idProfesor
                )
                .orElseThrow(
                        () -> new SQLException(
                                "No fue posible recuperar "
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

        if (nombreNormalizado.length()
                > MAX_NOMBRE) {

            throw new IllegalArgumentException(
                    "El nombre del profesor no puede "
                            + "superar los 100 caracteres."
            );
        }

        return nombreNormalizado;
    }


    // =====================================================
    // VALIDAR Y NORMALIZAR CORREO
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

        if (correoNormalizado.length()
                > MAX_CORREO) {

            throw new IllegalArgumentException(
                    "El correo electrónico no puede "
                            + "superar los 120 caracteres."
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
    // VALIDAR Y NORMALIZAR NUMERO DE EMPLEADO
    // =====================================================

    private String normalizarNumeroEmpleado(
            String numeroEmpleado) {

        // El número de empleado es opcional.

        if (numeroEmpleado == null
                || numeroEmpleado.isBlank()) {

            return null;
        }

        String numeroNormalizado =
                numeroEmpleado.strip();

        if (numeroNormalizado.length()
                > MAX_NUMERO_EMPLEADO) {

            throw new IllegalArgumentException(
                    "El número de empleado no puede "
                            + "superar los 30 caracteres."
            );
        }

        return numeroNormalizado;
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