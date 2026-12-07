package com.ric.ric.controller.director;

import com.ric.ric.model.director.AlumnoDirector;
import com.ric.ric.model.director.HistorialAlumnoDirector;

import com.ric.ric.service.director.AlumnoDirectorService;
import com.ric.ric.service.director.HistorialAlumnoDirectorService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import java.util.logging.Level;
import java.util.logging.Logger;

public class HistorialAlumnoDirectorController {

    // =====================================================
    // SERVICES Y CONSTANTES
    // =====================================================

    private final HistorialAlumnoDirectorService historialService =
            new HistorialAlumnoDirectorService();

    private final AlumnoDirectorService alumnoService =
            new AlumnoDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    HistorialAlumnoDirectorController.class.getName()
            );

    private static final String TODOS = "Todos";

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;

    private boolean actualizandoComponentes;


    // =====================================================
    // COMPONENTES DE FILTROS
    // =====================================================

    @FXML
    private ComboBox<AlumnoDirector> cmbFiltrarAlumno;

    @FXML
    private ComboBox<String> cmbTipoModificacion;

    @FXML
    private ComboBox<String> cmbCampoModificado;

    @FXML
    private TextField txtFiltrarUsuario;

    @FXML
    private TextField txtBuscarMatricula;

    @FXML
    private DatePicker dpFechaDesde;

    @FXML
    private DatePicker dpFechaHasta;


    // =====================================================
    // COMPONENTES INFORMATIVOS
    // =====================================================

    @FXML
    private Label lblIdHistorial;

    @FXML
    private Label lblAlumno;

    @FXML
    private Label lblMatricula;

    @FXML
    private Label lblUsuarioResponsable;

    @FXML
    private Label lblTipoModificacion;

    @FXML
    private Label lblCampoModificado;

    @FXML
    private Label lblFechaModificacion;

    @FXML
    private Label lblTotalRegistros;

    @FXML
    private TextArea txtValorAnterior;

    @FXML
    private TextArea txtValorNuevo;

    @FXML
    private TextArea txtMotivo;


    // =====================================================
    // TABLA DE HISTORIAL
    // =====================================================

    @FXML
    private TableView<HistorialAlumnoDirector> tblHistorial;

    @FXML
    private TableColumn<HistorialAlumnoDirector, Integer>
            colIdHistorial;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colMatricula;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colAlumno;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colUsuarioResponsable;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colTipoModificacion;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colCampoModificado;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colValorAnterior;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colValorNuevo;

    @FXML
    private TableColumn<HistorialAlumnoDirector, String>
            colMotivo;

    @FXML
    private TableColumn<HistorialAlumnoDirector, LocalDateTime>
            colFechaModificacion;


    // =====================================================
    // LISTA OBSERVABLE Y SELECCION
    // =====================================================

    private final ObservableList<HistorialAlumnoDirector>
            historial = FXCollections.observableArrayList();

    private HistorialAlumnoDirector historialSeleccionado;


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

            configurarCamposConsulta();

            limpiarDetalle();

            actualizarTotal();

        } finally {

            actualizandoComponentes = false;
        }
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

        colIdHistorial.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdHistorial()
                )
        );

        colMatricula.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getMatriculaAlumno()
                )
        );

        colAlumno.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreAlumno()
                )
        );

        colUsuarioResponsable.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreUsuario()
                )
        );

        colTipoModificacion.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreTipoModificacion()
                )
        );

        colCampoModificado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreCampoModificado()
                )
        );

        colValorAnterior.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getValorAnteriorVisible()
                )
        );

        colValorNuevo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getValorNuevoVisible()
                )
        );

        colMotivo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getMotivo()
                )
        );

        colFechaModificacion.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaModificacion()
                )
        );

        colFechaModificacion.setCellFactory(
                columna -> new TableCell<>() {

                    @Override
                    protected void updateItem(
                            LocalDateTime fecha,
                            boolean vacio) {

                        super.updateItem(fecha, vacio);

                        setText(
                                vacio || fecha == null
                                        ? null
                                        : fecha.format(FORMATO_FECHA)
                        );
                    }
                }
        );

        tblHistorial.setItems(historial);

        tblHistorial.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR FILTROS
    // =====================================================

    private void configurarFiltros() {

        cmbTipoModificacion.setItems(
                FXCollections.observableArrayList(
                        TODOS,
                        HistorialAlumnoDirector.MODIFICACION_DATOS,
                        HistorialAlumnoDirector.BAJA_TEMPORAL,
                        HistorialAlumnoDirector.BAJA_DEFINITIVA,
                        HistorialAlumnoDirector.REINCORPORACION
                )
        );

        cmbTipoModificacion.setConverter(
                new StringConverter<>() {

                    @Override
                    public String toString(String valor) {

                        return obtenerNombreTipo(valor);
                    }

                    @Override
                    public String fromString(String texto) {

                        return texto;
                    }
                }
        );

        cmbCampoModificado.setItems(
                FXCollections.observableArrayList(
                        TODOS,
                        HistorialAlumnoDirector.CAMPO_MATRICULA,
                        HistorialAlumnoDirector.CAMPO_NOMBRES,
                        HistorialAlumnoDirector.CAMPO_APELLIDOS,
                        HistorialAlumnoDirector.CAMPO_FECHA_NACIMIENTO,
                        HistorialAlumnoDirector.CAMPO_ESTADO
                )
        );

        cmbCampoModificado.setConverter(
                new StringConverter<>() {

                    @Override
                    public String toString(String valor) {

                        return obtenerNombreCampo(valor);
                    }

                    @Override
                    public String fromString(String texto) {

                        return texto;
                    }
                }
        );

        cmbFiltrarAlumno.setConverter(
                new StringConverter<>() {

                    @Override
                    public String toString(AlumnoDirector alumno) {

                        if (alumno == null) {

                            return "";
                        }

                        return alumno.getMatricula()
                                + " - "
                                + alumno.getNombreCompleto();
                    }

                    @Override
                    public AlumnoDirector fromString(String texto) {

                        return null;
                    }
                }
        );

        cmbTipoModificacion.setValue(TODOS);

        cmbCampoModificado.setValue(TODOS);

        cmbTipoModificacion.setEditable(false);

        cmbCampoModificado.setEditable(false);

        cmbFiltrarAlumno.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR CAMPOS DE SOLO LECTURA
    // =====================================================

    private void configurarCamposConsulta() {

        txtValorAnterior.setEditable(false);

        txtValorNuevo.setEditable(false);

        txtMotivo.setEditable(false);

        txtValorAnterior.setWrapText(true);

        txtValorNuevo.setWrapText(true);

        txtMotivo.setWrapText(true);
    }


    // =====================================================
    // CARGAR CATALOGO DE ALUMNOS
    //
    // Incluye alumnos activos e inactivos.
    // =====================================================

    private void cargarCatalogoAlumnos()
            throws SQLException {

        List<AlumnoDirector> alumnos =
                alumnoService.listarAlumnos();

        AlumnoDirector seleccionado =
                cmbFiltrarAlumno.getValue();

        Integer idAnterior =
                seleccionado != null
                        ? seleccionado.getIdAlumno()
                        : null;

        actualizandoComponentes = true;

        try {

            cmbFiltrarAlumno.setItems(
                    FXCollections.observableArrayList(alumnos)
            );

            cmbFiltrarAlumno.setValue(
                    alumnos.stream()

                            .filter(alumno ->
                                    idAnterior != null
                                            && Objects.equals(
                                            alumno.getIdAlumno(),
                                            idAnterior
                                    )
                            )

                            .findFirst()

                            .orElse(null)
            );

        } finally {

            actualizandoComponentes = false;
        }
    }


    // =====================================================
    // CONFIGURAR SELECCION
    // =====================================================

    private void configurarSeleccion() {

        tblHistorial.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            historialSeleccionado = actual;

                            if (actual != null) {

                                mostrarRegistro(actual);

                            } else {

                                limpiarCampos();
                            }
                        }
                );
    }


    // =====================================================
    // CARGAR HISTORIAL
    // =====================================================

    public void cargarHistorial() {

        try {

            obtenerUsuarioDirector();

            AlumnoDirector alumno =
                    cmbFiltrarAlumno.getValue();

            Integer idAlumno =
                    alumno != null
                            ? alumno.getIdAlumno()
                            : null;

            Integer idUsuario =
                    obtenerIdUsuarioOpcional();

            String tipo =
                    cmbTipoModificacion.getValue();

            String campo =
                    cmbCampoModificado.getValue();

            LocalDate fechaDesde =
                    dpFechaDesde.getValue();

            LocalDate fechaHasta =
                    dpFechaHasta.getValue();

            validarRangoFechas(fechaDesde, fechaHasta);

            List<HistorialAlumnoDirector> resultado;

            // Seleccionar la consulta mas especifica
            // disponible en el Service.

            if (idAlumno != null && esFiltroEspecifico(tipo)) {

                resultado =
                        historialService.listarHistorialPorAlumnoYTipo(
                                idAlumno,
                                tipo
                        );

            } else if (idAlumno != null) {

                resultado =
                        historialService.listarHistorialPorAlumno(
                                idAlumno
                        );

            } else if (idUsuario != null) {

                resultado =
                        historialService.listarHistorialPorUsuario(
                                idUsuario
                        );

            } else if (esFiltroEspecifico(tipo)) {

                resultado =
                        historialService.listarHistorialPorTipo(
                                tipo
                        );

            } else if (esFiltroEspecifico(campo)) {

                resultado =
                        historialService.listarHistorialPorCampo(
                                campo
                        );

            } else {

                resultado =
                        historialService.listarHistorial();
            }

            // Combinar los filtros restantes.

            resultado = resultado.stream()

                    .filter(registro ->
                            idAlumno == null
                                    || registro.getIdAlumno()
                                    == idAlumno
                    )

                    .filter(registro ->
                            idUsuario == null
                                    || registro.getIdUsuario()
                                    == idUsuario
                    )

                    .filter(registro ->
                            !esFiltroEspecifico(tipo)
                                    || Objects.equals(
                                    registro.getTipoModificacion(),
                                    tipo
                            )
                    )

                    .filter(registro ->
                            !esFiltroEspecifico(campo)
                                    || Objects.equals(
                                    registro.getCampoModificado(),
                                    campo
                            )
                    )

                    .filter(registro ->
                            coincideRangoFechas(
                                    registro,
                                    fechaDesde,
                                    fechaHasta
                            )
                    )

                    .toList();

            limpiarDetalle();

            historial.setAll(resultado);

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // MOSTRAR REGISTRO SELECCIONADO
    // =====================================================

    private void mostrarRegistro(
            HistorialAlumnoDirector registro) {

        lblIdHistorial.setText(
                String.valueOf(registro.getIdHistorial())
        );

        lblAlumno.setText(
                textoVisible(registro.getNombreAlumno())
        );

        lblMatricula.setText(
                textoVisible(registro.getMatriculaAlumno())
        );

        lblUsuarioResponsable.setText(
                textoVisible(registro.getNombreUsuario())
                        + " | ID: "
                        + registro.getIdUsuario()
        );

        lblTipoModificacion.setText(
                registro.getNombreTipoModificacion()
        );

        lblCampoModificado.setText(
                registro.getNombreCampoModificado()
        );

        lblFechaModificacion.setText(
                registro.getFechaModificacion() != null

                        ? registro.getFechaModificacion()
                        .format(FORMATO_FECHA)

                        : "Sin información"
        );

        txtValorAnterior.setText(
                registro.getValorAnteriorVisible()
        );

        txtValorNuevo.setText(
                registro.getValorNuevoVisible()
        );

        txtMotivo.setText(
                textoVisible(registro.getMotivo())
        );
    }


    // =====================================================
    // BUSCAR HISTORIAL POR MATRICULA
    // =====================================================

    @FXML
    private void onBuscarPorMatricula() {

        try {

            obtenerUsuarioDirector();

            String matricula =
                    txtBuscarMatricula.getText();

            if (matricula == null || matricula.isBlank()) {

                throw new IllegalArgumentException(
                        "Debes introducir una matrícula."
                );
            }

            Optional<AlumnoDirector> resultado =
                    alumnoService.buscarPorMatricula(
                            matricula.strip()
                    );

            if (resultado.isEmpty()) {

                mostrarInformacion(
                        "No se encontró ningún alumno "
                                + "con la matrícula indicada."
                );

                return;
            }

            filtrarPorAlumno(
                    resultado.get().getIdAlumno()
            );

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // FILTRAR DESDE OTRO CONTROLADOR
    // =====================================================

    public void filtrarPorAlumno(int idAlumno) {

        obtenerUsuarioDirector();

        if (idAlumno <= 0) {

            throw new IllegalArgumentException(
                    "El identificador del alumno no es válido."
            );
        }

        Optional<AlumnoDirector> resultado =
                cmbFiltrarAlumno.getItems()
                        .stream()

                        .filter(alumno ->
                                Objects.equals(
                                        alumno.getIdAlumno(),
                                        idAlumno
                                )
                        )

                        .findFirst();

        if (resultado.isEmpty()) {

            mostrarAdvertencia(
                    "El alumno no está disponible en el catálogo. "
                            + "Actualiza la información."
            );

            return;
        }

        actualizandoComponentes = true;

        try {

            cmbFiltrarAlumno.setValue(resultado.get());

            cmbTipoModificacion.setValue(TODOS);

            cmbCampoModificado.setValue(TODOS);

            txtFiltrarUsuario.clear();

            txtBuscarMatricula.setText(
                    resultado.get().getMatricula()
            );

            dpFechaDesde.setValue(null);

            dpFechaHasta.setValue(null);

        } finally {

            actualizandoComponentes = false;
        }

        cargarHistorial();
    }


    // =====================================================
    // CONSULTAR ULTIMO CAMBIO DE ESTADO
    // =====================================================

    @FXML
    private void onConsultarUltimoCambioEstado() {

        try {

            obtenerUsuarioDirector();

            AlumnoDirector alumno =
                    cmbFiltrarAlumno.getValue();

            if (alumno == null) {

                throw new IllegalArgumentException(
                        "Debes seleccionar un alumno."
                );
            }

            Optional<HistorialAlumnoDirector> resultado =
                    historialService.buscarUltimoCambioEstado(
                            alumno.getIdAlumno()
                    );

            if (resultado.isEmpty()) {

                mostrarInformacion(
                        "El alumno no tiene cambios "
                                + "de estado registrados."
                );

                return;
            }

            HistorialAlumnoDirector registro =
                    resultado.get();

            limpiarDetalle();

            mostrarRegistro(registro);

            historialSeleccionado = registro;

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // VALIDAR RANGO DE FECHAS
    // =====================================================

    private void validarRangoFechas(
            LocalDate desde,
            LocalDate hasta) {

        if (desde != null
                && hasta != null
                && hasta.isBefore(desde)) {

            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior "
                            + "a la fecha inicial."
            );
        }
    }


    private boolean coincideRangoFechas(
            HistorialAlumnoDirector registro,
            LocalDate desde,
            LocalDate hasta) {

        if (desde == null && hasta == null) {

            return true;
        }

        if (registro.getFechaModificacion() == null) {

            return false;
        }

        LocalDate fecha =
                registro.getFechaModificacion().toLocalDate();

        return (desde == null || !fecha.isBefore(desde))

                && (hasta == null || !fecha.isAfter(hasta));
    }


    // =====================================================
    // VALIDAR FILTRO DE USUARIO
    // =====================================================

    private Integer obtenerIdUsuarioOpcional() {

        String texto =
                txtFiltrarUsuario.getText();

        if (texto == null || texto.isBlank()) {

            return null;
        }

        try {

            int idUsuario =
                    Integer.parseInt(texto.strip());

            if (idUsuario <= 0) {

                throw new IllegalArgumentException(
                        "El ID del usuario debe ser mayor que cero."
                );
            }

            return idUsuario;

        } catch (NumberFormatException error) {

            throw new IllegalArgumentException(
                    "El ID del usuario debe ser "
                            + "un número entero válido."
            );
        }
    }


    private boolean esFiltroEspecifico(String valor) {

        return valor != null

                && !valor.isBlank()

                && !TODOS.equals(valor);
    }


    // =====================================================
    // FILTRAR HISTORIAL
    // =====================================================

    @FXML
    private void onFiltrarHistorial() {

        if (actualizandoComponentes
                || idUsuarioDirector == null) {

            return;
        }

        cargarHistorial();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        actualizandoComponentes = true;

        try {

            cmbFiltrarAlumno.setValue(null);

            cmbTipoModificacion.setValue(TODOS);

            cmbCampoModificado.setValue(TODOS);

            txtFiltrarUsuario.clear();

            txtBuscarMatricula.clear();

            dpFechaDesde.setValue(null);

            dpFechaHasta.setValue(null);

        } finally {

            actualizandoComponentes = false;
        }

        if (idUsuarioDirector != null) {

            cargarHistorial();
        }
    }


    // =====================================================
    // ACTUALIZAR TABLA
    // =====================================================

    @FXML
    private void onActualizarTabla() {

        try {

            obtenerUsuarioDirector();

            cargarCatalogoAlumnos();

            cargarHistorial();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // LIMPIAR DETALLE
    // =====================================================

    @FXML
    private void onLimpiarDetalle() {

        limpiarDetalle();
    }


    private void limpiarDetalle() {

        tblHistorial.getSelectionModel()
                .clearSelection();

        historialSeleccionado = null;

        limpiarCampos();
    }


    private void limpiarCampos() {

        lblIdHistorial.setText("Sin selección");

        lblAlumno.setText("Sin selección");

        lblMatricula.setText("Sin información");

        lblUsuarioResponsable.setText("Sin información");

        lblTipoModificacion.setText("Sin información");

        lblCampoModificado.setText("Sin información");

        lblFechaModificacion.setText("Sin información");

        txtValorAnterior.clear();

        txtValorNuevo.clear();

        txtMotivo.clear();
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalRegistros.setText(
                "Registros mostrados: "
                        + historial.size()
        );
    }


    // =====================================================
    // NOMBRES VISIBLES DE LOS TIPOS
    // =====================================================

    private String obtenerNombreTipo(String tipo) {

        if (tipo == null) {

            return "";
        }

        return switch (tipo) {

            case HistorialAlumnoDirector.MODIFICACION_DATOS ->
                    "Modificación de datos";

            case HistorialAlumnoDirector.BAJA_TEMPORAL ->
                    "Baja temporal";

            case HistorialAlumnoDirector.BAJA_DEFINITIVA ->
                    "Baja definitiva";

            case HistorialAlumnoDirector.REINCORPORACION ->
                    "Reincorporación";

            default -> tipo;
        };
    }


    // =====================================================
    // NOMBRES VISIBLES DE LOS CAMPOS
    // =====================================================

    private String obtenerNombreCampo(String campo) {

        if (campo == null) {

            return "";
        }

        return switch (campo) {

            case HistorialAlumnoDirector.CAMPO_MATRICULA ->
                    "Matrícula";

            case HistorialAlumnoDirector.CAMPO_NOMBRES ->
                    "Nombres";

            case HistorialAlumnoDirector.CAMPO_APELLIDOS ->
                    "Apellidos";

            case HistorialAlumnoDirector.CAMPO_FECHA_NACIMIENTO ->
                    "Fecha de nacimiento";

            case HistorialAlumnoDirector.CAMPO_ESTADO ->
                    "Estado";

            default -> campo;
        };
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
    // MOSTRAR TEXTO OPCIONAL
    // =====================================================

    private String textoVisible(String texto) {

        return texto == null || texto.isBlank()

                ? "Sin información"

                : texto;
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
                "Error en la consulta del historial de alumnos.",
                error
        );

        mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error de base de datos",
                "No fue posible consultar el historial "
                        + "de modificaciones.\n\n"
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