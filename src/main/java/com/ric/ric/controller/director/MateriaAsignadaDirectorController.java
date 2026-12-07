package com.ric.ric.controller.director;

import com.ric.ric.model.director.AsignacionDocenteDirector;
import com.ric.ric.model.director.MateriaAsignadaDirector;
import com.ric.ric.model.director.MateriaDirector;

import com.ric.ric.service.director.AsignacionDocenteDirectorService;
import com.ric.ric.service.director.MateriaAsignadaDirectorService;
import com.ric.ric.service.director.MateriaDirectorService;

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

public class MateriaAsignadaDirectorController {

    // =====================================================
    // SERVICES Y CONSTANTES
    // =====================================================

    private final MateriaAsignadaDirectorService materiaAsignadaService =
            new MateriaAsignadaDirectorService();

    private final AsignacionDocenteDirectorService asignacionService =
            new AsignacionDocenteDirectorService();

    private final MateriaDirectorService materiaService =
            new MateriaDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    MateriaAsignadaDirectorController.class.getName()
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
    private ComboBox<AsignacionDocenteDirector> cmbAsignacion;

    @FXML
    private ComboBox<MateriaDirector> cmbMateria;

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
    private ComboBox<AsignacionDocenteDirector> cmbFiltrarAsignacion;

    @FXML
    private ComboBox<MateriaDirector> cmbFiltrarMateria;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES INFORMATIVOS
    // =====================================================

    @FXML
    private Label lblIdMateriaAsignada;

    @FXML
    private Label lblMateriaSeleccionada;

    @FXML
    private Label lblProfesorSeleccionado;

    @FXML
    private Label lblGrupoSeleccionado;

    @FXML
    private Label lblEstadoMateriaAsignada;

    @FXML
    private Label lblVigencia;

    @FXML
    private Label lblTotalMateriasAsignadas;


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
    // TABLA DE MATERIAS ASIGNADAS
    // =====================================================

    @FXML
    private TableView<MateriaAsignadaDirector> tblMateriasAsignadas;

    @FXML
    private TableColumn<MateriaAsignadaDirector, Integer>
            colIdMateriaAsignada;

    @FXML
    private TableColumn<MateriaAsignadaDirector, Integer>
            colIdAsignacion;

    @FXML
    private TableColumn<MateriaAsignadaDirector, String>
            colMateria;

    @FXML
    private TableColumn<MateriaAsignadaDirector, String>
            colProfesor;

    @FXML
    private TableColumn<MateriaAsignadaDirector, String>
            colGrupo;

    @FXML
    private TableColumn<MateriaAsignadaDirector, String>
            colCiclo;

    @FXML
    private TableColumn<MateriaAsignadaDirector, LocalDate>
            colFechaAsignacion;

    @FXML
    private TableColumn<MateriaAsignadaDirector, LocalDate>
            colFechaFin;

    @FXML
    private TableColumn<MateriaAsignadaDirector, String>
            colEstado;


    // =====================================================
    // LISTA OBSERVABLE Y SELECCION
    // =====================================================

    private final ObservableList<MateriaAsignadaDirector>
            materiasAsignadas =
            FXCollections.observableArrayList();

    private MateriaAsignadaDirector materiaAsignadaSeleccionada;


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

