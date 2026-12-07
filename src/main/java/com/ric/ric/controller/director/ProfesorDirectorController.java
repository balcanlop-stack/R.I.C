package com.ric.ric.controller.director;

import com.ric.ric.model.director.ProfesorDirector;
import com.ric.ric.service.director.ProfesorDirectorService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

import java.util.logging.Level;
import java.util.logging.Logger;

public class ProfesorDirectorController {

    // =====================================================
    // SERVICE Y CONSTANTES
    // =====================================================

    private final ProfesorDirectorService profesorService =
            new ProfesorDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    ProfesorDirectorController.class.getName()
            );

    private static final String TODOS = "Todos";
    private static final String ACTIVOS = "Activos";
    private static final String INACTIVOS = "Inactivos";

    private static final String POR_CORREO = "Correo";
    private static final String POR_EMPLEADO = "Número de empleado";


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;

    private boolean actualizandoComponentes;


    // =====================================================
    // COMPONENTES DEL FORMULARIO
    // =====================================================

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtNumeroEmpleado;


    // =====================================================
    // COMPONENTES DE BUSQUEDA Y FILTROS
    // =====================================================

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbTipoBusqueda;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES INFORMATIVOS
    // =====================================================

    @FXML
    private Label lblIdProfesor;

    @FXML
    private Label lblIdUsuario;

    @FXML
    private Label lblEstadoProfesor;

    @FXML
    private Label lblFechaCreacion;

    @FXML
    private Label lblAsignacionesActivas;

    @FXML
    private Label lblAsignacionesPendientes;

    @FXML
    private Label lblTotalProfesores;


    // =====================================================
    // BOTONES
    // =====================================================

    @FXML
    private Button btnModificar;

    @FXML
    private Button btnActivar;

    @FXML
    private Button btnDesactivar;


    // =====================================================
    // TABLA DE PROFESORES
    // =====================================================

    @FXML
    private TableView<ProfesorDirector> tblProfesores;

    @FXML
    private TableColumn<ProfesorDirector, Integer>
            colIdProfesor;

    @FXML
    private TableColumn<ProfesorDirector, String>
            colNombre;

    @FXML
    private TableColumn<ProfesorDirector, String>
            colCorreo;

    @FXML
    private TableColumn<ProfesorDirector, String>
            colNumeroEmpleado;

    @FXML
    private TableColumn<ProfesorDirector, String>
            colEstado;

    @FXML
    private TableColumn<ProfesorDirector, LocalDateTime>
            colFechaCreacion;


    // =====================================================
    // LISTA OBSERVABLE Y SELECCION
    // =====================================================

    private final ObservableList<ProfesorDirector> profesores =
            FXCollections.observableArrayList();

    private ProfesorDirector profesorSeleccionado;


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

        limpiarFormulario();

        cargarProfesores();
    }


    // =====================================================
    // CONFIGURAR TABLA
    // =====================================================

    private void configurarTabla() {

        colIdProfesor.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdProfesor()
                )
        );

        colNombre.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombre()
                )
        );

        colCorreo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getCorreo()
                )
        );

        colNumeroEmpleado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        textoVisible(
                                dato.getValue().getNumeroEmpleado()
                        )
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().estaActivo()
                                ? "Activo"
                                : "Inactivo"
                )
        );

        colFechaCreacion.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getFechaCreacion()
                )
        );

        tblProfesores.setItems(profesores);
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

        cmbTipoBusqueda.setItems(
                FXCollections.observableArrayList(
                        POR_CORREO,
                        POR_EMPLEADO
                )
        );

        cmbTipoBusqueda.setValue(POR_CORREO);

        cmbEstado.setEditable(false);

        cmbTipoBusqueda.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR SELECCION
    // =====================================================

    private void configurarSeleccion() {

        tblProfesores.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            profesorSeleccionado = actual;

                            if (actual != null) {

                                mostrarProfesor(actual);

                            } else {

                                limpiarCampos();
                            }

                            actualizarBotones();
                        }
                );
    }


    // =====================================================
    // CARGAR PROFESORES
    // =====================================================

    public void cargarProfesores() {

        try {

            obtenerUsuarioDirector();

            String estado = cmbEstado.getValue();

            List<ProfesorDirector> resultado;

            if (ACTIVOS.equals(estado)) {

                resultado =
                        profesorService.listarProfesoresActivos();

            } else if (INACTIVOS.equals(estado)) {

                resultado =
                        profesorService.listarProfesoresInactivos();

            } else {

                resultado =
                        profesorService.listarProfesores();
            }

            limpiarFormulario();

            profesores.setAll(resultado);

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // MOSTRAR PROFESOR SELECCIONADO
    // =====================================================

    private void mostrarProfesor(
            ProfesorDirector profesor) {

        txtNombre.setText(
                profesor.getNombre()
        );

        txtCorreo.setText(
                profesor.getCorreo()
        );

        txtNumeroEmpleado.setText(
                profesor.getNumeroEmpleado() != null
                        ? profesor.getNumeroEmpleado()
                        : ""
        );

        lblIdProfesor.setText(
                String.valueOf(
                        profesor.getIdProfesor()
                )
        );

        lblIdUsuario.setText(
                String.valueOf(
                        profesor.getIdUsuario()
                )
        );

        lblEstadoProfesor.setText(
                profesor.estaActivo()
                        ? "Activo"
                        : "Inactivo"
        );

        lblFechaCreacion.setText(
                profesor.getFechaCreacion() != null
                        ? profesor.getFechaCreacion()
                        .toString()
                        .replace("T", " ")
                        : "Sin información"
        );

        consultarRestricciones();
    }


    // =====================================================
    // CONSULTAR ASIGNACIONES DOCENTES
    // =====================================================

    private void consultarRestricciones() {

        lblAsignacionesActivas.setText(
                "Sin información"
        );

        lblAsignacionesPendientes.setText(
                "Sin información"
        );

        if (profesorSeleccionado == null
                || idUsuarioDirector == null) {

            return;
        }

        try {

            int idProfesor =
                    obtenerIdProfesorSeleccionado();

            boolean tieneActivas =
                    profesorService
                            .tieneAsignacionesDocentesActivas(
                                    idProfesor
                            );

            boolean tienePendientes =
                    profesorService
                            .tieneAsignacionesDocentesPendientes(
                                    idProfesor
                            );

            lblAsignacionesActivas.setText(
                    tieneActivas ? "Sí" : "No"
            );

            lblAsignacionesPendientes.setText(
                    tienePendientes ? "Sí" : "No"
            );

        } catch (SQLException error) {

            lblAsignacionesActivas.setText(
                    "No disponible"
            );

            lblAsignacionesPendientes.setText(
                    "No disponible"
            );

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // MODIFICAR PROFESOR
    // =====================================================

    @FXML
    private void onModificarProfesor() {

        try {

            obtenerUsuarioDirector();

            int idProfesor =
                    obtenerIdProfesorSeleccionado();

            String nombre =
                    txtNombre.getText();

            String correo =
                    txtCorreo.getText();

            String numeroEmpleado =
                    txtNumeroEmpleado.getText();

            // El numero de empleado es opcional.

            if (numeroEmpleado != null
                    && numeroEmpleado.isBlank()) {

                numeroEmpleado = null;
            }

            if (!confirmarOperacion(
                    "Modificar profesor",
                    "Se actualizarán los datos del profesor:\n\n"
                            + profesorSeleccionado.getNombre()
                            + "\n\nNo se modificará su contraseña, "
                            + "rol ni historial académico.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            profesorService.modificarProfesor(
                    idProfesor,
                    nombre,
                    correo,
                    numeroEmpleado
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
    // ACTIVAR PROFESOR
    // =====================================================

    @FXML
    private void onActivarProfesor() {

        try {

            obtenerUsuarioDirector();

            int idProfesor =
                    obtenerIdProfesorSeleccionado();

            if (profesorSeleccionado.estaActivo()) {

                throw new IllegalStateException(
                        "El profesor ya se encuentra activo."
                );
            }

            if (!confirmarOperacion(
                    "Activar profesor",
                    "Se reactivará la cuenta del profesor:\n\n"
                            + profesorSeleccionado.getNombre()
                            + "\n\nNo se restaurarán automáticamente "
                            + "sus asignaciones anteriores.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            profesorService.activarProfesor(
                    idProfesor
            );

            mostrarInformacion(
                    "Profesor activado correctamente."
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
    // DESACTIVAR PROFESOR
    //
    // Se conserva el bloqueo estricto establecido
    // en ProfesorDirectorService.
    // =====================================================

    @FXML
    private void onDesactivarProfesor() {

        try {

            obtenerUsuarioDirector();

            int idProfesor =
                    obtenerIdProfesorSeleccionado();

            if (profesorSeleccionado.estaInactivo()) {

                throw new IllegalStateException(
                        "El profesor ya se encuentra inactivo."
                );
            }

            if (!confirmarOperacion(
                    "Desactivar profesor",
                    "Se desactivará la cuenta del profesor:\n\n"
                            + profesorSeleccionado.getNombre()
                            + "\n\nLa información académica "
                            + "se conservará.\n\n"
                            + "No se permitirá la desactivación "
                            + "si existen asignaciones docentes "
                            + "activas o programadas.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            // Las validaciones definitivas se realizan
            // dentro de la transaccion del Service.

            profesorService.desactivarProfesor(
                    idProfesor
            );

            mostrarInformacion(
                    "Profesor desactivado correctamente."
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
    // BUSCAR PROFESOR
    // =====================================================

    @FXML
    private void onBuscarProfesor() {

        try {

            obtenerUsuarioDirector();

            String texto =
                    txtBuscar.getText();

            if (texto == null || texto.isBlank()) {

                throw new IllegalArgumentException(
                        "Debes introducir un criterio de búsqueda."
                );
            }

            texto = texto.strip();

            String tipoBusqueda =
                    cmbTipoBusqueda.getValue();

            Optional<ProfesorDirector> resultado;

            if (POR_CORREO.equals(tipoBusqueda)) {

                resultado =
                        profesorService.buscarPorCorreo(
                                texto
                        );

            } else if (POR_EMPLEADO.equals(tipoBusqueda)) {

                resultado =
                        profesorService.buscarPorNumeroEmpleado(
                                texto
                        );

            } else {

                throw new IllegalArgumentException(
                        "Selecciona un tipo de búsqueda."
                );
            }

            limpiarFormulario();

            profesores.clear();

            if (resultado.isPresent()
                    && coincideEstado(
                    resultado.get(),
                    cmbEstado.getValue()
            )) {

                ProfesorDirector profesor =
                        resultado.get();

                profesores.setAll(profesor);

                tblProfesores.getSelectionModel()
                        .select(profesor);

            } else {

                mostrarInformacion(
                        "No se encontró ningún profesor "
                                + "con los criterios indicados."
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
    // COMPROBAR FILTRO DE ESTADO
    // =====================================================

    private boolean coincideEstado(
            ProfesorDirector profesor,
            String estado) {

        if (ACTIVOS.equals(estado)) {

            return profesor.estaActivo();
        }

        if (INACTIVOS.equals(estado)) {

            return profesor.estaInactivo();
        }

        return true;
    }


    // =====================================================
    // FILTRAR PROFESORES
    // =====================================================

    @FXML
    private void onFiltrarProfesores() {

        if (actualizandoComponentes
                || idUsuarioDirector == null) {

            return;
        }

        txtBuscar.clear();

        cargarProfesores();
    }


    // =====================================================
    // ACTUALIZAR TABLA
    // =====================================================

    @FXML
    private void onActualizarTabla() {

        txtBuscar.clear();

        cargarProfesores();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        actualizandoComponentes = true;

        try {

            txtBuscar.clear();

            cmbEstado.setValue(TODOS);

            cmbTipoBusqueda.setValue(POR_CORREO);

        } finally {

            actualizandoComponentes = false;
        }

        if (idUsuarioDirector != null) {

            cargarProfesores();
        }
    }


    // =====================================================
    // CONSULTAR RESTRICCIONES MANUALMENTE
    // =====================================================

    @FXML
    private void onConsultarRestricciones() {

        try {

            obtenerUsuarioDirector();

            obtenerIdProfesorSeleccionado();

            consultarRestricciones();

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

        tblProfesores.getSelectionModel()
                .clearSelection();

        profesorSeleccionado = null;

        limpiarCampos();

        actualizarBotones();
    }


    private void limpiarCampos() {

        txtNombre.clear();

        txtCorreo.clear();

        txtNumeroEmpleado.clear();

        lblIdProfesor.setText(
                "Sin selección"
        );

        lblIdUsuario.setText(
                "Sin selección"
        );

        lblEstadoProfesor.setText(
                "Sin selección"
        );

        lblFechaCreacion.setText(
                "Sin información"
        );

        lblAsignacionesActivas.setText(
                "Sin información"
        );

        lblAsignacionesPendientes.setText(
                "Sin información"
        );
    }


    // =====================================================
    // RECARGAR DESPUES DE UNA OPERACION
    // =====================================================

    private void recargarDespuesDeOperacion() {

        limpiarFormulario();

        txtBuscar.clear();

        cargarProfesores();
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalProfesores.setText(
                "Profesores mostrados: "
                        + profesores.size()
        );
    }


    // =====================================================
    // CONTROLAR DISPONIBILIDAD DE BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean hayUsuario =
                idUsuarioDirector != null;

        boolean haySeleccion =
                profesorSeleccionado != null;

        boolean profesorActivo =
                haySeleccion
                        && profesorSeleccionado.estaActivo();

        boolean profesorInactivo =
                haySeleccion
                        && profesorSeleccionado.estaInactivo();

        btnModificar.setDisable(
                !hayUsuario || !haySeleccion
        );

        btnActivar.setDisable(
                !hayUsuario || !profesorInactivo
        );

        btnDesactivar.setDisable(
                !hayUsuario || !profesorActivo
        );

        txtNombre.setDisable(
                !hayUsuario || !haySeleccion
        );

        txtCorreo.setDisable(
                !hayUsuario || !haySeleccion
        );

        txtNumeroEmpleado.setDisable(
                !hayUsuario || !haySeleccion
        );
    }


    // =====================================================
    // OBTENER PROFESOR SELECCIONADO
    // =====================================================

    private int obtenerIdProfesorSeleccionado() {

        if (profesorSeleccionado == null
                || profesorSeleccionado.getIdProfesor() == null
                || profesorSeleccionado.getIdProfesor() <= 0) {

            throw new IllegalStateException(
                    "Debes seleccionar un profesor."
            );
        }

        return profesorSeleccionado.getIdProfesor();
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

        if (texto == null || texto.isBlank()) {

            return "Sin información";
        }

        return texto;
    }


    // =====================================================
    // CONFIRMAR OPERACIONES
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
                "Error en la administración de profesores.",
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