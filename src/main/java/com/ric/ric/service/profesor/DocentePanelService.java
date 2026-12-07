package com.ric.ric.service.profesor;

import com.ric.ric.model.periodos.PeriodoEscolar;
import com.ric.ric.model.profesor.Alumno;
import com.ric.ric.model.profesor.Grupo;
import com.ric.ric.model.profesor.Materia;
import com.ric.ric.model.profesor.MateriaAsignada;
import com.ric.ric.model.profesor.Profesor;
import com.ric.ric.service.periodos.PeriodoService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Fachada de coordinación del Módulo del Profesor.
 * Reutiliza ProfesorService, GrupoService, MateriaService y PeriodoService
 * sin duplicar lógica de otros módulos.
 */
public class DocentePanelService {

    private final ProfesorService profesorService;
    private final GrupoService grupoService;
    private final MateriaService materiaService;
    private final PeriodoService periodoService;

    public DocentePanelService() {
        this.profesorService = new ProfesorService();
        this.grupoService = new GrupoService();
        this.materiaService = new MateriaService();
        this.periodoService = new PeriodoService();
    }

    public DocentePanelService(
            ProfesorService profesorService,
            GrupoService grupoService,
            MateriaService materiaService,
            PeriodoService periodoService) {
        this.profesorService = profesorService;
        this.grupoService = grupoService;
        this.materiaService = materiaService;
        this.periodoService = periodoService;
    }

    /**
     * Resuelve el perfil activo del profesor a partir del id_usuario autenticado.
     */
    public Profesor iniciarContextoDocente(int idUsuario) throws SQLException {
        return profesorService.obtenerPerfilPorUsuario(idUsuario);
    }

    /**
     * Obtiene los grupos activos asignados al profesor.
     */
    public List<Grupo> obtenerGruposAsignados(int idProfesor) throws SQLException {
        return grupoService.obtenerGruposPorProfesor(idProfesor);
    }

    /**
     * Obtiene la lista oficial de alumnos de un grupo asignado al profesor.
     */
    public List<Alumno> obtenerAlumnosDeGrupo(int idProfesor, int idGrupo) throws SQLException {
        return grupoService.obtenerAlumnosPorGrupo(idProfesor, idGrupo);
    }

    /**
     * Obtiene las materias activas asignadas al profesor en un grupo.
     */
    public List<MateriaAsignada> obtenerMateriasDeGrupo(int idProfesor, int idGrupo) throws SQLException {
        return materiaService.obtenerMateriasAsignadasPorGrupo(idProfesor, idGrupo);
    }

    /**
     * Registra una nueva materia en el catálogo general (sin asignarla a grupos).
     */
    public Materia registrarMateriaEnCatalogo(String nombre, String descripcion, int idUsuarioProfesor) throws SQLException {
        return materiaService.registrarNuevaMateriaEnCatalogo(nombre, descripcion, idUsuarioProfesor);
    }

    /**
     * Valida que el profesor tenga asignada la materia y que el periodo escolar
     * esté abierto y vigente para captura ordinaria.
     */
    public void validarOperacionAcademicaEnPeriodo(int idProfesor, int idMateriaAsignada, int idPeriodo) throws SQLException {
        profesorService.obtenerPerfilPorId(idProfesor);
        materiaService.validarAccesoAMateriaAsignada(idProfesor, idMateriaAsignada);

        if (!periodoService.permiteCaptura(idPeriodo)) {
            throw new IllegalStateException(
                    "El periodo escolar seleccionado no está abierto o su fecha límite de captura ya venció."
            );
        }
    }

    /**
     * Obtiene los periodos escolares disponibles para el nivel y ciclo indicados
     * (excluyendo los eliminados).
     */
    public List<PeriodoEscolar> obtenerPeriodosPorNivelYCiclo(int idNivel, int idCiclo) throws SQLException {
        return periodoService.buscarPorNivelYCiclo(idNivel, idCiclo).stream()
                .filter(p -> p.getEstado() != PeriodoEscolar.Estado.ELIMINADO)
                .toList();
    }

    /**
     * Busca el periodo actualmente abierto (si existe) dentro de un nivel y ciclo.
     */
    public Optional<PeriodoEscolar> obtenerPeriodoAbierto(int idNivel, int idCiclo) throws SQLException {
        return periodoService.buscarPorNivelYCiclo(idNivel, idCiclo).stream()
                .filter(p -> p.getEstado() == PeriodoEscolar.Estado.ABIERTO)
                .findFirst();
    }
}