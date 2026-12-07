package com.ric.ric.service.periodos;

import com.ric.ric.dao.periodos.PeriodoDAO;
import com.ric.ric.dao.periodos.HistorialPeriodoDAO;
import com.ric.ric.database.ConexionDB;
import com.ric.ric.model.periodos.PeriodoEscolar;
import com.ric.ric.model.periodos.HistorialPeriodo;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

public class PeriodoService {

    private final PeriodoDAO periodoDAO;
    private final HistorialPeriodoDAO historialPeriodoDAO;

    public PeriodoService() {
        this.periodoDAO = new PeriodoDAO();
        this.historialPeriodoDAO = new HistorialPeriodoDAO();
    }

    public PeriodoEscolar crearPeriodo(
            PeriodoEscolar periodo,
            int idUsuarioResponsable,
            String motivo) throws SQLException {

        validarDatosCreacion(periodo, idUsuarioResponsable, motivo);

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Comprobar que no existan fechas superpuestas.
                if (periodo.getFechaInicio() != null
                        && periodo.getFechaFin() != null) {

                    periodoDAO.bloquearNivel(
                            conexion,
                            periodo.getIdNivel()
                    );

                    boolean existeSolapamiento =
                            periodoDAO.existeSolapamiento(
                                    conexion,
                                    periodo.getIdNivel(),
                                    periodo.getIdCiclo(),
                                    periodo.getFechaInicio(),
                                    periodo.getFechaFin(),
                                    null
                            );

                    if (existeSolapamiento) {
                        throw new IllegalArgumentException(
                                "Las fechas del periodo se superponen con otro periodo del mismo nivel y ciclo."
                        );
                    }
                }

                // Establecer valores iniciales.
                periodo.setIdUsuarioCreacion(idUsuarioResponsable);
                periodo.setVersionFechaLimite(1);

// Determinar el estado inicial según las fechas.
                if (periodo.getFechaInicio() != null
                        && periodo.getFechaFin() != null
                        && periodo.getFechaLimiteCaptura() != null) {

                    if (periodo.getFechaInicio().isAfter(LocalDate.now())) {
                        periodo.setEstado(PeriodoEscolar.Estado.PROGRAMADO);
                    } else {
                        periodo.setEstado(PeriodoEscolar.Estado.ABIERTO);
                    }

                } else {
                    periodo.setEstado(PeriodoEscolar.Estado.PLANIFICADO);
                }

                // Guardar el periodo.
                periodoDAO.guardar(conexion, periodo);

                // Crear el registro del historial.
                HistorialPeriodo historial = new HistorialPeriodo();

                historial.setIdPeriodo(periodo.getIdPeriodo());
                historial.setTipoMovimiento(
                        HistorialPeriodo.TipoMovimiento.CREACION
                );

                historial.setNombreAnterior(null);
                historial.setNombreNuevo(periodo.getNombre());

                historial.setEstadoAnterior(null);
                historial.setEstadoNuevo(periodo.getEstado());

                historial.setMotivo(motivo.trim());

                historial.setIdUsuarioResponsable(idUsuarioResponsable);
                historial.setOrigenMovimiento(
                        HistorialPeriodo.OrigenMovimiento.DIRECTOR
                );

                // Guardar historial dentro de la misma transacción.
                historialPeriodoDAO.guardar(conexion, historial);

                conexion.commit();

                return periodo;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException argumentException) {
                    throw argumentException;
                }

