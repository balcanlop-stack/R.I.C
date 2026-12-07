package com.ric.ric.controller.director;

import com.ric.ric.model.director.AsignacionDocenteDirector;
import com.ric.ric.model.director.ProfesorDirector;
import com.ric.ric.model.director.GrupoDirector;

import com.ric.ric.service.director.AsignacionDocenteDirectorService;
import com.ric.ric.service.director.ProfesorDirectorService;
import com.ric.ric.service.director.GrupoDirectorService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import java.util.logging.Level;
import java.util.logging.Logger;

public class AsignacionDocenteDirectorController {

    // =====================================================
    // SERVICES Y CONSTANTES
    // =====================================================

    private final AsignacionDocenteDirectorService
            asignacionService =
            new AsignacionDocenteDirectorService();

    private final ProfesorDirectorService profesorService =
            new ProfesorDirectorService();

    private final GrupoDirectorService grupoService =
            new GrupoDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    AsignacionDocenteDirectorController.class.getName()
            );

    private static final String TODAS = "Todas";
    private static final String PROGRAMADAS = "Programadas";
    private static final String ACTIVAS = "Activas";
    private static final String INACTIVAS = "Inactivas";
    private static final String CANCELADAS = "Canceladas";
    private static final String VIGENTES = "Vigentes";


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;

    private boolean actualizandoComponentes;


    // =====================================================
    // COMPONENTES DEL FORMULARIO
    // =====================================================

    @FXML
    private ComboBox<ProfesorDirector> cmbProfesor;

    @FXML
    private ComboBox<GrupoDirector> cmbGrupo;

    @FXML
    private DatePicker dpFechaAsignacion;

    @FXML
    private DatePicker dpFechaFin;

    @FXML
    private DatePicker dpFechaFinalizacion;


    // =====================================================
    // COMPONENTES DE FILTROS
    // =====================================================

    @FXML
    private ComboBox<ProfesorDirector> cmbFiltrarProfesor;

    @FXML
    private ComboBox<GrupoDirector> cmbFiltrarGrupo;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES INFORMATIVOS
    // =====================================================

    @FXML
    private Label lblIdAsignacion;

    @FXML
    private Label lblProfesorSeleccionado;

    @FXML
    private Label lblGrupoSeleccionado;

    @FXML
    private Label lblEstadoAsignacion;

    @FXML
    private Label lblVigencia;

    @FXML
    private Label lblMateriasPendientes;

    @FXML
    private Label lblTotalAsignaciones;


    // =====================================================
    // BOTONES
    // =====================================================

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnActivar;

    @FXML
    private Button btnFinalizar;

    @FXML
    private Button btnCancelar;


    // =====================================================
    // TABLA DE ASIGNACIONES
    // =====================================================

    @FXML
    private TableView<AsignacionDocenteDirector>
            tblAsignaciones;

    @FXML
    private TableColumn<AsignacionDocenteDirector, Integer>
            colIdAsignacion;

    @FXML
    private TableColumn<AsignacionDocenteDirector, String>
            colProfesor;

    @FXML
    private TableColumn<AsignacionDocenteDirector, String>
            colGrupo;

    @FXML
    private TableColumn<AsignacionDocenteDirector, String>
            colCiclo;

    @FXML
    private TableColumn<AsignacionDocenteDirector, LocalDate>
            colFechaAsignacion;

    @FXML
    private TableColumn<AsignacionDocenteDirector, LocalDate>
            colFechaFin;

    @FXML
    private TableColumn<AsignacionDocenteDirector, String>
            colEstado;


    // =====================================================
    // LISTA OBSERVABLE Y SELECCION
    // =====================================================

    private final ObservableList<AsignacionDocenteDirector>
            asignaciones =
            FXCollections.observableArrayList();

    private AsignacionDocenteDirector asignacionSeleccionada;


    // =====================================================
    // INICIALIZACION
    // =====================================================

    @FXML
    public void initialize() {

        actualizandoComponentes = true;

        try {

            configurarTabla();

            configurarCombos();

            configurarFiltros();

            configurarSeleccion();

            limpiarFormulario();

            actualizarTotal();

        } finally {

            actualizandoComponentes = false;
        }

        actualizarBotones();
    }


    // =====================================================
    // RECIBIR SESION DEL DIRECTOR
    // =====================================================

    public void establecerUsuarioDirector(
            int idUsuarioDirector) {

        if (idUsuarioDirector <= 0) {

            throw new IllegalArgumentException(
                    "El identificador del Director no es válido."
            );
        }

        this.idUsuarioDirector = idUsuarioDirector;

        onActualizarTabla();
    }


    // =====================================================
    // CONFIGURAR TABLA
    // =====================================================

    private void configurarTabla() {

        colIdAsignacion.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdAsignacion()
                )
        );

        colProfesor.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreProfesor()
                )
        );

        colGrupo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreCompletoGrupo()
                )
        );

        colCiclo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreCiclo()
                )
        );

        colFechaAsignacion.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaAsignacion()
                )
        );

        colFechaFin.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaFin()
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreEstado()
                )
        );

        tblAsignaciones.setItems(asignaciones);

        tblAsignaciones.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR COMBOBOX
    // =====================================================

    private void configurarCombos() {

        StringConverter<ProfesorDirector> conversorProfesor =
                new StringConverter<>() {

                    @Override
                    public String toString(
                            ProfesorDirector profesor) {

                        if (profesor == null) {

                            return "";
                        }

                        String numero =
                                profesor.getNumeroEmpleado();

                        if (numero == null || numero.isBlank()) {

                            return profesor.getNombre();
                        }

                        return profesor.getNombre()
                                + " - "
                                + numero;
                    }

                    @Override
                    public ProfesorDirector fromString(
                            String texto) {

                        return null;
                    }
                };

        StringConverter<GrupoDirector> conversorGrupo =
                new StringConverter<>() {

                    @Override
                    public String toString(
                            GrupoDirector grupo) {

                        if (grupo == null) {

                            return "";
                        }

                        return grupo.getNombreCompleto()
                                + " | "
                                + grupo.getNombreNivel()
                                + " | "
                                + grupo.getNombreCiclo();
                    }

                    @Override
                    public GrupoDirector fromString(
                            String texto) {

                        return null;
                    }
                };

        cmbProfesor.setConverter(conversorProfesor);

        cmbFiltrarProfesor.setConverter(conversorProfesor);

        cmbGrupo.setConverter(conversorGrupo);

        cmbFiltrarGrupo.setConverter(conversorGrupo);

        cmbProfesor.setEditable(false);

        cmbGrupo.setEditable(false);

        cmbFiltrarProfesor.setEditable(false);

        cmbFiltrarGrupo.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR FILTROS
    // =====================================================

    private void configurarFiltros() {

        cmbEstado.setItems(
                FXCollections.observableArrayList(
                        TODAS,
                        PROGRAMADAS,
                        ACTIVAS,
                        INACTIVAS,
                        CANCELADAS,
                        VIGENTES
                )
        );

        cmbEstado.setValue(TODAS);

        cmbEstado.setEditable(false);
    }


    // =====================================================
    // CARGAR CATALOGOS
    // =====================================================

    private void cargarCatalogos()
            throws SQLException {

        List<ProfesorDirector> profesores =
                profesorService.listarProfesores();

        List<GrupoDirector> grupos =
                grupoService.listarGrupos();

        actualizandoComponentes = true;

        try {

            // Solo profesores activos para nuevas asignaciones.

            cmbProfesor.setItems(
                    FXCollections.observableArrayList(
                            profesores.stream()
                                    .filter(
                                            ProfesorDirector::estaActivo
                                    )
                                    .toList()
                    )
            );

            // Solo grupos activos para nuevas asignaciones.

            cmbGrupo.setItems(
                    FXCollections.observableArrayList(
                            grupos.stream()
                                    .filter(
                                            GrupoDirector::estaActivo
                                    )
                                    .toList()
                    )
            );

            // Los filtros incluyen registros inactivos
            // para conservar las consultas historicas.

            cmbFiltrarProfesor.setItems(
                    FXCollections.observableArrayList(
                            profesores
                    )
            );

            cmbFiltrarGrupo.setItems(
                    FXCollections.observableArrayList(
                            grupos
                    )
            );

            cmbFiltrarProfesor.setValue(null);

            cmbFiltrarGrupo.setValue(null);

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }
    }


    // =====================================================
    // CONFIGURAR SELECCION
    // =====================================================

    private void configurarSeleccion() {

        tblAsignaciones.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            asignacionSeleccionada = actual;

                            if (actual != null) {

                                mostrarAsignacion(actual);

                            } else {

                                limpiarCampos();
                            }

                            actualizarBotones();
                        }
                );
    }


    // =====================================================
    // CARGAR ASIGNACIONES
    // =====================================================

    public void cargarAsignaciones() {

        try {

            obtenerUsuarioDirector();

            ProfesorDirector profesor =
                    cmbFiltrarProfesor.getValue();

            GrupoDirector grupo =
                    cmbFiltrarGrupo.getValue();

            String estado =
                    cmbEstado.getValue();

            List<AsignacionDocenteDirector> resultado;

            if (VIGENTES.equals(estado)) {

                resultado =
                        asignacionService.listarAsignacionesVigentes();

            } else if (profesor != null) {

                resultado =
                        asignacionService.listarAsignacionesPorProfesor(
                                profesor.getIdProfesor()
                        );

            } else if (grupo != null) {

                resultado =
                        asignacionService.listarAsignacionesPorGrupo(
                                grupo.getIdGrupo()
                        );

            } else if (PROGRAMADAS.equals(estado)) {

                resultado =
                        asignacionService.listarAsignacionesProgramadas();

            } else if (ACTIVAS.equals(estado)) {

                resultado =
                        asignacionService.listarAsignacionesActivas();

            } else if (INACTIVAS.equals(estado)) {

                resultado =
                        asignacionService.listarAsignacionesInactivas();

            } else if (CANCELADAS.equals(estado)) {

                resultado =
                        asignacionService.listarAsignacionesCanceladas();

            } else {

                resultado =
                        asignacionService.listarAsignaciones();
            }

            // Combinar los filtros seleccionados.

            resultado = resultado.stream()

                    .filter(asignacion ->
                            profesor == null
                                    || Objects.equals(
                                    asignacion.getIdProfesor(),
                                    profesor.getIdProfesor()
                            )
                    )

                    .filter(asignacion ->
                            grupo == null
                                    || Objects.equals(
                                    asignacion.getIdGrupo(),
                                    grupo.getIdGrupo()
                            )
                    )

                    .filter(asignacion ->
                            coincideEstado(
                                    asignacion,
                                    estado
                            )
                    )

                    .toList();

            limpiarFormulario();

            asignaciones.setAll(resultado);

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // COMPROBAR ESTADO
    // =====================================================

    private boolean coincideEstado(
            AsignacionDocenteDirector asignacion,
            String estado) {

        if (estado == null) {

            return true;
        }

        return switch (estado) {

            case PROGRAMADAS ->
                    asignacion.estaProgramada();

            case ACTIVAS ->
                    asignacion.estaActiva();

            case INACTIVAS ->
                    asignacion.estaInactiva();

            case CANCELADAS ->
                    asignacion.estaCancelada();

            case VIGENTES ->
                    asignacion.estaVigente();

            default -> true;
        };
    }


    // =====================================================
    // MOSTRAR ASIGNACION SELECCIONADA
    // =====================================================

    private void mostrarAsignacion(
            AsignacionDocenteDirector asignacion) {

        cmbProfesor.setValue(null);

        cmbGrupo.setValue(null);

        lblIdAsignacion.setText(
                String.valueOf(
                        asignacion.getIdAsignacion()
                )
        );

        lblProfesorSeleccionado.setText(
                asignacion.getNombreProfesor()
        );

        lblGrupoSeleccionado.setText(
                asignacion.getNombreCompletoGrupo()
        );

        lblEstadoAsignacion.setText(
                asignacion.getNombreEstado()
        );

        lblVigencia.setText(
                asignacion.estaVigente()
                        ? "Vigente"
                        : "No vigente"
        );

        dpFechaAsignacion.setValue(
                asignacion.getFechaAsignacion()
        );

        dpFechaFin.setValue(
                asignacion.getFechaFin()
        );

        LocalDate fechaFinalizacion =
                LocalDate.now();

        if (asignacion.getFechaFin() != null
                && asignacion.getFechaFin()
                .isBefore(fechaFinalizacion)) {

            fechaFinalizacion =
                    asignacion.getFechaFin();
        }

        dpFechaFinalizacion.setValue(
                fechaFinalizacion
        );

        consultarMateriasPendientes();
    }


    // =====================================================
    // CONSULTAR MATERIAS PENDIENTES
    // =====================================================

    private void consultarMateriasPendientes() {

        lblMateriasPendientes.setText(
                "Sin información"
        );

        if (asignacionSeleccionada == null
                || idUsuarioDirector == null) {

            return;
        }

        try {

            boolean tienePendientes =
                    asignacionService.tieneMateriasPendientes(
                            obtenerIdAsignacionSeleccionada()
                    );

            lblMateriasPendientes.setText(
                    tienePendientes ? "Sí" : "No"
            );

        } catch (SQLException error) {

            lblMateriasPendientes.setText(
                    "No disponible"
            );

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // REGISTRAR ASIGNACION DOCENTE
    // =====================================================

    @FXML
    private void onRegistrarAsignacion() {

        try {

            obtenerUsuarioDirector();

            if (asignacionSeleccionada != null) {

                throw new IllegalStateException(
                        "Limpia el formulario antes de "
                                + "registrar una asignación."
                );
            }

            ProfesorDirector profesor =
                    cmbProfesor.getValue();

            GrupoDirector grupo =
                    cmbGrupo.getValue();

            if (profesor == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar un profesor."
                );
            }

            if (grupo == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar un grupo."
                );
            }

            LocalDate fechaAsignacion =
                    dpFechaAsignacion.getValue();

            LocalDate fechaFin =
                    dpFechaFin.getValue();

            if (fechaAsignacion == null) {

                throw new IllegalArgumentException(
                        "La fecha de asignación es obligatoria."
                );
            }

            if (fechaFin != null
                    && fechaFin.isBefore(fechaAsignacion)) {

                throw new IllegalArgumentException(
                        "La fecha de fin no puede ser anterior "
                                + "a la fecha de asignación."
                );
            }

            if (!confirmarOperacion(
                    "Registrar asignación docente",
                    "Profesor: "
                            + profesor.getNombre()
                            + "\nGrupo: "
                            + grupo.getNombreCompleto()
                            + "\nFecha de asignación: "
                            + fechaAsignacion
                            + "\nFecha de fin: "
                            + (fechaFin == null
                            ? "Sin fecha definida"
                            : fechaFin)
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            AsignacionDocenteDirector resultado =
                    asignacionService.registrarAsignacion(
                            profesor.getIdProfesor(),
                            grupo.getIdGrupo(),
                            fechaAsignacion,
                            fechaFin
                    );

            mostrarInformacion(
                    "Asignación registrada correctamente.\n\n"
                            + "Estado: "
                            + resultado.getNombreEstado()
            );

            recargarDespuesDeOperacion();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // ACTIVAR ASIGNACION PROGRAMADA
    // =====================================================

    @FXML
    private void onActivarAsignacion() {

        try {

            obtenerUsuarioDirector();

            int idAsignacion =
                    obtenerIdAsignacionSeleccionada();

            if (!asignacionSeleccionada.estaProgramada()) {

                throw new IllegalStateException(
                        "Solo se pueden activar asignaciones "
                                + "programadas."
                );
            }

            if (!confirmarOperacion(
                    "Activar asignación",
                    "Se intentará activar la asignación docente.\n\n"
                            + "El sistema comprobará las fechas "
                            + "y la disponibilidad del profesor "
                            + "y del grupo.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            asignacionService.activarAsignacion(
                    idAsignacion
            );

            mostrarInformacion(
                    "Asignación activada correctamente."
            );

            recargarDespuesDeOperacion();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // FINALIZAR ASIGNACION ACTIVA
    // =====================================================

    @FXML
    private void onFinalizarAsignacion() {

        try {

            obtenerUsuarioDirector();

            int idAsignacion =
                    obtenerIdAsignacionSeleccionada();

            if (!asignacionSeleccionada.estaActiva()) {

                throw new IllegalStateException(
                        "Solo se pueden finalizar "
                                + "asignaciones activas."
                );
            }

            LocalDate fechaFinalizacion =
                    dpFechaFinalizacion.getValue();

            if (fechaFinalizacion == null) {

                throw new IllegalArgumentException(
                        "Debes indicar la fecha de finalización."
                );
            }

            if (!confirmarOperacion(
                    "Finalizar asignación",
                    "Fecha de finalización: "
                            + fechaFinalizacion
                            + "\n\nLa asignación quedará inactiva."
                            + "\nEl historial académico se conservará."
                            + "\n\nLa operación será rechazada "
                            + "si existen materias pendientes "
                            + "o relaciones históricas incompatibles."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            asignacionService.finalizarAsignacion(
                    idAsignacion,
                    fechaFinalizacion
            );

            mostrarInformacion(
                    "Asignación finalizada correctamente."
            );

            recargarDespuesDeOperacion();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // CANCELAR ASIGNACION PROGRAMADA
    // =====================================================

    @FXML
    private void onCancelarAsignacion() {

        try {

            obtenerUsuarioDirector();

            int idAsignacion =
                    obtenerIdAsignacionSeleccionada();

            if (!asignacionSeleccionada.estaProgramada()) {

                throw new IllegalStateException(
                        "Solo se pueden cancelar "
                                + "asignaciones programadas."
                );
            }

            if (!confirmarOperacion(
                    "Cancelar asignación",
                    "La asignación programada será cancelada.\n\n"
                            + "No se eliminará su registro.\n"
                            + "El sistema comprobará que no existan "
                            + "materias relacionadas que impidan "
                            + "la cancelación.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            asignacionService.cancelarAsignacion(
                    idAsignacion
            );

            mostrarInformacion(
                    "Asignación cancelada correctamente."
            );

            recargarDespuesDeOperacion();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // FILTRAR ASIGNACIONES
    // =====================================================

    @FXML
    private void onFiltrarAsignaciones() {

        if (actualizandoComponentes
                || idUsuarioDirector == null) {

            return;
        }

        cargarAsignaciones();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        actualizandoComponentes = true;

        try {

            cmbFiltrarProfesor.setValue(null);

            cmbFiltrarGrupo.setValue(null);

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }

        if (idUsuarioDirector != null) {

            cargarAsignaciones();
        }
    }


    // =====================================================
    // ACTUALIZAR TABLA Y CATALOGOS
    // =====================================================

    @FXML
    private void onActualizarTabla() {

        try {

            obtenerUsuarioDirector();

            limpiarFormulario();

            cargarCatalogos();

            cargarAsignaciones();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // CONSULTAR RESTRICCIONES MANUALMENTE
    // =====================================================

    @FXML
    private void onConsultarRestricciones() {

        try {

            obtenerUsuarioDirector();

            obtenerIdAsignacionSeleccionada();

            consultarMateriasPendientes();

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // LIMPIAR FORMULARIO
    // =====================================================

    @FXML
    private void onLimpiarFormulario() {

        limpiarFormulario();
    }


    private void limpiarFormulario() {

        tblAsignaciones.getSelectionModel()
                .clearSelection();

        asignacionSeleccionada = null;

        limpiarCampos();

        actualizarBotones();
    }


    private void limpiarCampos() {

        cmbProfesor.setValue(null);

        cmbGrupo.setValue(null);

        dpFechaAsignacion.setValue(
                LocalDate.now()
        );

        dpFechaFin.setValue(null);

        dpFechaFinalizacion.setValue(
                LocalDate.now()
        );

        lblIdAsignacion.setText(
                "Sin selección"
        );

        lblProfesorSeleccionado.setText(
                "Sin selección"
        );

        lblGrupoSeleccionado.setText(
                "Sin selección"
        );

        lblEstadoAsignacion.setText(
                "Sin selección"
        );

        lblVigencia.setText(
                "Sin información"
        );

        lblMateriasPendientes.setText(
                "Sin información"
        );
    }


    // =====================================================
    // RECARGAR DESPUES DE UNA OPERACION
    // =====================================================

    private void recargarDespuesDeOperacion() {

        cargarAsignaciones();
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalAsignaciones.setText(
                "Asignaciones mostradas: "
                        + asignaciones.size()
        );
    }


    // =====================================================
    // CONTROLAR DISPONIBILIDAD DE BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean hayUsuario =
                idUsuarioDirector != null;

        boolean haySeleccion =
                asignacionSeleccionada != null;

        boolean programada =
                haySeleccion
                        && asignacionSeleccionada.estaProgramada();

        boolean activa =
                haySeleccion
                        && asignacionSeleccionada.estaActiva();

        boolean puedeActivarse =
                programada
                        && asignacionSeleccionada.getFechaAsignacion()
                        != null
                        && !asignacionSeleccionada.getFechaAsignacion()
                        .isAfter(LocalDate.now())
                        && !asignacionSeleccionada.haVencido();

        btnRegistrar.setDisable(
                !hayUsuario || haySeleccion
        );

        btnActivar.setDisable(
                !hayUsuario || !puedeActivarse
        );

        btnFinalizar.setDisable(
                !hayUsuario || !activa
        );

        btnCancelar.setDisable(
                !hayUsuario || !programada
        );

        cmbProfesor.setDisable(
                !hayUsuario || haySeleccion
        );

        cmbGrupo.setDisable(
                !hayUsuario || haySeleccion
        );

        dpFechaAsignacion.setDisable(
                !hayUsuario || haySeleccion
        );

        dpFechaFin.setDisable(
                !hayUsuario || haySeleccion
        );

        dpFechaFinalizacion.setDisable(
                !hayUsuario || !activa
        );
    }


    // =====================================================
    // OBTENER ASIGNACION SELECCIONADA
    // =====================================================

    private int obtenerIdAsignacionSeleccionada() {

        if (asignacionSeleccionada == null
                || asignacionSeleccionada.getIdAsignacion() == null
                || asignacionSeleccionada.getIdAsignacion() <= 0) {

            throw new IllegalStateException(
                    "Debes seleccionar una asignación docente."
            );
        }

        return asignacionSeleccionada.getIdAsignacion();
    }


    // =====================================================
    // CONSULTAR SELECCION PARA OTROS CONTROLADORES
    // =====================================================

    public Optional<Integer> consultarIdAsignacionSeleccionada() {

        obtenerUsuarioDirector();

        if (asignacionSeleccionada == null) {

            return Optional.empty();
        }

        return Optional.ofNullable(
                asignacionSeleccionada.getIdAsignacion()
        );
    }


    // =====================================================
    // OBTENER SESION DEL DIRECTOR
    // =====================================================

    private int obtenerUsuarioDirector() {

        if (idUsuarioDirector == null
                || idUsuarioDirector <= 0) {

            throw new IllegalStateException(
                    "No se ha establecido la sesión del Director."
            );
        }

        return idUsuarioDirector;
    }


    // =====================================================
    // CONFIRMACIONES
    // =====================================================

    private boolean confirmarOperacion(
            String titulo,
            String mensaje) {

        Alert alerta =
                new Alert(
                        Alert.AlertType.CONFIRMATION
                );

        alerta.setTitle(titulo);

        alerta.setHeaderText(null);

        alerta.setContentText(mensaje);

        return alerta.showAndWait()
                .filter(
                        respuesta ->
                                respuesta == ButtonType.OK
                )
                .isPresent();
    }


    // =====================================================
    // MENSAJES INFORMATIVOS
    // =====================================================

    private void mostrarInformacion(
            String mensaje) {

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Información",
                mensaje
        );
    }


    // =====================================================
    // ADVERTENCIAS
    // =====================================================

    private void mostrarAdvertencia(
            String mensaje) {

        mostrarAlerta(
                Alert.AlertType.WARNING,
                "Advertencia",
                mensaje
        );
    }


    // =====================================================
    // MANEJO DE ERRORES SQL
    // =====================================================

    private void manejarErrorSQL(
            SQLException error) {

        LOGGER.log(
                Level.SEVERE,
                "Error en la administración de asignaciones docentes.",
                error
        );

        mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error de base de datos",
                "No fue posible completar la operación "
                        + "o actualizar la información.\n\n"
                        + "Consulta el registro técnico "
                        + "para conocer los detalles."
        );
    }


    // =====================================================
    // MOSTRAR ALERTAS
    // =====================================================

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);

        alerta.setHeaderText(null);

        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}