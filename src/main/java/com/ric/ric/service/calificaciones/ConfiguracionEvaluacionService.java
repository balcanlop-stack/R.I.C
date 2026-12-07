
package com.ric.ric.service.calificaciones;

import com.ric.ric.dao.calificaciones.ConfiguracionEvaluacionDAO;
import com.ric.ric.dao.calificaciones.ConfiguracionEvaluacionDAOImpl;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.calificaciones.ConfiguracionEvaluacion;
import com.ric.ric.model.calificaciones.CriterioEvaluacion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ConfiguracionEvaluacionService {

    private static final BigDecimal TOTAL_PONDERACION =
            new BigDecimal("100");

    private final ConfiguracionEvaluacionDAO configuracionDAO;

    public ConfiguracionEvaluacionService() {
        this.configuracionDAO = new ConfiguracionEvaluacionDAOImpl();
    }

    public ConfiguracionEvaluacionService(
            ConfiguracionEvaluacionDAO configuracionDAO) {

        if (configuracionDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de configuraciones es obligatorio.");
        }

        this.configuracionDAO = configuracionDAO;
    }

    /*
     * VALIDA QUE LOS CRITERIOS SUMEN EXACTAMENTE 100%.
     */
    public void validarPonderaciones(
            List<CriterioEvaluacion> criterios) {

        if (criterios == null || criterios.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe existir al menos un criterio de evaluación.");
        }

        BigDecimal suma = BigDecimal.ZERO;
        Set<String> nombresCriterios = new HashSet<>();

        for (CriterioEvaluacion criterio : criterios) {

            if (criterio == null) {
                throw new IllegalArgumentException(
                        "La configuración contiene un criterio inválido.");
            }

            if (criterio.getNombre() == null
                    || criterio.getNombre().isBlank()) {
                throw new IllegalArgumentException(
                        "Todos los criterios deben tener un nombre.");
            }

            String nombreNormalizado =
                    criterio.getNombre().trim().toLowerCase(Locale.ROOT);

            if (!nombresCriterios.add(nombreNormalizado)) {
                throw new IllegalArgumentException(
                        "No puede haber criterios con nombres repetidos.");
            }

            BigDecimal ponderacion = criterio.getPonderacion();

            if (ponderacion == null) {
                throw new IllegalArgumentException(
                        "La ponderación de cada criterio es obligatoria.");
            }

            if (ponderacion.compareTo(BigDecimal.ZERO) < 0
                    || ponderacion.compareTo(TOTAL_PONDERACION) > 0) {
                throw new IllegalArgumentException(
                        "Cada ponderación debe estar entre 0 y 100.");
            }

            suma = suma.add(ponderacion);
        }

        if (suma.compareTo(TOTAL_PONDERACION) != 0) {
            throw new IllegalArgumentException(
                    "Las ponderaciones deben sumar exactamente 100%. "
                            + "Suma actual: " + suma + "%");
        }
    }

    /*
     * VALIDA LOS DATOS GENERALES DE LA CONFIGURACIÓN.
     */
    public void validarConfiguracion(
            ConfiguracionEvaluacion configuracion) {

        if (configuracion == null) {
            throw new IllegalArgumentException(
                    "La configuración de evaluación es obligatoria.");
        }

        validarPonderaciones(configuracion.getCriterios());

        if (configuracion.getIdMateriaAsignada() == null
                || configuracion.getIdMateriaAsignada() <= 0) {
            throw new IllegalArgumentException(
                    "Se requiere una materia asignada válida.");
        }

        if (configuracion.getIdPeriodo() == null
                || configuracion.getIdPeriodo() <= 0) {
            throw new IllegalArgumentException(
                    "Se requiere un periodo válido.");
        }

        if (configuracion.getIdUsuarioCreacion() == null
                || configuracion.getIdUsuarioCreacion() <= 0) {
            throw new IllegalArgumentException(
                    "Se requiere un usuario creador válido.");
        }
    }

    /*
     * CREA UNA CONFIGURACIÓN NUEVA O UNA NUEVA VERSIÓN.
     */
    public ConfiguracionEvaluacion crearConfiguracion(
            ConfiguracionEvaluacion configuracion) {

        validarConfiguracion(configuracion);

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                Long idMateriaAsignada =
                        configuracion.getIdMateriaAsignada();

                Long idPeriodo =
                        configuracion.getIdPeriodo();

                // Bloquea la materia asignada y obtiene
                // el siguiente número de versión.
                int siguienteVersion =
                        configuracionDAO.obtenerSiguienteVersion(
                                conexion,
                                idMateriaAsignada,
                                idPeriodo
                        );

                // Busca la versión que actualmente está vigente.
                ConfiguracionEvaluacion anterior =
                        configuracionDAO.buscarVersionVigente(
                                conexion,
                                idMateriaAsignada,
                                idPeriodo
                        );

                // Conserva la versión anterior como histórica.
                if (anterior != null) {

                    boolean marcada =
                            configuracionDAO.marcarHistorica(
                                    conexion,
                                    anterior.getId()
                            );

                    if (!marcada) {
                        throw new SQLException(
                                "No se pudo marcar la configuración anterior como histórica.");
                    }

                    anterior.finalizarVigencia();
                }

                // Construye la nueva configuración.
                ConfiguracionEvaluacion nueva =
                        new ConfiguracionEvaluacion(
                                null,
                                idMateriaAsignada,
                                idPeriodo,
                                configuracion.getIdUsuarioCreacion(),
                                siguienteVersion,
                                configuracion.getMateria(),
                                configuracion.getGrupo(),
                                configuracion.getCriterios(),
                                configuracion.getProfesorResponsable(),
                                LocalDateTime.now(),
                                true
                        );

                // Guarda la configuración y sus criterios
                // utilizando la misma conexión.
                configuracionDAO.guardar(conexion, nueva);

                // Confirma los cambios.
                conexion.commit();

                return nueva;

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Error al crear la configuración de evaluación.", e);
        }
    }

    /*
     * CONSULTA LAS VERSIONES DE UNA MATERIA ASIGNADA.
     */
    public List<ConfiguracionEvaluacion> obtenerVersiones(
            Long idMateriaAsignada,
            Long idPeriodo) {

        if (idMateriaAsignada == null || idMateriaAsignada <= 0
                || idPeriodo == null || idPeriodo <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores de materia y periodo son inválidos.");
        }

        return configuracionDAO.buscarVersiones(
                idMateriaAsignada,
                idPeriodo
        );
    }

    /*
     * CONSULTA LA CONFIGURACIÓN VIGENTE.
     */
    public ConfiguracionEvaluacion obtenerConfiguracionVigente(
            Long idMateriaAsignada,
            Long idPeriodo) {

        if (idMateriaAsignada == null || idMateriaAsignada <= 0
                || idPeriodo == null || idPeriodo <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores de materia y periodo son inválidos.");
        }

        return configuracionDAO.buscarVersionVigente(
                idMateriaAsignada,
                idPeriodo
        );
    }
}
