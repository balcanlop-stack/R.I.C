package com.ric.ric.service.profesor;

import com.ric.ric.model.periodos.PeriodoEscolar;
import com.ric.ric.model.profesor.Alumno;
import com.ric.ric.model.profesor.Asistencia;
import com.ric.ric.model.profesor.Grupo;
import com.ric.ric.model.profesor.Materia;
import com.ric.ric.model.profesor.MateriaAsignada;
import com.ric.ric.model.profesor.Profesor;
import com.ric.ric.service.periodos.PeriodoService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Fachada de coordinación del Módulo del Profesor.
 * Reutiliza ProfesorService, GrupoService, MateriaService, AsistenciaService y PeriodoService
 * sin duplicar lógica de otros módulos.
 */
public class DocentePanelService {

    private final ProfesorService profesorService;
    private final GrupoService grupoService;
    private final MateriaService materiaService;
    private final AsistenciaService asistenciaService;
    private final PeriodoService periodoService;

    public DocentePanelService() {
        this.profesorService = new ProfesorService();
        this.grupoService = new GrupoService();
        this.materiaService = new MateriaService();
        this.asistenciaService = new AsistenciaService();
        this.periodoService = new PeriodoService();
    }

    public DocentePanelService(
            ProfesorService profesorService,
            GrupoService grupoService,
            MateriaService materiaService,
            AsistenciaService asistenciaService,
            PeriodoService periodoService) {
        this.profesorService = profesorService;
        this.grupoService = grupoService;
        this.materiaService = materiaService;
        this.asistenciaService = asistenciaService;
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
     * Obtiene la plantilla de pase de lista de un grupo asignado al profesor en una fecha.
     */
    public List<Asistencia> obtenerPaseDeLista(int idProfesor, int idGrupo, LocalDate fecha) throws SQLException {
        return asistenciaService.obtenerPaseDeLista(idProfesor, idGrupo, fecha);
    }

    /**
     * Guarda o actualiza de forma atómica el pase de lista completo de un grupo en una fecha.
     */
    public void registrarPaseDeListaGrupal(
            int idProfesor, int idGrupo, LocalDate fecha, List<Asistencia> registros) throws SQLException {
        asistenciaService.registrarPaseDeListaGrupal(idProfesor, idGrupo, fecha, registros);
    }

    /**
     * Consulta el historial de asistencias de un alumno dentro de un grupo asignado al profesor.
     */
    public List<Asistencia> consultarHistorialAsistenciaAlumno(
            int idProfesor, int idGrupo, int idAlumnoGrupo, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        return asistenciaService.consultarHistorialAlumno(idProfesor, idGrupo, idAlumnoGrupo, fechaInicio, fechaFin);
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