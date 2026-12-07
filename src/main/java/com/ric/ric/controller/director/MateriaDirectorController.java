package com.ric.ric.controller.director;

import com.ric.ric.model.director.MateriaDirector;
import com.ric.ric.service.director.MateriaDirectorService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

import java.util.List;
import java.util.Optional;

import java.util.logging.Level;
import java.util.logging.Logger;

public class MateriaDirectorController {

    // =====================================================
    // SERVICE Y CONSTANTES
    // =====================================================

    private final MateriaDirectorService materiaService =
            new MateriaDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    MateriaDirectorController.class.getName()
            );

    private static final String TODAS = "Todas";
    private static final String ACTIVAS = "Activas";
    private static final String INACTIVAS = "Inactivas";


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;

    private boolean actualizandoComponentes;


    // =====================================================
    // COMPONENTES DE BUSQUEDA Y FILTROS
    // =====================================================

    @FXML
    private TextField txtBuscarNombre;

    @FXML
    private TextField txtFiltrarUsuarioRegistro;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES DE CONSULTA
    // =====================================================

    @FXML
    private Label lblIdMateria;

    @FXML
    private Label lblNombreMateria;

    @FXML
    private TextArea txtDescripcion;

    @FXML
    private Label lblEstadoMateria;

    @FXML
    private Label lblIdUsuarioRegistro;

    @FXML
    private Label lblTotalMaterias;


    // =====================================================
    // TABLA DE MATERIAS
    // =====================================================

    @FXML
    private TableView<MateriaDirector> tblMaterias;

    @FXML
    private TableColumn<MateriaDirector, Integer>
            colIdMateria;

    @FXML
    private TableColumn<MateriaDirector, String>
            colNombre;

    @FXML
    private TableColumn<MateriaDirector, String>
            colDescripcion;

    @FXML
    private TableColumn<MateriaDirector, Integer>
            colUsuarioRegistro;

    @FXML
    private TableColumn<MateriaDirector, String>
            colEstado;


    // =====================================================
    // LISTA OBSERVABLE Y SELECCION
    // =====================================================

    private final ObservableList<MateriaDirector> materias =
            FXCollections.observableArrayList();

    private MateriaDirector materiaSeleccionada;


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

            txtDescripcion.setEditable(false);

            txtDescripcion.setWrapText(true);

            limpiarFormulario();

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

        limpiarFormulario();

        cargarMaterias();
    }


    // =====================================================
    // CONFIGURAR TABLA
    // =====================================================

    private void configurarTabla() {

        colIdMateria.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdMateria()
                )
        );

        colNombre.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombre()
                )
        );

        colDescripcion.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        textoVisible(
                                dato.getValue().getDescripcion()
                        )
                )
        );

        colUsuarioRegistro.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdUsuarioRegistro()
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().estaActiva()
                                ? "Activa"
                                : "Inactiva"
                )
        );

        tblMaterias.setItems(materias);

        tblMaterias.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR FILTROS
    // =====================================================

    private void configurarFiltros() {

        cmbEstado.setItems(
                FXCollections.observableArrayList(
                        TODAS,
                        ACTIVAS,
                        INACTIVAS
                )
        );

        cmbEstado.setValue(TODAS);

        cmbEstado.setEditable(false);
    }


    // =====================================================
    // CONFIGURAR SELECCION
    // =====================================================

    private void configurarSeleccion() {

        tblMaterias.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            materiaSeleccionada = actual;

                            if (actual != null) {

                                mostrarMateria(actual);

                            } else {

                                limpiarCampos();
                            }
                        }
                );
    }


    // =====================================================
    // CARGAR MATERIAS
    // =====================================================

    public void cargarMaterias() {

        try {

            obtenerUsuarioDirector();

            Integer idUsuarioRegistro =
                    obtenerIdUsuarioRegistroOpcional();

            String estado =
                    cmbEstado.getValue();

            List<MateriaDirector> resultado;

            if (idUsuarioRegistro != null) {

                resultado =
                        materiaService
                                .listarMateriasPorUsuarioRegistro(
                                        idUsuarioRegistro
                                );

            } else if (ACTIVAS.equals(estado)) {

                resultado =
                        materiaService.listarMateriasActivas();

            } else if (INACTIVAS.equals(estado)) {

                resultado =
                        materiaService.listarMateriasInactivas();

            } else {

                resultado =
                        materiaService.listarMaterias();
            }

            // Combinar los filtros seleccionados.

            resultado = resultado.stream()

                    .filter(materia ->
                            idUsuarioRegistro == null
                                    || materia.getIdUsuarioRegistro()
                                    == idUsuarioRegistro
                    )

                    .filter(materia ->
                            coincideEstado(
                                    materia,
                                    estado
                            )
                    )

                    .toList();

            limpiarFormulario();

            materias.setAll(resultado);

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    // =====================================================
    // MOSTRAR MATERIA SELECCIONADA
    // =====================================================

    private void mostrarMateria(
            MateriaDirector materia) {

        lblIdMateria.setText(
                String.valueOf(
                        materia.getIdMateria()
                )
        );

        lblNombreMateria.setText(
                textoVisible(
                        materia.getNombre()
                )
        );

        txtDescripcion.setText(
                textoVisible(
                        materia.getDescripcion()
                )
        );

        lblEstadoMateria.setText(
                materia.estaActiva()
                        ? "Activa"
                        : "Inactiva"
        );

        lblIdUsuarioRegistro.setText(
                String.valueOf(
                        materia.getIdUsuarioRegistro()
                )
        );
    }


    // =====================================================
    // BUSCAR MATERIA POR NOMBRE
    // =====================================================

    @FXML
    private void onBuscarMateria() {

        try {

            obtenerUsuarioDirector();

            String nombre =
                    txtBuscarNombre.getText();

            if (nombre == null || nombre.isBlank()) {

                throw new IllegalArgumentException(
                        "Debes introducir el nombre de la materia."
                );
            }

            Integer idUsuarioRegistro =
                    obtenerIdUsuarioRegistroOpcional();

            Optional<MateriaDirector> resultado =
                    materiaService.buscarPorNombre(
                            nombre.strip()
                    );

            limpiarFormulario();

            materias.clear();

            if (resultado.isPresent()

                    && coincideEstado(
                    resultado.get(),
                    cmbEstado.getValue()
            )

                    && (idUsuarioRegistro == null
                    || resultado.get().getIdUsuarioRegistro()
                    == idUsuarioRegistro)) {

                MateriaDirector materia =
                        resultado.get();

                materias.setAll(materia);

                tblMaterias.getSelectionModel()
                        .select(materia);

            } else {

                mostrarInformacion(
                        "No se encontró ninguna materia "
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
    // COMPROBAR ESTADO
    // =====================================================

    private boolean coincideEstado(
            MateriaDirector materia,
            String estado) {

        if (ACTIVAS.equals(estado)) {

            return materia.estaActiva();
        }

        if (INACTIVAS.equals(estado)) {

            return materia.estaInactiva();
        }

        return true;
    }


    // =====================================================
    // FILTRAR MATERIAS
    // =====================================================

    @FXML
    private void onFiltrarMaterias() {

        if (actualizandoComponentes
                || idUsuarioDirector == null) {

            return;
        }

        txtBuscarNombre.clear();

        cargarMaterias();
    }


    // =====================================================
    // ACTUALIZAR TABLA
    // =====================================================

    @FXML
    private void onActualizarTabla() {

        txtBuscarNombre.clear();

        cargarMaterias();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        actualizandoComponentes = true;

        try {

            txtBuscarNombre.clear();

            txtFiltrarUsuarioRegistro.clear();

            cmbEstado.setValue(TODAS);

        } finally {

            actualizandoComponentes = false;
        }

        if (idUsuarioDirector != null) {

            cargarMaterias();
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

        tblMaterias.getSelectionModel()
                .clearSelection();

        materiaSeleccionada = null;

        limpiarCampos();
    }


    private void limpiarCampos() {

        lblIdMateria.setText(
                "Sin selección"
        );

        lblNombreMateria.setText(
                "Sin selección"
        );

        txtDescripcion.clear();

        lblEstadoMateria.setText(
                "Sin selección"
        );

        lblIdUsuarioRegistro.setText(
                "Sin información"
        );
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalMaterias.setText(
                "Materias mostradas: "
                        + materias.size()
        );
    }


    // =====================================================
    // OBTENER MATERIA SELECCIONADA
    //
    // Disponible para la futura integracion con
    // el controlador de materias asignadas.
    // =====================================================

    public Optional<Integer> obtenerIdMateriaSeleccionada() {

        obtenerUsuarioDirector();

        if (materiaSeleccionada == null) {

            return Optional.empty();
        }

        return Optional.ofNullable(
                materiaSeleccionada.getIdMateria()
        );
    }


    // =====================================================
    // VALIDAR USUARIO DE REGISTRO OPCIONAL
    // =====================================================

    private Integer obtenerIdUsuarioRegistroOpcional() {

        String texto =
                txtFiltrarUsuarioRegistro.getText();

        if (texto == null || texto.isBlank()) {

            return null;
        }

        try {

            int idUsuario =
                    Integer.parseInt(
                            texto.strip()
                    );

            if (idUsuario <= 0) {

                throw new IllegalArgumentException(
                        "El ID del usuario debe ser "
                                + "mayor que cero."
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

    private String textoVisible(
            String texto) {

        if (texto == null || texto.isBlank()) {

            return "Sin información";
        }

        return texto;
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
                "Error en la consulta de materias.",
                error
        );

        mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error de base de datos",
                "No fue posible consultar las materias.\n\n"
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