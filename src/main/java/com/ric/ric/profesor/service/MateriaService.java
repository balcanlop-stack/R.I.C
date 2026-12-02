package com.ric.ric.profesor.service;

import com.ric.ric.profesor.dao.GrupoDAO;
import com.ric.ric.profesor.dao.MateriaDAO;
import com.ric.ric.profesor.model.Materia;
import com.ric.ric.profesor.model.MateriaAsignada;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class MateriaService {

    private final MateriaDAO materiaDAO;
    private final GrupoDAO grupoDAO;

    public MateriaService() {
        this.materiaDAO = new MateriaDAO();
        this.grupoDAO = new GrupoDAO();
    }

    public MateriaService(MateriaDAO materiaDAO, GrupoDAO grupoDAO) {
        this.materiaDAO = materiaDAO;
        this.grupoDAO = grupoDAO;
    }

    /**
     * Consulta las materias activas del catálogo general.
     */
    public List<Materia> obtenerCatalogoActivo(Connection conn) throws SQLException {
        validarConexion(conn);
        return materiaDAO.listarCatalogoActivo(conn);
    }

    /**
     * Registra una nueva materia en el catálogo general (materias).
     * No la asigna a grupos: las asignaciones las realiza únicamente el director.
     */
    public Materia registrarNuevaMateriaEnCatalogo(Connection conn, String nombre, String descripcion, int idUsuarioProfesor) throws SQLException {
        validarConexion(conn);
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la materia es obligatorio.");
        }
        String nombreLimpio = nombre.trim();
        if (nombreLimpio.length() > 100) {
            throw new IllegalArgumentException("El nombre de la materia no puede exceder los 100 caracteres.");
        }
        if (descripcion != null && descripcion.trim().length() > 255) {
            throw new IllegalArgumentException("La descripción no puede exceder los 255 caracteres.");
        }
        if (idUsuarioProfesor <= 0) {
            throw new IllegalArgumentException("El usuario que registra la materia no es válido.");
        }

        if (!materiaDAO.esUsuarioProfesorActivo(conn, idUsuarioProfesor)) {
            throw new SecurityException("Solo un usuario activo con rol PROFESOR puede registrar materias en el catálogo.");
        }

        if (materiaDAO.existeMateriaPorNombre(conn, nombreLimpio)) {
            throw new IllegalStateException("Ya existe una materia registrada con el nombre: " + nombreLimpio);
        }

        Materia nueva = new Materia(0, nombreLimpio, descripcion, idUsuarioProfesor, true);
        materiaDAO.registrarMateriaEnCatalogo(conn, nueva);
        return nueva;
    }

    /**
     * Consulta las materias activas que el director asignó al profesor para un grupo específico.
     */
    public List<MateriaAsignada> obtenerMateriasAsignadasPorGrupo(Connection conn, int idProfesor, int idGrupo) throws SQLException {
        validarConexion(conn);
        if (idProfesor <= 0 || idGrupo <= 0) {
            throw new IllegalArgumentException("Los identificadores de profesor y grupo deben ser válidos.");
        }

        if (!grupoDAO.perteneceGrupoAProfesor(conn, idProfesor, idGrupo)) {
            throw new SecurityException("El grupo seleccionado no está asignado actualmente al profesor.");
        }

        return materiaDAO.listarMateriasAsignadasPorGrupo(conn, idProfesor, idGrupo);
    }

    /**
     * Verifica que una materia asignada pertenezca activamente al profesor antes de operar
     * sus criterios de evaluación, ponderaciones, actividades o asistencias.
     */
    public void validarAccesoAMateriaAsignada(Connection conn, int idProfesor, int idMateriaAsignada) throws SQLException {
        validarConexion(conn);
        if (idProfesor <= 0 || idMateriaAsignada <= 0) {
            throw new IllegalArgumentException("Los identificadores de profesor y materia asignada deben ser válidos.");
        }

        if (!materiaDAO.perteneceMateriaAsignadaAProfesor(conn, idProfesor, idMateriaAsignada)) {
            throw new SecurityException("La materia seleccionada no está asignada actualmente al profesor.");
        }
    }

    private void validarConexion(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no puede ser nula.");
        }
    }
}