                throw new SQLException(
                        "No fue posible crear el periodo escolar.",
                        e
                );
            }
        }
    }

    private void validarDatosCreacion(
            PeriodoEscolar periodo,
            int idUsuarioResponsable,
            String motivo) {

        if (periodo == null) {
            throw new IllegalArgumentException(
                    "El periodo no puede ser nulo."
            );
        }

        if (periodo.getIdNivel() == null || periodo.getIdNivel() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un nivel educativo válido."
            );
        }

        if (periodo.getIdCiclo() == null || periodo.getIdCiclo() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un ciclo escolar válido."
            );
        }

        if (periodo.getNumeroPeriodo() == null
                || periodo.getNumeroPeriodo() <= 0) {
            throw new IllegalArgumentException(
                    "El número del periodo debe ser positivo."
            );
        }

        if (periodo.getNombre() == null
                || periodo.getNombre().isBlank()
                || periodo.getNombre().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre debe contener entre 1 y 100 caracteres."
            );
        }

        if (periodo.getFechaInicio() != null
                && periodo.getFechaFin() != null
                && periodo.getFechaFin().isBefore(periodo.getFechaInicio())) {

            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio."
            );
        }

        if (periodo.getFechaLimiteCaptura() != null
                && periodo.getFechaInicio() != null
                && periodo.getFechaLimiteCaptura()
                .isBefore(periodo.getFechaInicio())) {

            throw new IllegalArgumentException(
                    "La fecha límite de captura no puede ser anterior a la fecha de inicio."
            );
        }

        if (idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException(
                    "El usuario responsable no es válido."
            );
        }

        if (motivo == null || motivo.isBlank() || motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio y no debe superar los 500 caracteres."
            );
        }

        if (periodo.getFechaInicio() == null
                && periodo.getFechaFin() != null) {

            throw new IllegalArgumentException(
                    "No se puede establecer una fecha de fin sin una fecha de inicio."
            );
        }

        if (periodo.getFechaInicio() == null
                && periodo.getFechaLimiteCaptura() != null) {

            throw new IllegalArgumentException(
                    "No se puede establecer una fecha límite de captura sin una fecha de inicio."
            );
        }
    }

    public Optional<PeriodoEscolar> buscarPorId(int idPeriodo)
            throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del periodo no es válido."
            );
        }

        return periodoDAO.buscarPorId(idPeriodo);
    }

    public List<PeriodoEscolar> listarTodos() throws SQLException {
        return periodoDAO.listarTodos();
    }

    public List<PeriodoEscolar> buscarPorNivelYCiclo(
            int idNivel, int idCiclo) throws SQLException {

        if (idNivel <= 0 || idCiclo <= 0) {
            throw new IllegalArgumentException(
                    "El nivel educativo y el ciclo escolar deben ser válidos."
            );
        }

        return periodoDAO.buscarPorNivelYCiclo(idNivel, idCiclo);
    }

    public PeriodoEscolar modificarNombre(
            int idPeriodo,
            String nuevoNombre,
            int idUsuarioResponsable,
            String motivo) throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException("ID de periodo inválido.");
        }

        if (nuevoNombre == null || nuevoNombre.isBlank()
                || nuevoNombre.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre debe contener entre 1 y 100 caracteres."
            );
        }

        if (idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException("Usuario responsable inválido.");
        }

        if (motivo == null || motivo.isBlank()
                || motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio y no debe superar los 500 caracteres."
            );
        }

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                PeriodoEscolar periodo = periodoDAO
                        .buscarPorIdParaActualizar(conexion, idPeriodo)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró el periodo solicitado."
                        ));

                if (periodo.getEstado() == PeriodoEscolar.Estado.ELIMINADO) {
                    throw new IllegalArgumentException(
                            "No se puede modificar un periodo eliminado."
                    );
                }

                String nombreAnterior = periodo.getNombre();
                String nombreNuevo = nuevoNombre.trim();

                if (nombreAnterior.equals(nombreNuevo)) {
                    throw new IllegalArgumentException(
                            "El nuevo nombre debe ser diferente al actual."
                    );
                }

                boolean actualizado = periodoDAO.actualizarNombre(
                        conexion,
                        idPeriodo,
                        nombreNuevo
                );

                if (!actualizado) {
                    throw new SQLException(
                            "No fue posible actualizar el nombre del periodo."
                    );
                }

                HistorialPeriodo historial = new HistorialPeriodo();

                historial.setIdPeriodo(idPeriodo);
                historial.setTipoMovimiento(
                        HistorialPeriodo.TipoMovimiento.MODIFICACION_NOMBRE
                );

                historial.setNombreAnterior(nombreAnterior);
                historial.setNombreNuevo(nombreNuevo);

                historial.setEstadoAnterior(periodo.getEstado());
                historial.setEstadoNuevo(periodo.getEstado());

                historial.setMotivo(motivo.trim());

                historial.setIdUsuarioResponsable(idUsuarioResponsable);
                historial.setOrigenMovimiento(
                        HistorialPeriodo.OrigenMovimiento.DIRECTOR
                );

                historialPeriodoDAO.guardar(conexion, historial);

                conexion.commit();

                periodo.setNombre(nombreNuevo);

                return periodo;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException argumentException) {
                    throw argumentException;
                }

                throw new SQLException(
                        "Error al modificar el nombre del periodo.",
                        e
                );
            }
        }
    }

    public PeriodoEscolar modificarFechas(
            int idPeriodo,
            LocalDate nuevaFechaInicio,
            LocalDate nuevaFechaFin,
            LocalDate nuevaFechaLimite,
            int idUsuarioResponsable,
            String motivo) throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException("ID de periodo inválido.");
        }

        if (idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException("Usuario responsable inválido.");
        }

        if (motivo == null || motivo.isBlank()
                || motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio y no debe superar los 500 caracteres."
            );
        }

        validarFechas(nuevaFechaInicio, nuevaFechaFin, nuevaFechaLimite);

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                PeriodoEscolar periodo = periodoDAO
                        .buscarPorIdParaActualizar(conexion, idPeriodo)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró el periodo solicitado."
                        ));

                if (periodo.getEstado() == PeriodoEscolar.Estado.ELIMINADO) {
                    throw new IllegalArgumentException(
                            "No se puede modificar un periodo eliminado."
                    );
                }

                // Los periodos que ya fueron programados deben conservar
                // sus tres fechas completas.
                if (periodo.getEstado() != PeriodoEscolar.Estado.PLANIFICADO) {

                    if (nuevaFechaInicio == null
                            || nuevaFechaFin == null
                            || nuevaFechaLimite == null) {

                        throw new IllegalArgumentException(
                                "Los periodos programados, abiertos o cerrados "
                                        + "deben conservar las tres fechas completas."
                        );
                    }
                }

                // Los periodos ABIERTO deben modificar su fecha límite
                // exclusivamente mediante ampliarFechaLimite().
                if (periodo.getEstado() == PeriodoEscolar.Estado.ABIERTO
                        && !nuevaFechaLimite.equals(periodo.getFechaLimiteCaptura())) {

                    throw new IllegalArgumentException(
                            "La fecha límite de un periodo ABIERTO debe modificarse "
                                    + "mediante la operación de ampliación de plazo."
                    );
                }

                if (nuevaFechaInicio != null && nuevaFechaFin != null) {

                    periodoDAO.bloquearNivel(
                            conexion,
                            periodo.getIdNivel()
                    );

                    boolean existeSolapamiento =
                            periodoDAO.existeSolapamiento(
                                    conexion,
                                    periodo.getIdNivel(),
                                    periodo.getIdCiclo(),
                                    nuevaFechaInicio,
                                    nuevaFechaFin,
                                    idPeriodo
                            );

                    if (existeSolapamiento) {
                        throw new IllegalArgumentException(
                                "Las nuevas fechas se superponen con otro periodo."
                        );
                    }
                }

                LocalDate fechaInicioAnterior = periodo.getFechaInicio();
                LocalDate fechaFinAnterior = periodo.getFechaFin();
                LocalDate fechaLimiteAnterior = periodo.getFechaLimiteCaptura();

                boolean actualizado = periodoDAO.actualizarFechas(
                        conexion,
                        idPeriodo,
                        nuevaFechaInicio,
                        nuevaFechaFin,
                        nuevaFechaLimite
                );

                if (!actualizado) {
                    throw new SQLException(
                            "No fue posible actualizar las fechas del periodo."
                    );
                }

                HistorialPeriodo historial = new HistorialPeriodo();

                historial.setIdPeriodo(idPeriodo);
                historial.setTipoMovimiento(
                        HistorialPeriodo.TipoMovimiento.MODIFICACION_FECHAS
                );

                historial.setFechaInicioAnterior(fechaInicioAnterior);
                historial.setFechaInicioNueva(nuevaFechaInicio);

                historial.setFechaFinAnterior(fechaFinAnterior);
                historial.setFechaFinNueva(nuevaFechaFin);

                historial.setFechaLimiteAnterior(fechaLimiteAnterior);
                historial.setFechaLimiteNueva(nuevaFechaLimite);

                historial.setEstadoAnterior(periodo.getEstado());
                historial.setEstadoNuevo(periodo.getEstado());

                historial.setMotivo(motivo.trim());

                historial.setIdUsuarioResponsable(idUsuarioResponsable);
                historial.setOrigenMovimiento(
                        HistorialPeriodo.OrigenMovimiento.DIRECTOR
                );

                historialPeriodoDAO.guardar(conexion, historial);

                conexion.commit();

                periodo.setFechaInicio(nuevaFechaInicio);
                periodo.setFechaFin(nuevaFechaFin);
                periodo.setFechaLimiteCaptura(nuevaFechaLimite);

                return periodo;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException argumentException) {
                    throw argumentException;
                }

                throw new SQLException(
                        "Error al modificar las fechas del periodo.",
                        e
                );
            }
        }
    }

    public PeriodoEscolar programarPeriodo(
            int idPeriodo,
            int idUsuarioResponsable,
            String motivo) throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException("ID de periodo inválido.");
        }

        if (idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException("Usuario responsable inválido.");
        }

        if (motivo == null || motivo.isBlank()
                || motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio y no debe superar los 500 caracteres."
            );
        }

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // Buscar y bloquear el periodo.
                PeriodoEscolar periodo = periodoDAO
                        .buscarPorIdParaActualizar(conexion, idPeriodo)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró el periodo solicitado."
                        ));

                // Solo se pueden programar periodos PLANIFICADOS.
                if (periodo.getEstado() != PeriodoEscolar.Estado.PLANIFICADO) {
                    throw new IllegalArgumentException(
                            "Solamente se pueden programar periodos PLANIFICADOS."
                    );
                }

                // Comprobar que las tres fechas estén completas.
                if (periodo.getFechaInicio() == null
                        || periodo.getFechaFin() == null
                        || periodo.getFechaLimiteCaptura() == null) {

                    throw new IllegalArgumentException(
                            "El periodo debe tener las tres fechas completas para programarse."
                    );
                }

                if (periodo.getFechaInicio().isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "No se puede reabrir un periodo antes de su fecha de inicio."
                    );
                }

                // Validar nuevamente las fechas.
                validarFechas(
                        periodo.getFechaInicio(),
                        periodo.getFechaFin(),
                        periodo.getFechaLimiteCaptura()
                );

                // La fecha de inicio debe ser futura.
                if (!periodo.getFechaInicio().isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "La fecha de inicio debe ser posterior a la fecha actual."
                    );
                }

                periodoDAO.bloquearNivel(
                        conexion,
                        periodo.getIdNivel()
                );

                // Comprobar que no existan fechas superpuestas.
                boolean existeSolapamiento = periodoDAO.existeSolapamiento(
                        conexion,
                        periodo.getIdNivel(),
                        periodo.getIdCiclo(),
                        periodo.getFechaInicio(),
                        periodo.getFechaFin(),
                        idPeriodo
                );

                if (existeSolapamiento) {
                    throw new IllegalArgumentException(
                            "Las fechas del periodo se superponen con otro periodo."
                    );
                }

                // Cambiar el estado a PROGRAMADO.
                boolean actualizado = periodoDAO.actualizarEstado(
                        conexion,
                        idPeriodo,
                        PeriodoEscolar.Estado.PROGRAMADO
                );

                if (!actualizado) {
                    throw new SQLException(
                            "No fue posible programar el periodo."
                    );
                }

                // Registrar el movimiento en el historial.
                HistorialPeriodo historial = new HistorialPeriodo();

                historial.setIdPeriodo(idPeriodo);

                historial.setTipoMovimiento(
                        HistorialPeriodo.TipoMovimiento.MODIFICACION_FECHAS
                );

                historial.setEstadoAnterior(
                        PeriodoEscolar.Estado.PLANIFICADO
                );

                historial.setEstadoNuevo(
                        PeriodoEscolar.Estado.PROGRAMADO
                );

                historial.setMotivo(motivo.trim());

                historial.setIdUsuarioResponsable(idUsuarioResponsable);

                historial.setOrigenMovimiento(
                        HistorialPeriodo.OrigenMovimiento.DIRECTOR
                );

                historialPeriodoDAO.guardar(conexion, historial);

                conexion.commit();

                periodo.setEstado(PeriodoEscolar.Estado.PROGRAMADO);

                return periodo;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException argumentException) {
                    throw argumentException;
                }

                throw new SQLException(
                        "Error al programar el periodo escolar.",
                        e
                );
            }
        }
    }

    private void validarFechas(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            LocalDate fechaLimite) {

        if (fechaInicio == null && fechaFin != null) {
            throw new IllegalArgumentException(
                    "No se puede establecer una fecha de fin sin fecha de inicio."
            );
        }

        if (fechaInicio != null && fechaFin != null
                && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio."
            );
        }

        if (fechaLimite != null && fechaInicio != null
                && fechaLimite.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha límite no puede ser anterior a la fecha de inicio."
            );
        }

        if (fechaLimite != null && fechaInicio == null) {
            throw new IllegalArgumentException(
                    "No se puede establecer una fecha límite sin fecha de inicio."
            );
        }


    }

    public PeriodoEscolar ampliarFechaLimite(
            int idPeriodo,
            LocalDate nuevaFechaLimite,
            int idUsuarioResponsable,
            String motivo) throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException("ID de periodo inválido.");
        }

        if (nuevaFechaLimite == null) {
            throw new IllegalArgumentException(
                    "La nueva fecha límite es obligatoria."
            );
        }

        if (idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException(
                    "Usuario responsable inválido."
            );
        }

        if (motivo == null || motivo.isBlank()
                || motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio y no debe superar los 500 caracteres."
            );
        }

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                PeriodoEscolar periodo = periodoDAO
                        .buscarPorIdParaActualizar(conexion, idPeriodo)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró el periodo solicitado."
                        ));

                if (periodo.getEstado() != PeriodoEscolar.Estado.ABIERTO) {
                    throw new IllegalArgumentException(
                            "Solo se puede ampliar el plazo de un periodo ABIERTO."
                    );
                }

                LocalDate fechaAnterior = periodo.getFechaLimiteCaptura();

                if (fechaAnterior == null) {
                    throw new IllegalArgumentException(
                            "El periodo no tiene una fecha límite registrada."
                    );
                }

                if (!nuevaFechaLimite.isAfter(fechaAnterior)) {
                    throw new IllegalArgumentException(
                            "La nueva fecha límite debe ser posterior a la actual."
                    );
                }

                if (periodo.getFechaInicio() != null
                        && nuevaFechaLimite.isBefore(periodo.getFechaInicio())) {
                    throw new IllegalArgumentException(
                            "La fecha límite no puede ser anterior al inicio del periodo."
                    );
                }

                int versionAnterior = periodo.getVersionFechaLimite();
                int nuevaVersion = versionAnterior + 1;

                boolean actualizado = periodoDAO.actualizarFechaLimite(
                        conexion,
                        idPeriodo,
                        nuevaFechaLimite,
                        nuevaVersion
                );

                if (!actualizado) {
                    throw new SQLException(
                            "No fue posible ampliar la fecha límite."
                    );
                }

                HistorialPeriodo historial = new HistorialPeriodo();

                historial.setIdPeriodo(idPeriodo);
                historial.setTipoMovimiento(
                        HistorialPeriodo.TipoMovimiento.MODIFICACION_FECHAS
                );

                historial.setFechaLimiteAnterior(fechaAnterior);
                historial.setFechaLimiteNueva(nuevaFechaLimite);

                historial.setEstadoAnterior(periodo.getEstado());
                historial.setEstadoNuevo(periodo.getEstado());

                historial.setMotivo(motivo.trim());

                historial.setIdUsuarioResponsable(idUsuarioResponsable);
                historial.setOrigenMovimiento(
                        HistorialPeriodo.OrigenMovimiento.DIRECTOR
                );

                historialPeriodoDAO.guardar(conexion, historial);

                conexion.commit();

                periodo.setFechaLimiteCaptura(nuevaFechaLimite);
                periodo.setVersionFechaLimite(nuevaVersion);

                return periodo;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException argumentException) {
                    throw argumentException;
                }

                throw new SQLException(
                        "Error al ampliar la fecha límite de captura.",
                        e
                );
            }
        }
    }

    public int activarPeriodosProgramados() throws SQLException {

        LocalDate fechaActual = LocalDate.now();
        int cantidadActivados = 0;

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                List<PeriodoEscolar> periodos =
                        periodoDAO.buscarProgramadosParaActivar(
                                conexion,
                                fechaActual
                        );

                for (PeriodoEscolar periodo : periodos) {

                    // Bloquear y recuperar el registro actualizado.
                    PeriodoEscolar periodoBloqueado = periodoDAO
                            .buscarPorIdParaActualizar(
                                    conexion,
                                    periodo.getIdPeriodo()
                            )
                            .orElseThrow(() -> new SQLException(
                                    "No se encontró el periodo durante la activación."
                            ));

                    // Comprobar nuevamente el estado y la fecha.
                    if (periodoBloqueado.getEstado()
                            != PeriodoEscolar.Estado.PROGRAMADO) {
                        continue;
                    }

                    if (periodoBloqueado.getFechaInicio() == null
                            || periodoBloqueado.getFechaInicio()
                            .isAfter(fechaActual)) {
                        continue;
                    }

                    if (!periodoBloqueado.tieneFechasCompletas()
                            || periodoBloqueado.getFechaLimiteCaptura() == null) {
                        continue;
                    }

                    boolean actualizado = periodoDAO.actualizarEstado(
                            conexion,
                            periodoBloqueado.getIdPeriodo(),
                            PeriodoEscolar.Estado.ABIERTO
                    );

                    if (!actualizado) {
                        throw new SQLException(
                                "No fue posible activar el periodo."
                        );
                    }

                    HistorialPeriodo historial = new HistorialPeriodo();

                    historial.setIdPeriodo(periodoBloqueado.getIdPeriodo());

                    historial.setTipoMovimiento(
                            HistorialPeriodo.TipoMovimiento.ACTIVACION_AUTOMATICA
                    );

                    historial.setEstadoAnterior(
                            PeriodoEscolar.Estado.PROGRAMADO
                    );

                    historial.setEstadoNuevo(
                            PeriodoEscolar.Estado.ABIERTO
                    );

                    historial.setMotivo(
                            "Activación automática por llegada de la fecha de inicio."
                    );

                    historial.setIdUsuarioResponsable(null);

                    historial.setOrigenMovimiento(
                            HistorialPeriodo.OrigenMovimiento.SISTEMA
                    );

                    historialPeriodoDAO.guardar(conexion, historial);

                    cantidadActivados++;
                }

                conexion.commit();

                return cantidadActivados;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "Error durante la activación automática de periodos.",
                        e
                );
            }
        }
    }

    public PeriodoEscolar cerrarPeriodo(
            int idPeriodo,
            int idUsuarioResponsable,
            String motivo) throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException("ID de periodo inválido.");
        }

        if (idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException("Usuario responsable inválido.");
        }

        if (motivo == null || motivo.isBlank()
                || motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio y no debe superar los 500 caracteres."
            );
        }

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                PeriodoEscolar periodo = periodoDAO
                        .buscarPorIdParaActualizar(conexion, idPeriodo)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró el periodo solicitado."
                        ));

                if (periodo.getEstado() != PeriodoEscolar.Estado.ABIERTO) {
                    throw new IllegalArgumentException(
                            "Solamente se pueden cerrar periodos ABIERTO."
                    );
                }

                boolean actualizado = periodoDAO.actualizarEstado(
                        conexion,
                        idPeriodo,
                        PeriodoEscolar.Estado.CERRADO
                );

                if (!actualizado) {
                    throw new SQLException(
                            "No fue posible cerrar el periodo."
                    );
                }

                HistorialPeriodo historial = new HistorialPeriodo();

                historial.setIdPeriodo(idPeriodo);

                historial.setTipoMovimiento(
                        HistorialPeriodo.TipoMovimiento.CIERRE
                );

                historial.setEstadoAnterior(
                        PeriodoEscolar.Estado.ABIERTO
                );

                historial.setEstadoNuevo(
                        PeriodoEscolar.Estado.CERRADO
                );

                historial.setMotivo(motivo.trim());

                historial.setIdUsuarioResponsable(idUsuarioResponsable);

                historial.setOrigenMovimiento(
                        HistorialPeriodo.OrigenMovimiento.DIRECTOR
                );

                historialPeriodoDAO.guardar(conexion, historial);

                conexion.commit();

                periodo.setEstado(PeriodoEscolar.Estado.CERRADO);

                return periodo;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException argumentException) {
                    throw argumentException;
                }

                throw new SQLException(
                        "Error al cerrar el periodo escolar.",
                        e
                );
            }
        }
    }

    public PeriodoEscolar reabrirPeriodo(
            int idPeriodo,
            int idUsuarioResponsable,
            String motivo) throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException("ID de periodo inválido.");
        }

        if (idUsuarioResponsable <= 0) {
            throw new IllegalArgumentException("Usuario responsable inválido.");
        }

        if (motivo == null || motivo.isBlank()
                || motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "El motivo es obligatorio y no debe superar los 500 caracteres."
            );
        }

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                PeriodoEscolar periodo = periodoDAO
                        .buscarPorIdParaActualizar(conexion, idPeriodo)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró el periodo solicitado."
                        ));

                if (periodo.getEstado() != PeriodoEscolar.Estado.CERRADO) {
                    throw new IllegalArgumentException(
                            "Solamente se pueden reabrir periodos CERRADOS."
                    );
                }

                if (periodo.getFechaInicio() == null
                        || periodo.getFechaFin() == null
                        || periodo.getFechaLimiteCaptura() == null) {
                    throw new IllegalArgumentException(
                            "El periodo necesita tener todas sus fechas registradas."
                    );
                }

                boolean actualizado = periodoDAO.actualizarEstado(
                        conexion,
                        idPeriodo,
                        PeriodoEscolar.Estado.ABIERTO
                );

                if (!actualizado) {
                    throw new SQLException(
                            "No fue posible reabrir el periodo."
                    );
                }

                HistorialPeriodo historial = new HistorialPeriodo();

                historial.setIdPeriodo(idPeriodo);

                historial.setTipoMovimiento(
                        HistorialPeriodo.TipoMovimiento.REAPERTURA
                );

                historial.setEstadoAnterior(
                        PeriodoEscolar.Estado.CERRADO
                );

                historial.setEstadoNuevo(
                        PeriodoEscolar.Estado.ABIERTO
                );

                historial.setMotivo(motivo.trim());

                historial.setIdUsuarioResponsable(idUsuarioResponsable);

                historial.setOrigenMovimiento(
                        HistorialPeriodo.OrigenMovimiento.DIRECTOR
                );

                historialPeriodoDAO.guardar(conexion, historial);

                conexion.commit();

                periodo.setEstado(PeriodoEscolar.Estado.ABIERTO);

                return periodo;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (e instanceof IllegalArgumentException argumentException) {
                    throw argumentException;
                }

                throw new SQLException(
                        "Error al reabrir el periodo escolar.",
                        e
                );
            }
        }
    }

    public int registrarVencimientos() throws SQLException {

        LocalDate fechaActual = LocalDate.now();
        int cantidadRegistrada = 0;

        try (Connection conexion = ConexionDB.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                List<PeriodoEscolar> periodos =
                        periodoDAO.buscarPeriodosConCapturaVencida(
                                conexion,
                                fechaActual
                        );

                for (PeriodoEscolar periodo : periodos) {

                    PeriodoEscolar periodoBloqueado = periodoDAO
                            .buscarPorIdParaActualizar(
                                    conexion,
                                    periodo.getIdPeriodo()
                            )
                            .orElseThrow(() -> new SQLException(
                                    "No se encontró el periodo durante la revisión."
                            ));

                    if (periodoBloqueado.getEstado()
                            != PeriodoEscolar.Estado.ABIERTO) {
                        continue;
                    }

                    LocalDate fechaLimite =
                            periodoBloqueado.getFechaLimiteCaptura();

                    if (fechaLimite == null
                            || !fechaLimite.isBefore(fechaActual)) {
                        continue;
                    }

                    int version = periodoBloqueado.getVersionFechaLimite();

                    // Comprobar si esta versión ya fue registrada.
                    List<HistorialPeriodo> vencimientos =
                            historialPeriodoDAO.buscarPorTipo(
                                    conexion,
                                    periodoBloqueado.getIdPeriodo(),
                                    HistorialPeriodo.TipoMovimiento.VENCIMIENTO_CAPTURA
                            );

                    boolean yaRegistrado = vencimientos.stream()
                            .anyMatch(h ->
                                    h.getVersionFechaLimite() != null
                                            && h.getVersionFechaLimite() == version
                            );

                    if (yaRegistrado) {
                        continue;
                    }

                    HistorialPeriodo historial = new HistorialPeriodo();

                    historial.setIdPeriodo(periodoBloqueado.getIdPeriodo());

                    historial.setTipoMovimiento(
                            HistorialPeriodo.TipoMovimiento.VENCIMIENTO_CAPTURA
                    );

                    historial.setVersionFechaLimite(version);

                    historial.setEstadoAnterior(
                            PeriodoEscolar.Estado.ABIERTO
                    );

                    historial.setEstadoNuevo(
                            PeriodoEscolar.Estado.ABIERTO
                    );

                    historial.setMotivo(
                            "Vencimiento automático de la fecha límite de captura."
                    );

                    historial.setIdUsuarioResponsable(null);

                    historial.setOrigenMovimiento(
                            HistorialPeriodo.OrigenMovimiento.SISTEMA
                    );

                    try {
                        historialPeriodoDAO.guardar(conexion, historial);
                        cantidadRegistrada++;

                    } catch (SQLException e) {

                        if (esVencimientoDuplicado(e)) {
                            continue;
                        }

                        throw e;
                    }
                }

                conexion.commit();

                return cantidadRegistrada;

            } catch (Exception e) {

                conexion.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "Error al registrar los vencimientos de captura.",
                        e
                );
            }
        }
    }

    public boolean permiteCaptura(int idPeriodo) throws SQLException {

        if (idPeriodo <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del periodo no es válido."
            );
        }

        Optional<PeriodoEscolar> resultado =
                periodoDAO.buscarPorId(idPeriodo);

        if (resultado.isEmpty()) {
            return false;
        }

        PeriodoEscolar periodo = resultado.get();

        // El periodo debe estar administrativamente abierto.
        if (periodo.getEstado() != PeriodoEscolar.Estado.ABIERTO) {
            return false;
        }

        // Debe tener una fecha límite registrada.
        if (periodo.getFechaLimiteCaptura() == null) {
            return false;
        }

        // La captura no puede comenzar antes del inicio del periodo.
        if (periodo.getFechaInicio() == null
                || LocalDate.now().isBefore(periodo.getFechaInicio())) {
            return false;
        }

        // La fecha límite es inclusiva.
        return !LocalDate.now().isAfter(
                periodo.getFechaLimiteCaptura()
        );
    }

    private boolean esVencimientoDuplicado(SQLException excepcion) {

        SQLException actual = excepcion;

        while (actual != null) {

            boolean esClaveDuplicada = actual.getErrorCode() == 1062;

            String mensaje = actual.getMessage();

            boolean esRestriccionVencimiento =
                    mensaje != null
                            && mensaje.contains("uq_vencimiento_version");

            if (esClaveDuplicada && esRestriccionVencimiento) {
                return true;
            }

            actual = actual.getNextException();
        }

        return false;
    }

}
