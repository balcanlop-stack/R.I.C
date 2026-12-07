package com.ric.ric.service.director;

import com.ric.ric.dao.director.MateriaDirectorDAO;
import com.ric.ric.model.director.MateriaDirector;

import java.sql.SQLException;

import java.util.List;
import java.util.Optional;

public class MateriaDirectorService {

    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private final MateriaDirectorDAO materiaDAO;


    // =====================================================
    // CONSTANTES DE VALIDACION
    // =====================================================

    private static final int MAX_NOMBRE = 100;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public MateriaDirectorService() {

        this.materiaDAO =
                new MateriaDirectorDAO();
    }

    public MateriaDirectorService(
            MateriaDirectorDAO materiaDAO) {

        if (materiaDAO == null) {

            throw new IllegalArgumentException(
                    "El DAO de materias no puede ser nulo."
            );
        }

        this.materiaDAO = materiaDAO;
    }


    // =====================================================
    // BUSCAR MATERIA POR ID
    // =====================================================

    public Optional<MateriaDirector> buscarPorId(
            int idMateria)
            throws SQLException {

        validarId(
                idMateria,
                "materia"
        );

        return materiaDAO.buscarPorId(
                idMateria
        );
    }


    // =====================================================
    // BUSCAR MATERIA POR NOMBRE
    // =====================================================

    public Optional<MateriaDirector> buscarPorNombre(
            String nombre)
            throws SQLException {

        String nombreNormalizado =
                normalizarNombre(nombre);

        return materiaDAO.buscarPorNombre(
                nombreNormalizado
        );
    }


    // =====================================================
    // LISTAR TODAS LAS MATERIAS
    // =====================================================

    public List<MateriaDirector> listarMaterias()
            throws SQLException {

        return materiaDAO.listarTodos();
    }


    // =====================================================
    // LISTAR MATERIAS POR ESTADO
    // =====================================================

    public List<MateriaDirector> listarMateriasPorEstado(
            boolean estado)
            throws SQLException {

        return materiaDAO.listarPorEstado(
                estado
        );
    }


    // =====================================================
    // LISTAR MATERIAS ACTIVAS
    // =====================================================

    public List<MateriaDirector> listarMateriasActivas()
            throws SQLException {

        return listarMateriasPorEstado(
                MateriaDirector.ACTIVA
        );
    }


    // =====================================================
    // LISTAR MATERIAS INACTIVAS
    // =====================================================

    public List<MateriaDirector> listarMateriasInactivas()
            throws SQLException {

        return listarMateriasPorEstado(
                MateriaDirector.INACTIVA
        );
    }


    // =====================================================
    // LISTAR MATERIAS POR USUARIO RESPONSABLE
    // DEL REGISTRO
    // =====================================================

    public List<MateriaDirector>
    listarMateriasPorUsuarioRegistro(
            int idUsuarioRegistro)
            throws SQLException {

        validarId(
                idUsuarioRegistro,
                "usuario"
        );

        return materiaDAO.listarPorUsuarioRegistro(
                idUsuarioRegistro
        );
    }


    // =====================================================
    // COMPROBAR EXISTENCIA DE UNA MATERIA
    // =====================================================

    public boolean existeMateria(
            int idMateria)
            throws SQLException {

        validarId(
                idMateria,
                "materia"
        );

        return materiaDAO.existeMateria(
                idMateria
        );
    }


    // =====================================================
    // OBTENER Y VALIDAR UNA MATERIA ACTIVA
    // =====================================================

    public MateriaDirector obtenerMateriaActiva(
            int idMateria)
            throws SQLException {

        validarId(
                idMateria,
                "materia"
        );

        MateriaDirector materia =
                materiaDAO.buscarPorId(
                                idMateria
                        )
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "No existe una materia "
                                                + "con el ID: "
                                                + idMateria
                                )
                        );

        if (materia.estaInactiva()) {

            throw new IllegalArgumentException(
                    "La materia "
                            + materia.getNombre()
                            + " se encuentra inactiva."
            );
        }

        return materia;
    }


    // =====================================================
    // VALIDAR Y NORMALIZAR NOMBRE
    // =====================================================

    private String normalizarNombre(
            String nombre) {

        if (nombre == null
                || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la materia es obligatorio."
            );
        }

        String nombreNormalizado =
                nombre.strip();

        if (nombreNormalizado.length()
                > MAX_NOMBRE) {

            throw new IllegalArgumentException(
                    "El nombre de la materia no puede "
                            + "superar los 100 caracteres."
            );
        }

        return nombreNormalizado;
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
}