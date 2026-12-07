package com.ric.ric.controller.director;

import com.ric.ric.model.director.AlumnoDirector;
import com.ric.ric.model.director.HistorialAlumnoDirector;
import com.ric.ric.service.director.AlumnoDirectorService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

import java.util.logging.Level;
import java.util.logging.Logger;

public class AlumnoDirectorController {

    // =====================================================
    // SERVICE
    // =====================================================

    private final AlumnoDirectorService alumnoService =
            new AlumnoDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    AlumnoDirectorController.class.getName()
            );


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;


    // =====================================================
    // FILTROS
    // =====================================================

    private static final String TODOS = "Todos";
    private static final String ACTIVOS = "Activos";
    private static final String INACTIVOS = "Inactivos";


    // =====================================================
    // COMPONENTES DEL FORMULARIO
    // =====================================================

    @FXML
    private TextField txtMatricula;

    @FXML
    private TextField txtNombres;

    @FXML
    private TextField txtApellidos;

    @FXML
    private DatePicker dpFechaNacimiento;

    @FXML
    private TextArea txtMotivo;


    // =====================================================
    // COMPONENTES DE BUSQUEDA
    // =====================================================

    @FXML
    private TextField txtBuscarMatricula;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES DE INFORMACION
    // =====================================================

    @FXML
    private Label lblEstadoAlumno;

    @FXML
    private Label lblTipoBaja;

    @FXML
    private Label lblTotalAlumnos;


    // =====================================================
    // BOTONES
    // =====================================================

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnModificar;

    @FXML
    private Button btnBajaTemporal;

    @FXML
    private Button btnBajaDefinitiva;

    @FXML
    private Button btnReincorporar;


    // =====================================================
    // TABLA DE ALUMNOS
    // =====================================================

    @FXML
    private TableView<AlumnoDirector> tblAlumnos;

    @FXML
    private TableColumn<AlumnoDirector, Integer> colIdAlumno;

    @FXML
    private TableColumn<AlumnoDirector, String> colMatricula;

    @FXML
    private TableColumn<AlumnoDirector, String> colNombres;

    @FXML
    private TableColumn<AlumnoDirector, String> colApellidos;

    @FXML
    private TableColumn<AlumnoDirector, LocalDate>
            colFechaNacimiento;

    @FXML
    private TableColumn<AlumnoDirector, String> colEstado;


    // =====================================================
    // LISTA OBSERVABLE
    // =====================================================

    private final ObservableList<AlumnoDirector> alumnos =
            FXCollections.observableArrayList();

    private AlumnoDirector alumnoSeleccionado;


    // =====================================================
    // INICIALIZACION
    // =====================================================

    @FXML
    public void initialize() {

        configurarTabla();

        configurarFiltros();

        configurarSeleccion();

        limpiarFormulario();

        actualizarBotones();
    }


    // =====================================================
    // RECIBIR USUARIO AUTENTICADO
    //
    // Debe invocarse desde el sistema de autenticacion
    // despues de cargar el FXML.
    // =====================================================

    public void establecerUsuarioDirector(
            int idUsuarioDirector) {

        if (idUsuarioDirector <= 0) {

            throw new IllegalArgumentException(
                    "El identificador del Director no es válido."
            );
        }

        this.idUsuarioDirector = idUsuarioDirector;

        actualizarBotones();

        cargarAlumnos();
    }


    // =====================================================
    // CONFIGURAR TABLA
    // =====================================================

    private void configurarTabla() {

        colIdAlumno.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdAlumno()
                )
        );

        colMatricula.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getMatricula()
                )
        );

        colNombres.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombres()
                )
        );

        colApellidos.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getApellidos()
                )
        );

        colFechaNacimiento.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaNacimiento()
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().estaActivo()
                                ? "Activo"
                                : "Inactivo"
                )
        );

        tblAlumnos.setItems(alumnos);
    }


    // =====================================================
    // CONFIGURAR FILTROS
    // =====================================================

    private void configurarFiltros() {

        cmbEstado.setItems(
                FXCollections.observableArrayList(
                        TODOS,
                        ACTIVOS,
                        INACTIVOS
                )
        );

        cmbEstado.setValue(TODOS);
    }


    // =====================================================
    // CONFIGURAR SELECCION
    // =====================================================

    private void configurarSeleccion() {

        tblAlumnos.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            alumnoSeleccionado = actual;

                            if (actual != null) {

                                mostrarAlumno(actual);

                            } else {

                                limpiarCampos();
                            }

                            actualizarBotones();
                        }
                );
    }


    // =====================================================
    // CARGAR ALUMNOS
    // =====================================================

    public void cargarAlumnos() {

        try {

            obtenerUsuarioDirector();

            String filtro = cmbEstado.getValue();

            List<AlumnoDirector> resultado;

            if (ACTIVOS.equals(filtro)) {

                resultado =
                        alumnoService.listarAlumnosActivos();

            } else if (INACTIVOS.equals(filtro)) {

                resultado =
                        alumnoService.listarAlumnosInactivos();

            } else {

                resultado =
                        alumnoService.listarAlumnos();
            }

            limpiarFormulario();

            alumnos.setAll(resultado);

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // MOSTRAR ALUMNO SELECCIONADO
    // =====================================================

    private void mostrarAlumno(
            AlumnoDirector alumno) {

        txtMatricula.setText(
                alumno.getMatricula()
        );

        txtNombres.setText(
                alumno.getNombres()
        );

        txtApellidos.setText(
                alumno.getApellidos()
        );

        dpFechaNacimiento.setValue(
                alumno.getFechaNacimiento()
        );

        txtMotivo.clear();

        lblEstadoAlumno.setText(
                alumno.estaActivo()
                        ? "Activo"
                        : "Inactivo"
        );

        consultarTipoBaja();
    }


    // =====================================================
    // CONSULTAR TIPO DE BAJA
    // =====================================================

    private void consultarTipoBaja() {

        if (alumnoSeleccionado == null
                || idUsuarioDirector == null) {

            lblTipoBaja.setText("Sin información");

            return;
        }

        try {

            String tipoBaja =
                    alumnoService.obtenerTipoBaja(
                            alumnoSeleccionado.getIdAlumno()
                    );

            String descripcion = switch (tipoBaja) {

                case AlumnoDirectorService.SIN_BAJA ->
                        "Sin baja";

                case HistorialAlumnoDirector.BAJA_TEMPORAL ->
                        "Baja temporal";

                case HistorialAlumnoDirector.BAJA_DEFINITIVA ->
                        "Baja definitiva";

                case AlumnoDirectorService.INACTIVO_SIN_HISTORIAL ->
                        "Inactivo sin historial de baja";

                case AlumnoDirectorService.ESTADO_INCONSISTENTE ->
                        "Estado inconsistente";

                default ->
                        "Estado desconocido";
            };

            lblTipoBaja.setText(descripcion);

        } catch (SQLException error) {

            lblTipoBaja.setText(
                    "No disponible"
            );

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            lblTipoBaja.setText(
                    "Requiere revisión"
            );

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // REGISTRAR ALUMNO
    // =====================================================

    @FXML
    private void onRegistrarAlumno() {

        try {

            obtenerUsuarioDirector();

            if (alumnoSeleccionado != null) {

                throw new IllegalStateException(
                        "Limpia el formulario antes de registrar "
                                + "un nuevo alumno."
                );
            }

            AlumnoDirector alumno =
                    new AlumnoDirector();

            alumno.setMatricula(
                    txtMatricula.getText()
            );

            alumno.setNombres(
                    txtNombres.getText()
            );

            alumno.setApellidos(
                    txtApellidos.getText()
            );

            alumno.setFechaNacimiento(
                    dpFechaNacimiento.getValue()
            );

            alumnoService.registrarAlumno(alumno);

            mostrarInformacion(
                    "Alumno registrado correctamente."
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
    // MODIFICAR DATOS PERSONALES
    // =====================================================

    @FXML
    private void onModificarAlumno() {

        try {

            int idAlumno =
                    obtenerIdAlumnoSeleccionado();

            int idUsuario =
                    obtenerUsuarioDirector();

            String motivo =
                    obtenerMotivo();

            if (!confirmarOperacion(
                    "Modificar alumno",
                    "¿Deseas guardar las modificaciones "
                            + "del alumno seleccionado?")) {

                return;
            }

            alumnoService.modificarDatosPersonales(
                    idAlumno,
                    txtMatricula.getText(),
                    txtNombres.getText(),
                    txtApellidos.getText(),
                    dpFechaNacimiento.getValue(),
                    idUsuario,
                    motivo
            );

            mostrarInformacion(
                    "Operación de modificación completada."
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
    // BAJA TEMPORAL
    // =====================================================

    @FXML
    private void onBajaTemporal() {

        try {

            int idAlumno =
                    obtenerIdAlumnoSeleccionado();

            int idUsuario =
                    obtenerUsuarioDirector();

            String motivo =
                    obtenerMotivo();

            if (!confirmarOperacion(
                    "Baja temporal",
                    "El alumno quedará inactivo y sus "
                            + "inscripciones activas serán cerradas.\n\n"
                            + "Podrá reincorporarse posteriormente.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            alumnoService.darBajaTemporal(
                    idAlumno,
                    idUsuario,
                    motivo
            );

            mostrarInformacion(
                    "Baja temporal registrada correctamente."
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
    // BAJA DEFINITIVA
    // =====================================================

    @FXML
    private void onBajaDefinitiva() {

        try {

            int idAlumno =
                    obtenerIdAlumnoSeleccionado();

            int idUsuario =
                    obtenerUsuarioDirector();

            String motivo =
                    obtenerMotivo();

            if (!confirmarOperacion(
                    "Baja definitiva",
                    "El alumno quedará inactivo y sus "
                            + "inscripciones activas serán cerradas.\n\n"
                            + "No podrá reincorporarse mediante "
                            + "el procedimiento ordinario.\n\n"
                            + "¿Confirmas la baja definitiva?")) {

                return;
            }

            alumnoService.darBajaDefinitiva(
                    idAlumno,
                    idUsuario,
                    motivo
            );

            mostrarInformacion(
                    "Baja definitiva registrada correctamente."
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
    // REINCORPORAR ALUMNO
    // =====================================================

    @FXML
    private void onReincorporarAlumno() {

        try {

            int idAlumno =
                    obtenerIdAlumnoSeleccionado();

            int idUsuario =
                    obtenerUsuarioDirector();

            String motivo =
                    obtenerMotivo();

            if (!alumnoService.puedeReincorporarse(
                    idAlumno)) {

                mostrarAdvertencia(
                        "El alumno no cumple las condiciones "
                                + "para reincorporarse."
                );

                return;
            }

            if (!confirmarOperacion(
                    "Reincorporar alumno",
                    "El alumno volverá a estar activo.\n\n"
                            + "Sus inscripciones anteriores "
                            + "no serán restauradas automáticamente.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            alumnoService.reincorporarAlumno(
                    idAlumno,
                    idUsuario,
                    motivo
            );

            mostrarInformacion(
                    "Alumno reincorporado correctamente."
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
    // BUSCAR POR MATRICULA
    // =====================================================

    @FXML
    private void onBuscarAlumno() {

        try {

            obtenerUsuarioDirector();

            Optional<AlumnoDirector> resultado =
                    alumnoService.buscarPorMatricula(
                            txtBuscarMatricula.getText()
                    );

            limpiarFormulario();

            alumnos.clear();

            if (resultado.isPresent()) {

                AlumnoDirector alumno = resultado.get();

                cmbEstado.setValue(TODOS);

                alumnos.setAll(alumno);

                tblAlumnos.getSelectionModel()
                        .select(alumno);

            } else {

                mostrarInformacion(
                        "No se encontró ningún alumno "
                                + "con esa matrícula."
                );
            }

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // FILTRAR ALUMNOS
    // =====================================================

    @FXML
    private void onFiltrarAlumnos() {

        if (idUsuarioDirector == null) {

            return;
        }

        txtBuscarMatricula.clear();

        cargarAlumnos();
    }


    // =====================================================
    // ACTUALIZAR TABLA
    // =====================================================

    @FXML
    private void onActualizarTabla() {

        txtBuscarMatricula.clear();

        cargarAlumnos();
    }


    // =====================================================
    // LIMPIAR FORMULARIO
    // =====================================================

    @FXML
    private void onLimpiarFormulario() {

        limpiarFormulario();
    }


    private void limpiarFormulario() {

        tblAlumnos.getSelectionModel()
                .clearSelection();

        alumnoSeleccionado = null;

        limpiarCampos();

        actualizarBotones();
    }


    private void limpiarCampos() {

        txtMatricula.clear();

        txtNombres.clear();

        txtApellidos.clear();

        dpFechaNacimiento.setValue(null);

        txtMotivo.clear();

        lblEstadoAlumno.setText(
                "Sin selección"
        );

        lblTipoBaja.setText(
                "Sin información"
        );
    }


    // =====================================================
    // RECARGAR DESPUES DE UNA OPERACION
    // =====================================================

    private void recargarDespuesDeOperacion() {

        limpiarFormulario();

        txtBuscarMatricula.clear();

        cargarAlumnos();
    }


    // =====================================================
    // ACTUALIZAR TOTAL DE ALUMNOS MOSTRADOS
    // =====================================================

    private void actualizarTotal() {

        lblTotalAlumnos.setText(
                "Alumnos mostrados: " + alumnos.size()
        );
    }


    // =====================================================
    // CONTROLAR DISPONIBILIDAD DE BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean hayUsuario =
                idUsuarioDirector != null;

        boolean haySeleccion =
                alumnoSeleccionado != null;

        boolean alumnoActivo =
                haySeleccion
                        && alumnoSeleccionado.estaActivo();

        boolean alumnoInactivo =
                haySeleccion
                        && alumnoSeleccionado.estaInactivo();

        btnRegistrar.setDisable(
                !hayUsuario || haySeleccion
        );

        btnModificar.setDisable(
                !hayUsuario || !haySeleccion
        );

        btnBajaTemporal.setDisable(
                !hayUsuario || !alumnoActivo
        );

        btnBajaDefinitiva.setDisable(
                !hayUsuario || !alumnoActivo
        );

        btnReincorporar.setDisable(true);

        if (hayUsuario && alumnoInactivo) {

            try {

                boolean permitido =
                        alumnoService.puedeReincorporarse(
                                alumnoSeleccionado.getIdAlumno()
                        );

                btnReincorporar.setDisable(
                        !permitido
                );

            } catch (SQLException error) {

                manejarErrorSQL(error);

            } catch (IllegalArgumentException |
                     IllegalStateException error) {

                mostrarAdvertencia(error.getMessage());
            }
        }
    }


    // =====================================================
    // OBTENER ALUMNO SELECCIONADO
    // =====================================================

    private int obtenerIdAlumnoSeleccionado() {

        if (alumnoSeleccionado == null
                || alumnoSeleccionado.getIdAlumno() == null
                || alumnoSeleccionado.getIdAlumno() <= 0) {

            throw new IllegalStateException(
                    "Debes seleccionar un alumno."
            );
        }

        return alumnoSeleccionado.getIdAlumno();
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
    // OBTENER MOTIVO
    // =====================================================

    private String obtenerMotivo() {

        String motivo = txtMotivo.getText();

        if (motivo == null || motivo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debes indicar el motivo de la operación."
            );
        }

        return motivo.trim();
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
                "Error en la administración de alumnos.",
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