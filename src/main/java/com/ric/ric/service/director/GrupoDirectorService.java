package com.ric.ric.service.director;

import com.ric.ric.dao.director.GrupoDirectorDAO;
import com.ric.ric.model.director.GrupoDirector;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class GrupoDirectorService {

    private final GrupoDirectorDAO grupoDAO;

    // Límite establecido en la base de datos
    private static final int MAX_NOMBRE = 20;


    // =====================================================
    // CONSTRUCTORES
    // =====================================================

    public GrupoDirectorService() {
        this.grupoDAO = new GrupoDirectorDAO();
    }

    public GrupoDirectorService(GrupoDirectorDAO grupoDAO) {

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

    public GrupoDirector registrarGrupo(GrupoDirector grupo)
            throws SQLException {

        // Validar los datos proporcionados
        validarGrupo(grupo);

        // Normalizar el nombre
        grupo.setNombre(grupo.getNombre().trim());

        // Comprobar que el grado exista
        if (!grupoDAO.existeGrado(grupo.getIdGrado())) {
            throw new IllegalArgumentException(
                    "El grado seleccionado no existe."
            );
        }

        // Comprobar que el ciclo escolar exista
        if (!grupoDAO.existeCiclo(grupo.getIdCiclo())) {
            throw new IllegalArgumentException(
                    "El ciclo escolar seleccionado no existe."
            );
        }

        // Comprobar que no exista un grupo duplicado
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

        // Todo grupo nuevo se registra como activo
        grupo.setEstado(GrupoDirector.ACTIVO);

        return grupoDAO.guardar(grupo);
    }


    // =====================================================
    // BUSCAR GRUPO POR ID
    // =====================================================

    public Optional<GrupoDirector> buscarPorId(int idGrupo)
            throws SQLException {

        validarId(idGrupo, "grupo");

        return grupoDAO.buscarPorId(idGrupo);
    }


    // =====================================================
    // BUSCAR GRUPO POR NOMBRE, GRADO Y CICLO
    // =====================================================

    public Optional<GrupoDirector> buscarPorNombreGradoCiclo(
            String nombre,
            int idGrado,
            int idCiclo) throws SQLException {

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
    // LISTAR GRUPOS POR CICLO ESCOLAR
    // =====================================================

    public List<GrupoDirector> listarGruposPorCiclo(int idCiclo)
            throws SQLException {

        validarId(idCiclo, "ciclo escolar");

        return grupoDAO.listarPorCiclo(idCiclo);
    }


    // =====================================================
    // LISTAR GRUPOS POR GRADO
    // =====================================================

    public List<GrupoDirector> listarGruposPorGrado(int idGrado)
            throws SQLException {

        validarId(idGrado, "grado");

        return grupoDAO.listarPorGrado(idGrado);
    }


    // =====================================================
    // LISTAR GRUPOS POR ESTADO
    // =====================================================

    public List<GrupoDirector> listarGruposPorEstado(
            boolean estado) throws SQLException {

        return grupoDAO.listarPorEstado(estado);
    }


    // =====================================================
    // LISTAR GRUPOS ACTIVOS
    // =====================================================

    public List<GrupoDirector> listarGruposActivos()
            throws SQLException {

        return listarGruposPorEstado(GrupoDirector.ACTIVO);
    }


    // =====================================================
    // LISTAR GRUPOS INACTIVOS
    // =====================================================

    public List<GrupoDirector> listarGruposInactivos()
            throws SQLException {

        return listarGruposPorEstado(GrupoDirector.INACTIVO);
    }


    // =====================================================
    // VALIDAR GRUPO
    // =====================================================

    private void validarGrupo(GrupoDirector grupo) {

        if (grupo == null) {
            throw new IllegalArgumentException(
                    "Los datos del grupo no pueden estar vacíos."
            );
        }

        validarNombre(grupo.getNombre());
        validarId(grupo.getIdGrado(), "grado");
        validarId(grupo.getIdCiclo(), "ciclo escolar");
    }


    // =====================================================
    // VALIDAR NOMBRE
    // =====================================================

    private void validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del grupo es obligatorio."
            );
        }

        if (nombre.trim().length() > MAX_NOMBRE) {
            throw new IllegalArgumentException(
                    "El nombre del grupo no puede superar "
                            + "los 20 caracteres."
            );
        }
    }


    // =====================================================
    // VALIDAR IDENTIFICADORES
    // =====================================================

    private void validarId(int id, String entidad) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El ID de " + entidad
                            + " debe ser mayor que cero."
            );
        }
    }
}