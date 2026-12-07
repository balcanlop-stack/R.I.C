package com.ric.ric.controller.director;

import com.ric.ric.model.calificaciones.InscripcionAlumno;
import com.ric.ric.model.director.AlumnoDirector;
import com.ric.ric.model.director.GrupoDirector;

import com.ric.ric.service.director.AlumnoDirectorService;
import com.ric.ric.service.director.GrupoDirectorService;
import com.ric.ric.service.director.InscripcionDirectorService;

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
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;

import java.util.logging.Level;
import java.util.logging.Logger;

public class InscripcionDirectorController {

    // =====================================================
    // SERVICES
    // =====================================================

    private final InscripcionDirectorService inscripcionService =
            new InscripcionDirectorService();

    private final AlumnoDirectorService alumnoService =
            new AlumnoDirectorService();

    private final GrupoDirectorService grupoService =
            new GrupoDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    InscripcionDirectorController.class.getName()
            );


    // =====================================================
    // SESION Y CONSTANTES
    // =====================================================

    private Integer idUsuarioDirector;

    private static final String TODAS = "Todas";
    private static final String ACTIVAS = "Activas";
    private static final String FINALIZADAS = "Finalizadas";


    // =====================================================
    // COMPONENTES DEL FORMULARIO
    // =====================================================

    @FXML
    private ComboBox<AlumnoDirector> cmbAlumno;

    @FXML
    private ComboBox<GrupoDirector> cmbGrupo;

    @FXML
    private ComboBox<GrupoDirector> cmbGrupoDestino;

    @FXML
    private DatePicker dpFechaAsignacion;

    @FXML
    private DatePicker dpFechaRetiro;

    @FXML
    private DatePicker dpFechaCambio;


    // =====================================================
    // COMPONENTES DE FILTROS
    // =====================================================

    @FXML
    private ComboBox<AlumnoDirector> cmbFiltrarAlumno;

    @FXML
    private ComboBox<GrupoDirector> cmbFiltrarGrupo;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES INFORMATIVOS
    // =====================================================

    @FXML
    private Label lblAlumnoSeleccionado;

    @FXML
    private Label lblGrupoSeleccionado;

    @FXML
    private Label lblEstadoInscripcion;

    @FXML
    private Label lblTotalInscripciones;


    // =====================================================
    // BOTONES
    // =====================================================

    @FXML
    private Button btnInscribir;

    @FXML
    private Button btnRetirar;

    @FXML
    private Button btnCambiarGrupo;


    // =====================================================
    // TABLA DE INSCRIPCIONES
    // =====================================================

    @FXML
    private TableView<InscripcionAlumno> tblInscripciones;

    @FXML
    private TableColumn<InscripcionAlumno, Long>
            colIdInscripcion;

    @FXML
    private TableColumn<InscripcionAlumno, String>
            colMatricula;

    @FXML
    private TableColumn<InscripcionAlumno, String>
            colAlumno;

    @FXML
    private TableColumn<InscripcionAlumno, String>
            colGrupo;

    @FXML
    private TableColumn<InscripcionAlumno, String>
            colCiclo;

    @FXML
    private TableColumn<InscripcionAlumno, LocalDate>
            colFechaAsignacion;

    @FXML
    private TableColumn<InscripcionAlumno, LocalDate>
            colFechaRetiro;

    @FXML
    private TableColumn<InscripcionAlumno, String>
            colEstado;


    // =====================================================
    // LISTAS Y CATALOGOS
    // =====================================================

    private final ObservableList<InscripcionAlumno>
            inscripciones =
            FXCollections.observableArrayList();

    private final Map<Long, AlumnoDirector>
            alumnosPorId = new HashMap<>();

    private final Map<Long, GrupoDirector>
            gruposPorId = new HashMap<>();

    private InscripcionAlumno inscripcionSeleccionada;

    private boolean actualizandoComponentes;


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
    // RECIBIR DIRECTOR AUTENTICADO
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

        colIdInscripcion.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getId()
                )
        );

        colMatricula.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        obtenerMatricula(
                                dato.getValue().getIdAlumno()
                        )
                )
        );

        colAlumno.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        obtenerNombreAlumno(
                                dato.getValue().getIdAlumno()
                        )
                )
        );

        colGrupo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        obtenerNombreGrupo(
                                dato.getValue().getIdGrupo()
                        )
                )
        );

        colCiclo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        obtenerNombreCiclo(
                                dato.getValue().getIdGrupo()
                        )
                )
        );

        colFechaAsignacion.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaAsignacion()
                )
        );

        colFechaRetiro.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaRetiro()
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        esInscripcionActiva(dato.getValue())
                                ? "Activa"
                                : "Finalizada"
                )
        );

        tblInscripciones.setItems(inscripciones);
    }


    // =====================================================
    // CONFIGURAR COMBOBOX
    // =====================================================

    private void configurarCombos() {

        StringConverter<AlumnoDirector> conversorAlumno =
                new StringConverter<>() {

                    @Override
                    public String toString(
                            AlumnoDirector alumno) {

                        if (alumno == null) {

                            return "";
                        }

                        return alumno.getMatricula()
                                + " - "
                                + alumno.getNombreCompleto();
                    }

                    @Override
                    public AlumnoDirector fromString(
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

        cmbAlumno.setConverter(conversorAlumno);

        cmbFiltrarAlumno.setConverter(conversorAlumno);

        cmbGrupo.setConverter(conversorGrupo);

        cmbGrupoDestino.setConverter(conversorGrupo);

        cmbFiltrarGrupo.setConverter(conversorGrupo);

        cmbAlumno.setEditable(false);

        cmbGrupo.setEditable(false);

        cmbGrupoDestino.setEditable(false);

        cmbFiltrarAlumno.setEditable(false);

        cmbFiltrarGrupo.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR FILTROS
    // =====================================================

    private void configurarFiltros() {

        cmbEstado.setItems(
                FXCollections.observableArrayList(
                        TODAS,
                        ACTIVAS,
                        FINALIZADAS
                )
        );

        cmbEstado.setValue(TODAS);
    }


    // =====================================================
    // CARGAR CATALOGOS
    // =====================================================

    private void cargarCatalogos()
            throws SQLException {

        List<AlumnoDirector> alumnos =
                alumnoService.listarAlumnos();

        List<GrupoDirector> grupos =
                grupoService.listarGrupos();

        actualizandoComponentes = true;

        try {

            alumnosPorId.clear();

            gruposPorId.clear();

            for (AlumnoDirector alumno : alumnos) {

                alumnosPorId.put(
                        alumno.getIdAlumno().longValue(),
                        alumno
                );
            }

            for (GrupoDirector grupo : grupos) {

                gruposPorId.put(
                        grupo.getIdGrupo().longValue(),
                        grupo
                );
            }

            // Solo alumnos activos para nuevas inscripciones.

            cmbAlumno.setItems(
                    FXCollections.observableArrayList(
                            alumnos.stream()
                                    .filter(
                                            AlumnoDirector::estaActivo
                                    )
                                    .toList()
                    )
            );

            // Solo grupos activos para nuevas inscripciones.

            cmbGrupo.setItems(
                    FXCollections.observableArrayList(
                            grupos.stream()
                                    .filter(
                                            GrupoDirector::estaActivo
                                    )
                                    .toList()
                    )
            );

            cmbGrupoDestino.getItems().clear();

            // Los filtros incluyen registros inactivos
            // para consultar el historial academico.

            cmbFiltrarAlumno.setItems(
                    FXCollections.observableArrayList(
                            alumnos
                    )
            );

            cmbFiltrarGrupo.setItems(
                    FXCollections.observableArrayList(
                            grupos
                    )
            );

            cmbFiltrarAlumno.setValue(null);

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

        tblInscripciones.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            inscripcionSeleccionada = actual;

                            if (actual != null) {

                                mostrarInscripcion(actual);

                            } else {

                                limpiarCampos();
                            }

                            actualizarBotones();
                        }
                );
    }


    // =====================================================
    // CARGAR INSCRIPCIONES
    // =====================================================

    public void cargarInscripciones() {

        try {

            obtenerUsuarioDirector();

            AlumnoDirector alumno =
                    cmbFiltrarAlumno.getValue();

            GrupoDirector grupo =
                    cmbFiltrarGrupo.getValue();

            String estado =
                    cmbEstado.getValue();

            List<InscripcionAlumno> resultado;

            if (alumno != null) {

                resultado =
                        inscripcionService
                                .listarInscripcionesPorAlumno(
                                        alumno.getIdAlumno()
                                );

            } else if (grupo != null) {

                resultado =
                        inscripcionService
                                .listarInscripcionesPorGrupo(
                                        grupo.getIdGrupo()
                                );

            } else {

                resultado =
                        inscripcionService
                                .listarInscripciones();
            }

            // Combinar los filtros seleccionados.

            resultado = resultado.stream()

                    .filter(inscripcion ->
                            alumno == null
                                    || Objects.equals(
                                    inscripcion.getIdAlumno(),
                                    alumno.getIdAlumno().longValue()
                            )
                    )

                    .filter(inscripcion ->
                            grupo == null
                                    || Objects.equals(
                                    inscripcion.getIdGrupo(),
                                    grupo.getIdGrupo().longValue()
                            )
                    )

                    .filter(inscripcion ->
                            coincideEstado(
                                    inscripcion,
                                    estado
                            )
                    )

                    .toList();

            limpiarFormulario();

            inscripciones.setAll(resultado);

            tblInscripciones.refresh();

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // COMPROBAR ESTADO DE INSCRIPCION
    // =====================================================

    private boolean esInscripcionActiva(
            InscripcionAlumno inscripcion) {

        return inscripcion != null
                && inscripcion.isActiva()
                && inscripcion.getFechaRetiro() == null;
    }


    private boolean coincideEstado(
            InscripcionAlumno inscripcion,
            String estado) {

        if (ACTIVAS.equals(estado)) {

            return esInscripcionActiva(inscripcion);
        }

        if (FINALIZADAS.equals(estado)) {

            return !esInscripcionActiva(inscripcion);
        }

        return true;
    }


    // =====================================================
    // MOSTRAR INSCRIPCION SELECCIONADA
    // =====================================================

    private void mostrarInscripcion(
            InscripcionAlumno inscripcion) {

        cmbAlumno.setValue(null);

        cmbGrupo.setValue(null);

        lblAlumnoSeleccionado.setText(
                obtenerNombreAlumno(
                        inscripcion.getIdAlumno()
                )
        );

        lblGrupoSeleccionado.setText(
                obtenerNombreGrupo(
                        inscripcion.getIdGrupo()
                )
        );

        lblEstadoInscripcion.setText(
                esInscripcionActiva(inscripcion)
                        ? "Activa"
                        : "Finalizada"
        );

        dpFechaAsignacion.setValue(
                inscripcion.getFechaAsignacion()
        );

        dpFechaRetiro.setValue(
                esInscripcionActiva(inscripcion)
                        ? LocalDate.now()
                        : inscripcion.getFechaRetiro()
        );

        dpFechaCambio.setValue(LocalDate.now());

        cargarGruposDestino(inscripcion);
    }


    // =====================================================
    // CARGAR GRUPOS DISPONIBLES PARA CAMBIO
    //
    // Solo grupos activos del mismo ciclo escolar.
    // No se incluye el grupo actual.
    // =====================================================

    private void cargarGruposDestino(
            InscripcionAlumno inscripcion) {

        cmbGrupoDestino.setValue(null);

        cmbGrupoDestino.getItems().clear();

        if (!esInscripcionActiva(inscripcion)) {

            return;
        }

        GrupoDirector grupoActual =
                gruposPorId.get(
                        inscripcion.getIdGrupo()
                );

        if (grupoActual == null) {

            return;
        }

        List<GrupoDirector> destinos =
                gruposPorId.values()
                        .stream()

                        .filter(
                                GrupoDirector::estaActivo
                        )

                        .filter(grupo ->
                                grupo.getIdCiclo()
                                        == grupoActual.getIdCiclo()
                        )

                        .filter(grupo ->
                                !Objects.equals(
                                        grupo.getIdGrupo(),
                                        grupoActual.getIdGrupo()
                                )
                        )

                        .sorted(
                                java.util.Comparator.comparing(
                                        GrupoDirector::getNombreCompleto
                                )
                        )

                        .toList();

        cmbGrupoDestino.setItems(
                FXCollections.observableArrayList(
                        destinos
                )
        );
    }


    // =====================================================
    // INSCRIBIR ALUMNO
    // =====================================================

    @FXML
    private void onInscribirAlumno() {

        try {

            obtenerUsuarioDirector();

            if (inscripcionSeleccionada != null) {

                throw new IllegalStateException(
                        "Limpia el formulario antes de "
                                + "registrar una inscripción."
                );
            }

            AlumnoDirector alumno =
                    cmbAlumno.getValue();

            GrupoDirector grupo =
                    cmbGrupo.getValue();

            if (alumno == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar un alumno."
                );
            }

            if (grupo == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar un grupo."
                );
            }

            LocalDate fechaAsignacion =
                    obtenerFecha(
                            dpFechaAsignacion,
                            "asignación"
                    );

            if (!confirmarOperacion(
                    "Inscribir alumno",
                    "Alumno: "
                            + alumno.getNombreCompleto()
                            + "\nGrupo: "
                            + grupo.getNombreCompleto()
                            + "\nFecha: "
                            + fechaAsignacion
                            + "\n\n¿Deseas registrar la inscripción?")) {

                return;
            }

            inscripcionService.inscribirAlumno(
                    alumno.getIdAlumno(),
                    grupo.getIdGrupo(),
                    fechaAsignacion
            );

            mostrarInformacion(
                    "Alumno inscrito correctamente."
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
    // RETIRAR ALUMNO
    // =====================================================

    @FXML
    private void onRetirarAlumno() {

        try {

            obtenerUsuarioDirector();

            long idInscripcion =
                    obtenerIdInscripcionSeleccionada();

            if (!esInscripcionActiva(
                    inscripcionSeleccionada)) {

                throw new IllegalStateException(
                        "La inscripción ya no se encuentra activa."
                );
            }

            LocalDate fechaRetiro =
                    obtenerFecha(
                            dpFechaRetiro,
                            "retiro"
                    );

            if (!confirmarOperacion(
                    "Retirar alumno",
                    "Se finalizará la inscripción seleccionada.\n\n"
                            + "El historial académico se conservará.\n"
                            + "El estado general del alumno "
                            + "no será modificado.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            inscripcionService.retirarAlumno(
                    idInscripcion,
                    fechaRetiro
            );

            mostrarInformacion(
                    "Inscripción finalizada correctamente."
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
    // CAMBIAR ALUMNO DE GRUPO
    // =====================================================

    @FXML
    private void onCambiarGrupo() {

        try {

            obtenerUsuarioDirector();

            long idInscripcion =
                    obtenerIdInscripcionSeleccionada();

            if (!esInscripcionActiva(
                    inscripcionSeleccionada)) {

                throw new IllegalStateException(
                        "Solo se pueden cambiar de grupo "
                                + "las inscripciones activas."
                );
            }

            GrupoDirector grupoDestino =
                    cmbGrupoDestino.getValue();

            if (grupoDestino == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar el grupo de destino."
                );
            }

            LocalDate fechaCambio =
                    obtenerFecha(
                            dpFechaCambio,
                            "cambio de grupo"
                    );

            if (!confirmarOperacion(
                    "Cambiar de grupo",
                    "Grupo actual: "
                            + obtenerNombreGrupo(
                            inscripcionSeleccionada.getIdGrupo()
                    )
                            + "\nGrupo destino: "
                            + grupoDestino.getNombreCompleto()
                            + "\nFecha: "
                            + fechaCambio
                            + "\n\nSe cerrará la inscripción anterior "
                            + "y se generará una nueva.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            inscripcionService.cambiarGrupo(
                    idInscripcion,
                    grupoDestino.getIdGrupo(),
                    fechaCambio
            );

            mostrarInformacion(
                    "Cambio de grupo realizado correctamente."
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
    // FILTRAR INSCRIPCIONES
    // =====================================================

    @FXML
    private void onFiltrarInscripciones() {

        if (actualizandoComponentes
                || idUsuarioDirector == null) {

            return;
        }

        cargarInscripciones();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        actualizandoComponentes = true;

        try {

            cmbFiltrarAlumno.setValue(null);

            cmbFiltrarGrupo.setValue(null);

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }

        if (idUsuarioDirector != null) {

            cargarInscripciones();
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

            cargarInscripciones();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // RECARGAR DESPUES DE OPERACION
    // =====================================================

    private void recargarDespuesDeOperacion() {

        onActualizarTabla();
    }


    // =====================================================
    // LIMPIAR FORMULARIO
    // =====================================================

    @FXML
    private void onLimpiarFormulario() {

        limpiarFormulario();
    }


    private void limpiarFormulario() {

        tblInscripciones.getSelectionModel()
                .clearSelection();

        inscripcionSeleccionada = null;

        limpiarCampos();

        actualizarBotones();
    }


    private void limpiarCampos() {

        cmbAlumno.setValue(null);

        cmbGrupo.setValue(null);

        cmbGrupoDestino.setValue(null);

        cmbGrupoDestino.getItems().clear();

        dpFechaAsignacion.setValue(LocalDate.now());

        dpFechaRetiro.setValue(LocalDate.now());

        dpFechaCambio.setValue(LocalDate.now());

        lblAlumnoSeleccionado.setText(
                "Sin selección"
        );

        lblGrupoSeleccionado.setText(
                "Sin selección"
        );

        lblEstadoInscripcion.setText(
                "Sin selección"
        );
    }


    // =====================================================
    // ACTUALIZAR BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean hayUsuario =
                idUsuarioDirector != null;

        boolean haySeleccion =
                inscripcionSeleccionada != null;

        boolean inscripcionActiva =
                esInscripcionActiva(
                        inscripcionSeleccionada
                );

        btnInscribir.setDisable(
                !hayUsuario || haySeleccion
        );

        btnRetirar.setDisable(
                !hayUsuario || !inscripcionActiva
        );

        btnCambiarGrupo.setDisable(
                !hayUsuario
                        || !inscripcionActiva
                        || cmbGrupoDestino.getItems().isEmpty()
        );

        cmbAlumno.setDisable(
                !hayUsuario || haySeleccion
        );

        cmbGrupo.setDisable(
                !hayUsuario || haySeleccion
        );

        dpFechaAsignacion.setDisable(
                !hayUsuario || haySeleccion
        );

        dpFechaRetiro.setDisable(
                !hayUsuario || !inscripcionActiva
        );

        dpFechaCambio.setDisable(
                !hayUsuario || !inscripcionActiva
        );

        cmbGrupoDestino.setDisable(
                !hayUsuario || !inscripcionActiva
        );
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalInscripciones.setText(
                "Inscripciones mostradas: "
                        + inscripciones.size()
        );
    }


    // =====================================================
    // OBTENER DATOS DE LOS CATALOGOS
    // =====================================================

    private String obtenerMatricula(
            Long idAlumno) {

        AlumnoDirector alumno =
                alumnosPorId.get(idAlumno);

        return alumno != null
                ? alumno.getMatricula()
                : "No disponible";
    }


    private String obtenerNombreAlumno(
            Long idAlumno) {

        AlumnoDirector alumno =
                alumnosPorId.get(idAlumno);

        return alumno != null
                ? alumno.getNombreCompleto()
                : "Alumno ID: " + idAlumno;
    }


    private String obtenerNombreGrupo(
            Long idGrupo) {

        GrupoDirector grupo =
                gruposPorId.get(idGrupo);

        return grupo != null
                ? grupo.getNombreCompleto()
                : "Grupo ID: " + idGrupo;
    }


    private String obtenerNombreCiclo(
            Long idGrupo) {

        GrupoDirector grupo =
                gruposPorId.get(idGrupo);

        return grupo != null
                ? grupo.getNombreCiclo()
                : "No disponible";
    }


    // =====================================================
    // OBTENER INSCRIPCION SELECCIONADA
    // =====================================================

    private long obtenerIdInscripcionSeleccionada() {

        if (inscripcionSeleccionada == null
                || inscripcionSeleccionada.getId() == null
                || inscripcionSeleccionada.getId() <= 0) {

            throw new IllegalStateException(
                    "Debes seleccionar una inscripción."
            );
        }

        return inscripcionSeleccionada.getId();
    }


    // =====================================================
    // OBTENER DIRECTOR AUTENTICADO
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
    // OBTENER FECHA
    // =====================================================

    private LocalDate obtenerFecha(
            DatePicker componente,
            String operacion) {

        LocalDate fecha =
                componente.getValue();

        if (fecha == null) {

            throw new IllegalArgumentException(
                    "Debes indicar la fecha de "
                            + operacion + "."
            );
        }

        return fecha;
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
                "Error en la administración de inscripciones.",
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