        colIdMateriaAsignada.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdMateriaAsignada()
                )
        );

        colIdAsignacion.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdAsignacion()
                )
        );

        colMateria.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreMateria()
                )
        );

        colProfesor.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreProfesor()
                )
        );

        colGrupo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        obtenerNombreGrupo(dato.getValue())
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

        tblMateriasAsignadas.setItems(materiasAsignadas);

        tblMateriasAsignadas.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR COMBOBOX
    // =====================================================

    private void configurarCombos() {

        StringConverter<AsignacionDocenteDirector>
                conversorAsignacion = new StringConverter<>() {

            @Override
            public String toString(
                    AsignacionDocenteDirector asignacion) {

                if (asignacion == null) {

                    return "";
                }

                return asignacion.getNombreProfesor()
                        + " | "
                        + asignacion.getNombreCompletoGrupo()
                        + " | "
                        + asignacion.getNombreCiclo()
                        + " | "
                        + asignacion.getNombreEstado()
                        + " | ID: "
                        + asignacion.getIdAsignacion();
            }

            @Override
            public AsignacionDocenteDirector fromString(
                    String texto) {

                return null;
            }
        };

        StringConverter<MateriaDirector>
                conversorMateria = new StringConverter<>() {

            @Override
            public String toString(
                    MateriaDirector materia) {

                if (materia == null) {

                    return "";
                }

                return materia.getNombre();
            }

            @Override
            public MateriaDirector fromString(
                    String texto) {

                return null;
            }
        };

        cmbAsignacion.setConverter(conversorAsignacion);

        cmbFiltrarAsignacion.setConverter(conversorAsignacion);

        cmbMateria.setConverter(conversorMateria);

        cmbFiltrarMateria.setConverter(conversorMateria);

        cmbAsignacion.setEditable(false);

        cmbMateria.setEditable(false);

        cmbFiltrarAsignacion.setEditable(false);

        cmbFiltrarMateria.setEditable(false);

        cmbAsignacion.valueProperty().addListener(
                (observable, anterior, actual) -> {

                    if (!actualizandoComponentes
                            && materiaAsignadaSeleccionada == null) {

                        actualizarDatosAsignacion(actual);
                    }
                }
        );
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

        List<AsignacionDocenteDirector> asignaciones =
                asignacionService.listarAsignaciones();

        List<MateriaDirector> materias =
                materiaService.listarMaterias();

        actualizandoComponentes = true;

        try {

            cmbAsignacion.setItems(
                    FXCollections.observableArrayList(
                            asignaciones.stream()

                                    .filter(asignacion ->
                                            asignacion.estaProgramada()
                                                    || asignacion.estaVigente()
                                    )

                                    .filter(asignacion ->
                                            !asignacion.haVencido()
                                    )

                                    .toList()
                    )
            );

            cmbMateria.setItems(
                    FXCollections.observableArrayList(
                            materias.stream()
                                    .filter(MateriaDirector::estaActiva)
                                    .toList()
                    )
            );

            // Los filtros incluyen registros historicos.

            cmbFiltrarAsignacion.setItems(
                    FXCollections.observableArrayList(
                            asignaciones
                    )
            );

            cmbFiltrarMateria.setItems(
                    FXCollections.observableArrayList(
                            materias
                    )
            );

            cmbFiltrarAsignacion.setValue(null);

            cmbFiltrarMateria.setValue(null);

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }
    }


    // =====================================================
    // ACTUALIZAR DATOS DE LA ASIGNACION DOCENTE
    // =====================================================

    private void actualizarDatosAsignacion(
            AsignacionDocenteDirector asignacion) {

        if (asignacion == null) {

            lblProfesorSeleccionado.setText("Sin selección");

            lblGrupoSeleccionado.setText("Sin selección");

            dpFechaAsignacion.setValue(LocalDate.now());

            dpFechaFin.setValue(null);

            return;
        }

        lblProfesorSeleccionado.setText(
                asignacion.getNombreProfesor()
        );

        lblGrupoSeleccionado.setText(
                asignacion.getNombreCompletoGrupo()
        );

        LocalDate fechaInicio = LocalDate.now();

        if (asignacion.getFechaAsignacion() != null
                && asignacion.getFechaAsignacion()
                .isAfter(fechaInicio)) {

            fechaInicio = asignacion.getFechaAsignacion();
        }

        dpFechaAsignacion.setValue(fechaInicio);

        dpFechaFin.setValue(
                asignacion.getFechaFin()
        );
    }


    // =====================================================
    // CONFIGURAR SELECCION
    // =====================================================

    private void configurarSeleccion() {

        tblMateriasAsignadas.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            materiaAsignadaSeleccionada = actual;

                            if (actual != null) {

                                mostrarMateriaAsignada(actual);

                            } else {

                                limpiarCampos();
                            }

                            actualizarBotones();
                        }
                );
    }


    // =====================================================
    // CARGAR MATERIAS ASIGNADAS
    // =====================================================

    public void cargarMateriasAsignadas() {

        try {

            obtenerUsuarioDirector();

            AsignacionDocenteDirector asignacion =
                    cmbFiltrarAsignacion.getValue();

            MateriaDirector materia =
                    cmbFiltrarMateria.getValue();

            String estado = cmbEstado.getValue();

            List<MateriaAsignadaDirector> resultado;

            if (VIGENTES.equals(estado)) {

                resultado =
                        materiaAsignadaService.listarMateriasVigentes();

            } else if (asignacion != null) {

                resultado =
                        materiaAsignadaService.listarMateriasPorAsignacion(
                                asignacion.getIdAsignacion()
                        );

            } else if (materia != null) {

                resultado =
                        materiaAsignadaService.listarAsignacionesPorMateria(
                                materia.getIdMateria()
                        );

            } else if (PROGRAMADAS.equals(estado)) {

                resultado =
                        materiaAsignadaService.listarMateriasProgramadas();

            } else if (ACTIVAS.equals(estado)) {

                resultado =
                        materiaAsignadaService.listarMateriasActivas();

            } else if (INACTIVAS.equals(estado)) {

                resultado =
                        materiaAsignadaService.listarMateriasInactivas();

            } else if (CANCELADAS.equals(estado)) {

                resultado =
                        materiaAsignadaService.listarMateriasCanceladas();

            } else {

                resultado =
                        materiaAsignadaService.listarMateriasAsignadas();
            }

            resultado = resultado.stream()

                    .filter(registro ->
                            asignacion == null
                                    || Objects.equals(
                                    registro.getIdAsignacion(),
                                    asignacion.getIdAsignacion()
                            )
                    )

                    .filter(registro ->
                            materia == null
                                    || Objects.equals(
                                    registro.getIdMateria(),
                                    materia.getIdMateria()
                            )
                    )

                    .filter(registro ->
                            coincideEstado(registro, estado)
                    )

                    .toList();

            limpiarFormulario();

            materiasAsignadas.setAll(resultado);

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
            MateriaAsignadaDirector materia,
            String estado) {

        if (estado == null) {

            return true;
        }

        return switch (estado) {

            case PROGRAMADAS -> materia.estaProgramada();

            case ACTIVAS -> materia.estaActiva();

            case INACTIVAS -> materia.estaInactiva();

            case CANCELADAS -> materia.estaCancelada();

            case VIGENTES -> materia.estaVigente();

            default -> true;
        };
    }


    // =====================================================
    // MOSTRAR MATERIA ASIGNADA SELECCIONADA
    // =====================================================

    private void mostrarMateriaAsignada(
            MateriaAsignadaDirector materia) {

        cmbAsignacion.setValue(null);

        cmbMateria.setValue(null);

        lblIdMateriaAsignada.setText(
                String.valueOf(
                        materia.getIdMateriaAsignada()
                )
        );

        lblMateriaSeleccionada.setText(
                materia.getNombreMateria()
        );

        lblProfesorSeleccionado.setText(
                materia.getNombreProfesor()
        );

        lblGrupoSeleccionado.setText(
                obtenerNombreGrupo(materia)
        );

        lblEstadoMateriaAsignada.setText(
                materia.getNombreEstado()
        );

        lblVigencia.setText(
                materia.estaVigente()
                        ? "Vigente según sus fechas"
                        : "No vigente"
        );

        dpFechaAsignacion.setValue(
                materia.getFechaAsignacion()
        );

        dpFechaFin.setValue(
                materia.getFechaFin()
        );

        LocalDate fechaFinalizacion = LocalDate.now();

        if (materia.getFechaFin() != null
                && materia.getFechaFin()
                .isBefore(fechaFinalizacion)) {

            fechaFinalizacion = materia.getFechaFin();
        }

        dpFechaFinalizacion.setValue(fechaFinalizacion);
    }


    // =====================================================
    // REGISTRAR MATERIA ASIGNADA
    // =====================================================

    @FXML
    private void onRegistrarMateriaAsignada() {

        try {

            obtenerUsuarioDirector();

            if (materiaAsignadaSeleccionada != null) {

                throw new IllegalStateException(
                        "Limpia el formulario antes de "
                                + "registrar una materia asignada."
                );
            }

            AsignacionDocenteDirector asignacion =
                    cmbAsignacion.getValue();

            MateriaDirector materia =
                    cmbMateria.getValue();

            if (asignacion == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar una asignación docente."
                );
            }

            if (materia == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar una materia."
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
                    "Registrar materia asignada",
                    "Materia: "
                            + materia.getNombre()
                            + "\nProfesor: "
                            + asignacion.getNombreProfesor()
                            + "\nGrupo: "
                            + asignacion.getNombreCompletoGrupo()
                            + "\nFecha de inicio: "
                            + fechaAsignacion
                            + "\nFecha de fin: "
                            + (fechaFin == null
                            ? "Sin fecha definida"
                            : fechaFin)
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            MateriaAsignadaDirector resultado =
                    materiaAsignadaService.registrarMateriaAsignada(
                            asignacion.getIdAsignacion(),
                            materia.getIdMateria(),
                            fechaAsignacion,
                            fechaFin
                    );

            mostrarInformacion(
                    "Materia asignada correctamente.\n\n"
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
    // ACTIVAR MATERIA PROGRAMADA
    // =====================================================

    @FXML
    private void onActivarMateriaAsignada() {

        try {

            obtenerUsuarioDirector();

            int idMateriaAsignada =
                    obtenerIdMateriaAsignadaSeleccionada();

            if (!materiaAsignadaSeleccionada.estaProgramada()) {

                throw new IllegalStateException(
                        "Solo se pueden activar materias "
                                + "asignadas programadas."
                );
            }

            if (!confirmarOperacion(
                    "Activar materia asignada",
                    "Se comprobará que la asignación docente "
                            + "se encuentre vigente y que las fechas "
                            + "sean compatibles.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            materiaAsignadaService.activarMateriaAsignada(
                    idMateriaAsignada
            );

            mostrarInformacion(
                    "Materia asignada activada correctamente."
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
    // FINALIZAR MATERIA ASIGNADA
    // =====================================================

    @FXML
    private void onFinalizarMateriaAsignada() {

        try {

            obtenerUsuarioDirector();

            int idMateriaAsignada =
                    obtenerIdMateriaAsignadaSeleccionada();

            if (!materiaAsignadaSeleccionada.estaActiva()) {

                throw new IllegalStateException(
                        "Solo se pueden finalizar "
                                + "materias asignadas activas."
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
                    "Finalizar materia asignada",
                    "Materia: "
                            + materiaAsignadaSeleccionada.getNombreMateria()
                            + "\nFecha de finalización: "
                            + fechaFinalizacion
                            + "\n\nLa materia asignada quedará inactiva."
                            + "\nNo se eliminarán sus registros académicos."
                            + "\nLa asignación docente principal "
                            + "no será finalizada automáticamente."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            materiaAsignadaService.finalizarMateriaAsignada(
                    idMateriaAsignada,
                    fechaFinalizacion
            );

            mostrarInformacion(
                    "Materia asignada finalizada correctamente."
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
    // CANCELAR MATERIA PROGRAMADA
    // =====================================================

    @FXML
    private void onCancelarMateriaAsignada() {

        try {

            obtenerUsuarioDirector();

            int idMateriaAsignada =
                    obtenerIdMateriaAsignadaSeleccionada();

            if (!materiaAsignadaSeleccionada.estaProgramada()) {

                throw new IllegalStateException(
                        "Solo se pueden cancelar "
                                + "materias asignadas programadas."
                );
            }

            if (!confirmarOperacion(
                    "Cancelar materia asignada",
                    "Materia: "
                            + materiaAsignadaSeleccionada.getNombreMateria()
                            + "\n\nLa materia asignada quedará cancelada."
                            + "\nSu registro se conservará."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            materiaAsignadaService.cancelarMateriaAsignada(
                    idMateriaAsignada
            );

            mostrarInformacion(
                    "Materia asignada cancelada correctamente."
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
    // FILTRAR MATERIAS ASIGNADAS
    // =====================================================

    @FXML
    private void onFiltrarMateriasAsignadas() {

        if (actualizandoComponentes
                || idUsuarioDirector == null) {

            return;
        }

        cargarMateriasAsignadas();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        actualizandoComponentes = true;

        try {

            cmbFiltrarAsignacion.setValue(null);

            cmbFiltrarMateria.setValue(null);

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }

        if (idUsuarioDirector != null) {

            cargarMateriasAsignadas();
        }
    }


    // =====================================================
    // FILTRAR DESDE OTRO CONTROLADOR
    // =====================================================

    public void filtrarPorAsignacion(int idAsignacion) {

        obtenerUsuarioDirector();

        if (idAsignacion <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de la asignación no es válido."
            );
        }

        Optional<AsignacionDocenteDirector> resultado =
                cmbFiltrarAsignacion.getItems()
                        .stream()
                        .filter(asignacion ->
                                Objects.equals(
                                        asignacion.getIdAsignacion(),
                                        idAsignacion
                                )
                        )
                        .findFirst();

        if (resultado.isEmpty()) {

            mostrarAdvertencia(
                    "La asignación docente no está disponible. "
                            + "Actualiza los catálogos."
            );

            return;
        }

        actualizandoComponentes = true;

        try {

            cmbFiltrarAsignacion.setValue(resultado.get());

            cmbFiltrarMateria.setValue(null);

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }

        cargarMateriasAsignadas();
    }


    public void filtrarPorMateria(int idMateria) {

        obtenerUsuarioDirector();

        if (idMateria <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de la materia no es válido."
            );
        }

        Optional<MateriaDirector> resultado =
                cmbFiltrarMateria.getItems()
                        .stream()
                        .filter(materia ->
                                Objects.equals(
                                        materia.getIdMateria(),
                                        idMateria
                                )
                        )
                        .findFirst();

        if (resultado.isEmpty()) {

            mostrarAdvertencia(
                    "La materia no está disponible. "
                            + "Actualiza los catálogos."
            );

            return;
        }

        actualizandoComponentes = true;

        try {

            cmbFiltrarAsignacion.setValue(null);

            cmbFiltrarMateria.setValue(resultado.get());

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }

        cargarMateriasAsignadas();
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

            cargarMateriasAsignadas();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // RECARGAR DESPUES DE UNA OPERACION
    // =====================================================

    private void recargarDespuesDeOperacion() {

        cargarMateriasAsignadas();
    }


    // =====================================================
    // LIMPIAR FORMULARIO
    // =====================================================

    @FXML
    private void onLimpiarFormulario() {

        limpiarFormulario();
    }


    private void limpiarFormulario() {

        tblMateriasAsignadas.getSelectionModel()
                .clearSelection();

        materiaAsignadaSeleccionada = null;

        limpiarCampos();

        actualizarBotones();
    }


    private void limpiarCampos() {

        cmbAsignacion.setValue(null);

        cmbMateria.setValue(null);

        dpFechaAsignacion.setValue(LocalDate.now());

        dpFechaFin.setValue(null);

        dpFechaFinalizacion.setValue(LocalDate.now());

        lblIdMateriaAsignada.setText("Sin selección");

        lblMateriaSeleccionada.setText("Sin selección");

        lblProfesorSeleccionado.setText("Sin selección");

        lblGrupoSeleccionado.setText("Sin selección");

        lblEstadoMateriaAsignada.setText("Sin selección");

        lblVigencia.setText("Sin información");
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalMateriasAsignadas.setText(
                "Materias asignadas mostradas: "
                        + materiasAsignadas.size()
        );
    }


    // =====================================================
    // CONTROLAR DISPONIBILIDAD DE BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean hayUsuario =
                idUsuarioDirector != null;

        boolean haySeleccion =
                materiaAsignadaSeleccionada != null;

        boolean programada =
                haySeleccion
                        && materiaAsignadaSeleccionada.estaProgramada();

        boolean activa =
                haySeleccion
                        && materiaAsignadaSeleccionada.estaActiva();

        boolean puedeActivarse =
                programada
                        && materiaAsignadaSeleccionada.getFechaAsignacion()
                        != null
                        && !materiaAsignadaSeleccionada.getFechaAsignacion()
                        .isAfter(LocalDate.now())
                        && !materiaAsignadaSeleccionada.haVencido();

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

        cmbAsignacion.setDisable(
                !hayUsuario || haySeleccion
        );

        cmbMateria.setDisable(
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
    // OBTENER NOMBRE COMPLETO DEL GRUPO
    // =====================================================

    private String obtenerNombreGrupo(
            MateriaAsignadaDirector materia) {

        String grado = materia.getNombreGrado();

        String grupo = materia.getNombreGrupo();

        if (grado == null || grado.isBlank()) {

            return grupo != null
                    ? grupo
                    : "Sin información";
        }

        return grado + " - "
                + (grupo != null ? grupo : "");
    }


    // =====================================================
    // OBTENER MATERIA ASIGNADA SELECCIONADA
    // =====================================================

    private int obtenerIdMateriaAsignadaSeleccionada() {

        if (materiaAsignadaSeleccionada == null
                || materiaAsignadaSeleccionada.getIdMateriaAsignada()
                == null
                || materiaAsignadaSeleccionada.getIdMateriaAsignada()
                <= 0) {

            throw new IllegalStateException(
                    "Debes seleccionar una materia asignada."
            );
        }

        return materiaAsignadaSeleccionada.getIdMateriaAsignada();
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
                new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle(titulo);

        alerta.setHeaderText(null);

        alerta.setContentText(mensaje);

        return alerta.showAndWait()
                .filter(respuesta ->
                        respuesta == ButtonType.OK
                )
                .isPresent();
    }


    // =====================================================
    // MENSAJES INFORMATIVOS
    // =====================================================

    private void mostrarInformacion(String mensaje) {

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Información",
                mensaje
        );
    }


    // =====================================================
    // ADVERTENCIAS
    // =====================================================

    private void mostrarAdvertencia(String mensaje) {

        mostrarAlerta(
                Alert.AlertType.WARNING,
                "Advertencia",
                mensaje
        );
    }


    // =====================================================
    // MANEJO DE ERRORES SQL
    // =====================================================

    private void manejarErrorSQL(SQLException error) {

        LOGGER.log(
                Level.SEVERE,
                "Error en la administración de materias asignadas.",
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