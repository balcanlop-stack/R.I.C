package com.ric.ric.controller.director;

import com.ric.ric.model.periodos.PeriodoEscolar;
import com.ric.ric.service.periodos.PeriodoService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDate;

import java.util.List;
import java.util.Objects;

import java.util.logging.Level;
import java.util.logging.Logger;

public class PeriodoDirectorController {

    // =====================================================
    // SERVICE Y CONSTANTES
    // =====================================================

    private final PeriodoService periodoService =
            new PeriodoService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    PeriodoDirectorController.class.getName()
            );

    private static final String TODOS = "Todos";

    // Habilitar cuando se corrija el servicio compartido.
    private static final boolean PROGRAMACION_HABILITADA = false;

    private static final boolean REAPERTURA_HABILITADA = false;


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;

    private boolean actualizandoComponentes;


    // =====================================================
    // COMPONENTES DEL FORMULARIO
    // =====================================================

    @FXML
    private TextField txtIdNivel;

    @FXML
    private TextField txtIdCiclo;

    @FXML
    private TextField txtNumeroPeriodo;

    @FXML
    private TextField txtNombre;

    @FXML
    private DatePicker dpFechaInicio;

    @FXML
    private DatePicker dpFechaFin;

    @FXML
    private DatePicker dpFechaLimiteCaptura;

    @FXML
    private DatePicker dpNuevaFechaLimite;

    @FXML
    private TextArea txtMotivo;


    // =====================================================
    // COMPONENTES DE FILTROS
    // =====================================================

    @FXML
    private TextField txtFiltrarNivel;

    @FXML
    private TextField txtFiltrarCiclo;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES INFORMATIVOS
    // =====================================================

    @FXML
    private Label lblIdPeriodo;

    @FXML
    private Label lblEstadoPeriodo;

    @FXML
    private Label lblVersionFechaLimite;

    @FXML
    private Label lblPermiteCaptura;

    @FXML
    private Label lblTotalPeriodos;


    // =====================================================
    // BOTONES
    // =====================================================

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnModificarNombre;

    @FXML
    private Button btnModificarFechas;

    @FXML
    private Button btnProgramar;

    @FXML
    private Button btnAmpliarFechaLimite;

    @FXML
    private Button btnCerrar;

    @FXML
    private Button btnReabrir;


    // =====================================================
    // TABLA DE PERIODOS
    // =====================================================

    @FXML
    private TableView<PeriodoEscolar> tblPeriodos;

    @FXML
    private TableColumn<PeriodoEscolar, Integer>
            colIdPeriodo;

    @FXML
    private TableColumn<PeriodoEscolar, Integer>
            colIdNivel;

    @FXML
    private TableColumn<PeriodoEscolar, Integer>
            colIdCiclo;

    @FXML
    private TableColumn<PeriodoEscolar, Integer>
            colNumeroPeriodo;

    @FXML
    private TableColumn<PeriodoEscolar, String>
            colNombre;

    @FXML
    private TableColumn<PeriodoEscolar, LocalDate>
            colFechaInicio;

    @FXML
    private TableColumn<PeriodoEscolar, LocalDate>
            colFechaFin;

    @FXML
    private TableColumn<PeriodoEscolar, LocalDate>
            colFechaLimiteCaptura;

    @FXML
    private TableColumn<PeriodoEscolar, String>
            colEstado;

    @FXML
    private TableColumn<PeriodoEscolar, Integer>
            colVersionFechaLimite;


    // =====================================================
    // LISTA OBSERVABLE Y SELECCION
    // =====================================================

    private final ObservableList<PeriodoEscolar>
            periodos = FXCollections.observableArrayList();

    private PeriodoEscolar periodoSeleccionado;


    // =====================================================
    // INICIALIZACION
    // =====================================================

    @FXML
    public void initialize() {

        actualizandoComponentes = true;

        try {

            configurarTabla();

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

        cargarPeriodos();

        actualizarBotones();
    }


    // =====================================================
    // CONFIGURAR TABLA
    // =====================================================

    private void configurarTabla() {

        colIdPeriodo.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdPeriodo()
                )
        );

        colIdNivel.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdNivel()
                )
        );

        colIdCiclo.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdCiclo()
                )
        );

        colNumeroPeriodo.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getNumeroPeriodo()
                )
        );

        colNombre.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombre()
                )
        );

        colFechaInicio.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaInicio()
                )
        );

        colFechaFin.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaFin()
                )
        );

        colFechaLimiteCaptura.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaLimiteCaptura()
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        obtenerNombreEstado(
                                dato.getValue().getEstado()
                        )
                )
        );

        colVersionFechaLimite.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getVersionFechaLimite()
                )
        );

        tblPeriodos.setItems(periodos);

        tblPeriodos.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR FILTROS
    // =====================================================

    private void configurarFiltros() {

        cmbEstado.getItems().clear();

        cmbEstado.getItems().add(TODOS);

        for (PeriodoEscolar.Estado estado :
                PeriodoEscolar.Estado.values()) {

            cmbEstado.getItems().add(estado.name());
        }

        cmbEstado.setValue(TODOS);

        cmbEstado.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR SELECCION
    // =====================================================

    private void configurarSeleccion() {

        tblPeriodos.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            periodoSeleccionado = actual;

                            if (actual != null) {

                                mostrarPeriodo(actual);

                            } else {

                                limpiarCampos();
                            }

                            actualizarBotones();
                        }
                );
    }


    // =====================================================
    // CARGAR PERIODOS
    // =====================================================

    public void cargarPeriodos() {

        try {

            obtenerUsuarioDirector();

            Integer idNivel = obtenerEnteroOpcional(
                    txtFiltrarNivel.getText(),
                    "nivel educativo"
            );

            Integer idCiclo = obtenerEnteroOpcional(
                    txtFiltrarCiclo.getText(),
                    "ciclo escolar"
            );

            String estado = cmbEstado.getValue();

            List<PeriodoEscolar> resultado;

            if (idNivel != null && idCiclo != null) {

                resultado =
                        periodoService.buscarPorNivelYCiclo(
                                idNivel,
                                idCiclo
                        );

            } else {

                resultado = periodoService.listarTodos();
            }

            resultado = resultado.stream()

                    .filter(periodo ->
                            idNivel == null
                                    || Objects.equals(
                                    periodo.getIdNivel(),
                                    idNivel
                            )
                    )

                    .filter(periodo ->
                            idCiclo == null
                                    || Objects.equals(
                                    periodo.getIdCiclo(),
                                    idCiclo
                            )
                    )

                    .filter(periodo ->
                            estado == null
                                    || TODOS.equals(estado)
                                    || (
                                    periodo.getEstado() != null
                                            && periodo.getEstado()
                                            .name().equals(estado)
                            )
                    )

                    .toList();

            limpiarFormulario();

            periodos.setAll(resultado);

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // MOSTRAR PERIODO SELECCIONADO
    // =====================================================

    private void mostrarPeriodo(
            PeriodoEscolar periodo) {

        lblIdPeriodo.setText(
                String.valueOf(periodo.getIdPeriodo())
        );

        txtIdNivel.setText(
                String.valueOf(periodo.getIdNivel())
        );

        txtIdCiclo.setText(
                String.valueOf(periodo.getIdCiclo())
        );

        txtNumeroPeriodo.setText(
                String.valueOf(periodo.getNumeroPeriodo())
        );

        txtNombre.setText(periodo.getNombre());

        dpFechaInicio.setValue(
                periodo.getFechaInicio()
        );

        dpFechaFin.setValue(
                periodo.getFechaFin()
        );

        dpFechaLimiteCaptura.setValue(
                periodo.getFechaLimiteCaptura()
        );

        dpNuevaFechaLimite.setValue(null);

        txtMotivo.clear();

        lblEstadoPeriodo.setText(
                obtenerNombreEstado(periodo.getEstado())
        );

        lblVersionFechaLimite.setText(
                String.valueOf(
                        periodo.getVersionFechaLimite()
                )
        );

        consultarPermisoCaptura();
    }


    // =====================================================
    // REGISTRAR PERIODO
    // =====================================================

    @FXML
    private void onRegistrarPeriodo() {

        ejecutarOperacion(() -> {

            if (periodoSeleccionado != null) {

                throw new IllegalStateException(
                        "Limpia el formulario antes de "
                                + "registrar un periodo."
                );
            }

            int idNivel = obtenerEnteroObligatorio(
                    txtIdNivel.getText(),
                    "nivel educativo"
            );

            int idCiclo = obtenerEnteroObligatorio(
                    txtIdCiclo.getText(),
                    "ciclo escolar"
            );

            int numeroPeriodo = obtenerEnteroObligatorio(
                    txtNumeroPeriodo.getText(),
                    "número de periodo"
            );

            String nombre = obtenerNombre();

            String motivo = obtenerMotivo();

            LocalDate inicio = dpFechaInicio.getValue();

            LocalDate fin = dpFechaFin.getValue();

            LocalDate limite =
                    dpFechaLimiteCaptura.getValue();

            validarFechas(inicio, fin, limite);

            // Evitar crear periodos cuya captura
            // ya haya vencido.

            if (limite != null
                    && limite.isBefore(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "La fecha límite de captura "
                                + "no puede estar vencida."
                );
            }

            PeriodoEscolar periodo =
                    new PeriodoEscolar();

            periodo.setIdNivel(idNivel);

            periodo.setIdCiclo(idCiclo);

            periodo.setNumeroPeriodo(numeroPeriodo);

            periodo.setNombre(nombre);

            periodo.setFechaInicio(inicio);

            periodo.setFechaFin(fin);

            periodo.setFechaLimiteCaptura(limite);

            if (!confirmarOperacion(
                    "Registrar periodo",
                    "Se registrará el periodo: "
                            + nombre
                            + "\n\nEl servicio determinará "
                            + "su estado inicial según las fechas."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            periodoService.crearPeriodo(
                    periodo,
                    obtenerUsuarioDirector(),
                    motivo
            );

            mostrarInformacion(
                    "Periodo registrado correctamente."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // MODIFICAR NOMBRE
    // =====================================================

    @FXML
    private void onModificarNombre() {

        ejecutarOperacion(() -> {

            int idPeriodo =
                    obtenerIdPeriodoSeleccionado();

            validarPeriodoNoEliminado();

            String nombre = obtenerNombre();

            String motivo = obtenerMotivo();

            if (Objects.equals(
                    nombre,
                    periodoSeleccionado.getNombre())) {

                throw new IllegalArgumentException(
                        "El nombre del periodo no ha cambiado."
                );
            }

            if (!confirmarOperacion(
                    "Modificar nombre",
                    "Nombre anterior: "
                            + periodoSeleccionado.getNombre()
                            + "\nNombre nuevo: "
                            + nombre
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            periodoService.modificarNombre(
                    idPeriodo,
                    nombre,
                    obtenerUsuarioDirector(),
                    motivo
            );

            mostrarInformacion(
                    "Nombre modificado correctamente."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // MODIFICAR FECHAS
    // =====================================================

    @FXML
    private void onModificarFechas() {

        ejecutarOperacion(() -> {

            int idPeriodo =
                    obtenerIdPeriodoSeleccionado();

            validarPeriodoNoEliminado();

            if (periodoSeleccionado.getEstado()
                    != PeriodoEscolar.Estado.PLANIFICADO

                    && periodoSeleccionado.getEstado()
                    != PeriodoEscolar.Estado.PROGRAMADO) {

                throw new IllegalStateException(
                        "La modificación general de fechas "
                                + "solo está habilitada para "
                                + "periodos planificados o programados."
                );
            }

            LocalDate inicio =
                    dpFechaInicio.getValue();

            LocalDate fin =
                    dpFechaFin.getValue();

            LocalDate limite =
                    dpFechaLimiteCaptura.getValue();

            String motivo = obtenerMotivo();

            validarFechas(inicio, fin, limite);

            if (periodoSeleccionado.getEstado()
                    == PeriodoEscolar.Estado.PROGRAMADO) {

                if (inicio == null
                        || fin == null
                        || limite == null) {

                    throw new IllegalArgumentException(
                            "Un periodo programado debe "
                                    + "tener todas sus fechas."
                    );
                }

                if (!inicio.isAfter(LocalDate.now())) {

                    throw new IllegalArgumentException(
                            "El inicio de un periodo programado "
                                    + "debe ser posterior a hoy."
                    );
                }
            }

            if (Objects.equals(
                    inicio,
                    periodoSeleccionado.getFechaInicio())

                    && Objects.equals(
                    fin,
                    periodoSeleccionado.getFechaFin())

                    && Objects.equals(
                    limite,
                    periodoSeleccionado.getFechaLimiteCaptura())) {

                throw new IllegalArgumentException(
                        "No se detectaron cambios en las fechas."
                );
            }

            if (!confirmarOperacion(
                    "Modificar fechas",
                    "Se modificarán las fechas del periodo."
                            + "\nEl servicio comprobará "
                            + "los posibles solapamientos."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            periodoService.modificarFechas(
                    idPeriodo,
                    inicio,
                    fin,
                    limite,
                    obtenerUsuarioDirector(),
                    motivo
            );

            mostrarInformacion(
                    "Fechas modificadas correctamente."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // PROGRAMAR PERIODO
    // =====================================================

    @FXML
    private void onProgramarPeriodo() {

        ejecutarOperacion(() -> {

            if (!PROGRAMACION_HABILITADA) {

                throw new IllegalStateException(
                        "La programación de periodos está "
                                + "pendiente de una corrección "
                                + "en el servicio compartido."
                );
            }

            int idPeriodo =
                    obtenerIdPeriodoSeleccionado();

            if (periodoSeleccionado.getEstado()
                    != PeriodoEscolar.Estado.PLANIFICADO) {

                throw new IllegalStateException(
                        "Solo se pueden programar "
                                + "periodos planificados."
                );
            }

            String motivo = obtenerMotivo();

            if (!confirmarOperacion(
                    "Programar periodo",
                    "¿Deseas programar el periodo seleccionado?")) {

                return;
            }

            periodoService.programarPeriodo(
                    idPeriodo,
                    obtenerUsuarioDirector(),
                    motivo
            );

            mostrarInformacion(
                    "Periodo programado correctamente."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // AMPLIAR FECHA LIMITE DE CAPTURA
    // =====================================================

    @FXML
    private void onAmpliarFechaLimite() {

        ejecutarOperacion(() -> {

            int idPeriodo =
                    obtenerIdPeriodoSeleccionado();

            if (periodoSeleccionado.getEstado()
                    != PeriodoEscolar.Estado.ABIERTO) {

                throw new IllegalStateException(
                        "Solo se puede ampliar la fecha límite "
                                + "de un periodo abierto."
                );
            }

            LocalDate nuevaFecha =
                    dpNuevaFechaLimite.getValue();

            LocalDate fechaActual =
                    periodoSeleccionado.getFechaLimiteCaptura();

            String motivo = obtenerMotivo();

            if (nuevaFecha == null) {

                throw new IllegalArgumentException(
                        "Debes indicar la nueva fecha límite."
                );
            }

            if (fechaActual == null) {

                throw new IllegalStateException(
                        "El periodo no tiene una fecha "
                                + "límite de captura válida."
                );
            }

            if (!nuevaFecha.isAfter(fechaActual)) {

                throw new IllegalArgumentException(
                        "La nueva fecha debe ser posterior "
                                + "a la fecha límite actual."
                );
            }

            if (nuevaFecha.isBefore(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "La nueva fecha límite no puede "
                                + "estar vencida."
                );
            }

            if (!confirmarOperacion(
                    "Ampliar fecha límite",
                    "Fecha actual: "
                            + fechaActual
                            + "\nNueva fecha: "
                            + nuevaFecha
                            + "\n\nSe conservará el historial "
                            + "de la modificación."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            periodoService.ampliarFechaLimite(
                    idPeriodo,
                    nuevaFecha,
                    obtenerUsuarioDirector(),
                    motivo
            );

            mostrarInformacion(
                    "Fecha límite ampliada correctamente."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // CERRAR PERIODO
    // =====================================================

    @FXML
    private void onCerrarPeriodo() {

        ejecutarOperacion(() -> {

            int idPeriodo =
                    obtenerIdPeriodoSeleccionado();

            if (periodoSeleccionado.getEstado()
                    != PeriodoEscolar.Estado.ABIERTO) {

                throw new IllegalStateException(
                        "Solo se pueden cerrar periodos abiertos."
                );
            }

            String motivo = obtenerMotivo();

            if (!confirmarOperacion(
                    "Cerrar periodo",
                    "Periodo: "
                            + periodoSeleccionado.getNombre()
                            + "\n\nEl cierre impedirá "
                            + "la captura de calificaciones."
                            + "\nLos registros existentes "
                            + "se conservarán."
                            + "\n\nLa reapertura está "
                            + "provisionalmente deshabilitada."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            periodoService.cerrarPeriodo(
                    idPeriodo,
                    obtenerUsuarioDirector(),
                    motivo
            );

            mostrarInformacion(
                    "Periodo cerrado correctamente."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // REABRIR PERIODO
    // =====================================================

    @FXML
    private void onReabrirPeriodo() {

        ejecutarOperacion(() -> {

            if (!REAPERTURA_HABILITADA) {

                throw new IllegalStateException(
                        "La reapertura de periodos está "
                                + "pendiente de revisión "
                                + "en el servicio compartido."
                );
            }

            int idPeriodo =
                    obtenerIdPeriodoSeleccionado();

            if (periodoSeleccionado.getEstado()
                    != PeriodoEscolar.Estado.CERRADO) {

                throw new IllegalStateException(
                        "Solo se pueden reabrir periodos cerrados."
                );
            }

            String motivo = obtenerMotivo();

            if (!confirmarOperacion(
                    "Reabrir periodo",
                    "¿Deseas reabrir el periodo seleccionado?")) {

                return;
            }

            periodoService.reabrirPeriodo(
                    idPeriodo,
                    obtenerUsuarioDirector(),
                    motivo
            );

            mostrarInformacion(
                    "Periodo reabierto correctamente."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // CONSULTAR PERMISO DE CAPTURA
    // =====================================================

    private void consultarPermisoCaptura() {

        lblPermiteCaptura.setText("Sin información");

        if (periodoSeleccionado == null
                || idUsuarioDirector == null) {

            return;
        }

        try {

            boolean permiteCaptura =
                    periodoService.permiteCaptura(
                            obtenerIdPeriodoSeleccionado()
                    );

            lblPermiteCaptura.setText(
                    permiteCaptura ? "Permitida" : "Bloqueada"
            );

        } catch (SQLException error) {

            lblPermiteCaptura.setText("No disponible");

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    @FXML
    private void onConsultarPermisoCaptura() {

        ejecutarOperacion(() -> {

            obtenerIdPeriodoSeleccionado();

            consultarPermisoCaptura();
        });
    }


    // =====================================================
    // PROCESAR PERIODOS PROGRAMADOS Y VENCIMIENTOS
    // =====================================================

    @FXML
    private void onProcesarPeriodos() {

        ejecutarOperacion(() -> {

            if (!confirmarOperacion(
                    "Procesar periodos escolares",
                    "Se revisarán los periodos programados "
                            + "y los vencimientos de captura."
                            + "\n\nLa operación abarca todos "
                            + "los periodos, no solo los mostrados."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            periodoService.activarPeriodosProgramados();

            periodoService.registrarVencimientos();

            mostrarInformacion(
                    "Revisión de periodos completada."
            );

            cargarPeriodos();
        });
    }


    // =====================================================
    // FILTRAR PERIODOS
    // =====================================================

    @FXML
    private void onFiltrarPeriodos() {

        if (actualizandoComponentes
                || idUsuarioDirector == null) {

            return;
        }

        cargarPeriodos();
    }


    public void filtrarPorNivelYCiclo(
            int idNivel,
            int idCiclo) {

        obtenerUsuarioDirector();

        if (idNivel <= 0 || idCiclo <= 0) {

            throw new IllegalArgumentException(
                    "Los identificadores del nivel "
                            + "y del ciclo deben ser válidos."
            );
        }

        actualizandoComponentes = true;

        try {

            txtFiltrarNivel.setText(
                    String.valueOf(idNivel)
            );

            txtFiltrarCiclo.setText(
                    String.valueOf(idCiclo)
            );

            cmbEstado.setValue(TODOS);

        } finally {

            actualizandoComponentes = false;
        }

        cargarPeriodos();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        actualizandoComponentes = true;

        try {

            txtFiltrarNivel.clear();

            txtFiltrarCiclo.clear();

            cmbEstado.setValue(TODOS);

        } finally {

            actualizandoComponentes = false;
        }

        if (idUsuarioDirector != null) {

            cargarPeriodos();
        }
    }


    // =====================================================
    // ACTUALIZAR TABLA
    // =====================================================

    @FXML
    private void onActualizarTabla() {

        cargarPeriodos();
    }


    // =====================================================
    // LIMPIAR FORMULARIO
    // =====================================================

    @FXML
    private void onLimpiarFormulario() {

        limpiarFormulario();
    }


    private void limpiarFormulario() {

        tblPeriodos.getSelectionModel()
                .clearSelection();

        periodoSeleccionado = null;

        limpiarCampos();

        actualizarBotones();
    }


    private void limpiarCampos() {

        txtIdNivel.clear();

        txtIdCiclo.clear();

        txtNumeroPeriodo.clear();

        txtNombre.clear();

        txtMotivo.clear();

        dpFechaInicio.setValue(null);

        dpFechaFin.setValue(null);

        dpFechaLimiteCaptura.setValue(null);

        dpNuevaFechaLimite.setValue(null);

        lblIdPeriodo.setText("Sin selección");

        lblEstadoPeriodo.setText("Sin selección");

        lblVersionFechaLimite.setText("Sin información");

        lblPermiteCaptura.setText("Sin información");
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalPeriodos.setText(
                "Periodos mostrados: "
                        + periodos.size()
        );
    }


    // =====================================================
    // CONTROLAR DISPONIBILIDAD DE BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean hayUsuario =
                idUsuarioDirector != null;

        boolean haySeleccion =
                periodoSeleccionado != null;

        PeriodoEscolar.Estado estado =
                haySeleccion
                        ? periodoSeleccionado.getEstado()
                        : null;

        boolean planificado =
                estado == PeriodoEscolar.Estado.PLANIFICADO;

        boolean programado =
                estado == PeriodoEscolar.Estado.PROGRAMADO;

        boolean abierto =
                estado == PeriodoEscolar.Estado.ABIERTO;

        boolean cerrado =
                estado == PeriodoEscolar.Estado.CERRADO;

        boolean eliminado =
                estado == PeriodoEscolar.Estado.ELIMINADO;

        boolean puedeModificarFechas =
                hayUsuario
                        && (!haySeleccion
                        || planificado
                        || programado);

        btnRegistrar.setDisable(
                !hayUsuario || haySeleccion
        );

        btnModificarNombre.setDisable(
                !hayUsuario || !haySeleccion || eliminado
        );

        btnModificarFechas.setDisable(
                !hayUsuario || !(planificado || programado)
        );

        btnProgramar.setDisable(
                !hayUsuario
                        || !planificado
                        || !PROGRAMACION_HABILITADA
        );

        btnAmpliarFechaLimite.setDisable(
                !hayUsuario || !abierto
        );

        btnCerrar.setDisable(
                !hayUsuario || !abierto
        );

        btnReabrir.setDisable(
                !hayUsuario
                        || !cerrado
                        || !REAPERTURA_HABILITADA
        );

        txtIdNivel.setDisable(
                !hayUsuario || haySeleccion
        );

        txtIdCiclo.setDisable(
                !hayUsuario || haySeleccion
        );

        txtNumeroPeriodo.setDisable(
                !hayUsuario || haySeleccion
        );

        txtNombre.setDisable(
                !hayUsuario || eliminado
        );

        txtMotivo.setDisable(
                !hayUsuario || eliminado
        );

        dpFechaInicio.setDisable(
                !puedeModificarFechas
        );

        dpFechaFin.setDisable(
                !puedeModificarFechas
        );

        dpFechaLimiteCaptura.setDisable(
                !puedeModificarFechas
        );

        dpNuevaFechaLimite.setDisable(
                !hayUsuario || !abierto
        );
    }


    // =====================================================
    // VALIDAR FECHAS
    // =====================================================

    private void validarFechas(
            LocalDate inicio,
            LocalDate fin,
            LocalDate limite) {

        if (inicio != null
                && fin != null
                && fin.isBefore(inicio)) {

            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser "
                            + "anterior a la fecha de inicio."
            );
        }

        if (inicio != null
                && limite != null
                && limite.isBefore(inicio)) {

            throw new IllegalArgumentException(
                    "La fecha límite de captura no puede "
                            + "ser anterior al inicio."
            );
        }

        if (fin != null
                && limite != null
                && limite.isBefore(fin)) {

            throw new IllegalArgumentException(
                    "La fecha límite de captura no puede "
                            + "ser anterior al fin del periodo."
            );
        }
    }


    // =====================================================
    // VALIDAR PERIODO NO ELIMINADO
    // =====================================================

    private void validarPeriodoNoEliminado() {

        obtenerIdPeriodoSeleccionado();

        if (periodoSeleccionado.isEliminado()) {

            throw new IllegalStateException(
                    "No se puede modificar un periodo eliminado."
            );
        }
    }


    // =====================================================
    // OBTENER NOMBRE
    // =====================================================

    private String obtenerNombre() {

        String nombre = txtNombre.getText();

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del periodo es obligatorio."
            );
        }

        return nombre.strip();
    }


    // =====================================================
    // OBTENER MOTIVO
    // =====================================================

    private String obtenerMotivo() {

        String motivo = txtMotivo.getText();

        if (motivo == null || motivo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debes indicar el motivo de la operación."
            );
        }

        motivo = motivo.strip();

        if (motivo.codePointCount(0, motivo.length()) > 500) {

            throw new IllegalArgumentException(
                    "El motivo no puede superar "
                            + "los 500 caracteres."
            );
        }

        return motivo;
    }


    // =====================================================
    // VALIDAR IDENTIFICADORES NUMERICOS
    // =====================================================

    private Integer obtenerEnteroOpcional(
            String texto,
            String campo) {

        if (texto == null || texto.isBlank()) {

            return null;
        }

        try {

            int valor = Integer.parseInt(texto.strip());

            if (valor <= 0) {

                throw new IllegalArgumentException(
                        "El campo " + campo
                                + " debe ser mayor que cero."
                );
            }

            return valor;

        } catch (NumberFormatException error) {

            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser un número entero válido."
            );
        }
    }


    private int obtenerEnteroObligatorio(
            String texto,
            String campo) {

        Integer valor =
                obtenerEnteroOpcional(texto, campo);

        if (valor == null) {

            throw new IllegalArgumentException(
                    "El campo " + campo + " es obligatorio."
            );
        }

        return valor;
    }


    // =====================================================
    // OBTENER PERIODO SELECCIONADO
    // =====================================================

    private int obtenerIdPeriodoSeleccionado() {

        if (periodoSeleccionado == null
                || periodoSeleccionado.getIdPeriodo() == null
                || periodoSeleccionado.getIdPeriodo() <= 0) {

            throw new IllegalStateException(
                    "Debes seleccionar un periodo escolar."
            );
        }

        return periodoSeleccionado.getIdPeriodo();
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
    // OBTENER NOMBRE VISIBLE DEL ESTADO
    // =====================================================

    private String obtenerNombreEstado(
            PeriodoEscolar.Estado estado) {

        if (estado == null) {

            return "Sin información";
        }

        return switch (estado) {

            case PLANIFICADO -> "Planificado";

            case PROGRAMADO -> "Programado";

            case ABIERTO -> "Abierto";

            case CERRADO -> "Cerrado";

            case ELIMINADO -> "Eliminado";
        };
    }


    // =====================================================
    // EJECUTAR OPERACIONES Y CONTROLAR EXCEPCIONES
    // =====================================================

    @FunctionalInterface
    private interface OperacionPeriodo {

        void ejecutar() throws SQLException;
    }


    private void ejecutarOperacion(
            OperacionPeriodo operacion) {

        try {

            obtenerUsuarioDirector();

            operacion.ejecutar();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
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
                "Error en la administración de periodos escolares.",
                error
        );

        mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error de base de datos",
                "No fue posible completar la operación."
                        + "\n\nConsulta el registro técnico "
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