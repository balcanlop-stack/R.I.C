package com.ric.ric.controller.director;

import com.ric.ric.model.director.GrupoDirector;
import com.ric.ric.service.director.GrupoDirectorService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

import java.util.List;
import java.util.Optional;

import java.util.logging.Level;
import java.util.logging.Logger;

public class GrupoDirectorController {

    // =====================================================
    // SERVICE Y CONSTANTES
    // =====================================================

    private final GrupoDirectorService grupoService =
            new GrupoDirectorService();

    private static final Logger LOGGER =
            Logger.getLogger(
                    GrupoDirectorController.class.getName()
            );

    private static final String TODOS = "Todos";
    private static final String ACTIVOS = "Activos";
    private static final String INACTIVOS = "Inactivos";


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;


    // =====================================================
    // COMPONENTES DEL FORMULARIO
    // =====================================================

    @FXML
    private TextField txtNombreGrupo;

    @FXML
    private TextField txtIdGrado;

    @FXML
    private TextField txtIdCiclo;


    // =====================================================
    // COMPONENTES DE BUSQUEDA Y FILTROS
    // =====================================================

    @FXML
    private TextField txtBuscarNombre;

    @FXML
    private TextField txtFiltrarGrado;

    @FXML
    private TextField txtFiltrarCiclo;

    @FXML
    private ComboBox<String> cmbEstado;


    // =====================================================
    // COMPONENTES DE INFORMACION
    // =====================================================

    @FXML
    private Label lblEstadoGrupo;

    @FXML
    private Label lblNivelEducativo;

    @FXML
    private Label lblNombreGrado;

    @FXML
    private Label lblNombreCiclo;

    @FXML
    private Label lblInscripcionesActivas;

    @FXML
    private Label lblAsignacionesPendientes;

    @FXML
    private Label lblTotalGrupos;


    // =====================================================
    // BOTONES
    // =====================================================

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnModificar;

    @FXML
    private Button btnActivar;

    @FXML
    private Button btnDesactivar;


    // =====================================================
    // TABLA DE GRUPOS
    // =====================================================

    @FXML
    private TableView<GrupoDirector> tblGrupos;

    @FXML
    private TableColumn<GrupoDirector, Integer> colIdGrupo;

    @FXML
    private TableColumn<GrupoDirector, String> colNombre;

    @FXML
    private TableColumn<GrupoDirector, String> colGrado;

    @FXML
    private TableColumn<GrupoDirector, String> colNivel;

    @FXML
    private TableColumn<GrupoDirector, String> colCiclo;

    @FXML
    private TableColumn<GrupoDirector, String> colEstado;


    // =====================================================
    // LISTA OBSERVABLE Y SELECCION
    // =====================================================

    private final ObservableList<GrupoDirector> grupos =
            FXCollections.observableArrayList();

    private GrupoDirector grupoSeleccionado;


    // =====================================================
    // INICIALIZACION
    // =====================================================

    @FXML
    public void initialize() {

        configurarTabla();

        configurarFiltros();

        configurarSeleccion();

        limpiarFormulario();

        actualizarTotal();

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

        limpiarFormulario();

        cargarGrupos();
    }


    // =====================================================
    // CONFIGURAR TABLA
    // =====================================================

    private void configurarTabla() {

        colIdGrupo.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdGrupo()
                )
        );

        colNombre.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombre()
                )
        );

        colGrado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreGrado()
                )
        );

        colNivel.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreNivel()
                )
        );

        colCiclo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombreCiclo()
                )
        );

        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().estaActivo()
                                ? "Activo"
                                : "Inactivo"
                )
        );

        tblGrupos.setItems(grupos);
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

        tblGrupos.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            grupoSeleccionado = actual;

                            if (actual != null) {

                                mostrarGrupo(actual);

                            } else {

                                limpiarCampos();
                            }

                            actualizarBotones();
                        }
                );
    }


    // =====================================================
    // CARGAR GRUPOS Y APLICAR FILTROS
    // =====================================================

    public void cargarGrupos() {

        try {

            obtenerUsuarioDirector();

            Integer idGrado = obtenerIdOpcional(
                    txtFiltrarGrado,
                    "grado"
            );

            Integer idCiclo = obtenerIdOpcional(
                    txtFiltrarCiclo,
                    "ciclo escolar"
            );

            String estado = cmbEstado.getValue();

            List<GrupoDirector> resultado;

            if (idGrado != null) {

                resultado =
                        grupoService.listarGruposPorGrado(
                                idGrado
                        );

            } else if (idCiclo != null) {

                resultado =
                        grupoService.listarGruposPorCiclo(
                                idCiclo
                        );

            } else if (ACTIVOS.equals(estado)) {

                resultado =
                        grupoService.listarGruposActivos();

            } else if (INACTIVOS.equals(estado)) {

                resultado =
                        grupoService.listarGruposInactivos();

            } else {

                resultado =
                        grupoService.listarGrupos();
            }

            // Combinar los filtros seleccionados.

            resultado = resultado.stream()

                    .filter(grupo ->
                            idGrado == null
                                    || grupo.getIdGrado()
                                    == idGrado
                    )

                    .filter(grupo ->
                            idCiclo == null
                                    || grupo.getIdCiclo()
                                    == idCiclo
                    )

                    .filter(grupo ->
                            coincideEstado(grupo, estado)
                    )

                    .toList();

            limpiarFormulario();

            grupos.setAll(resultado);

            actualizarTotal();

        } catch (SQLException error) {

            manejarErrorSQL(error);

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAdvertencia(error.getMessage());
        }
    }


    private boolean coincideEstado(
            GrupoDirector grupo,
            String estado) {

        if (ACTIVOS.equals(estado)) {

            return grupo.estaActivo();
        }

        if (INACTIVOS.equals(estado)) {

            return grupo.estaInactivo();
        }

        return true;
    }


    // =====================================================
    // MOSTRAR GRUPO SELECCIONADO
    // =====================================================

    private void mostrarGrupo(
            GrupoDirector grupo) {

        txtNombreGrupo.setText(
                grupo.getNombre()
        );

        txtIdGrado.setText(
                String.valueOf(grupo.getIdGrado())
        );

        txtIdCiclo.setText(
                String.valueOf(grupo.getIdCiclo())
        );

        lblEstadoGrupo.setText(
                grupo.estaActivo()
                        ? "Activo"
                        : "Inactivo"
        );

        lblNivelEducativo.setText(
                textoVisible(grupo.getNombreNivel())
        );

        lblNombreGrado.setText(
                textoVisible(grupo.getNombreGrado())
        );

        lblNombreCiclo.setText(
                textoVisible(grupo.getNombreCiclo())
        );

        consultarRestricciones();
    }


    // =====================================================
    // CONSULTAR RESTRICCIONES DEL GRUPO
    // =====================================================

    private void consultarRestricciones() {

        lblInscripcionesActivas.setText(
                "Sin información"
        );

        lblAsignacionesPendientes.setText(
                "Sin información"
        );

        if (grupoSeleccionado == null
                || idUsuarioDirector == null) {

            return;
        }

        try {

            int idGrupo =
                    obtenerIdGrupoSeleccionado();

            boolean tieneInscripciones =
                    grupoService.tieneInscripcionesActivas(
                            idGrupo
                    );

            boolean tieneAsignaciones =
                    grupoService
                            .tieneAsignacionesDocentesPendientes(
                                    idGrupo
                            );

            lblInscripcionesActivas.setText(
                    tieneInscripciones ? "Sí" : "No"
            );

            lblAsignacionesPendientes.setText(
                    tieneAsignaciones ? "Sí" : "No"
            );

        } catch (SQLException error) {

            lblInscripcionesActivas.setText(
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
    // REGISTRAR GRUPO
    // =====================================================

    @FXML
    private void onRegistrarGrupo() {

        try {

            obtenerUsuarioDirector();

            if (grupoSeleccionado != null) {

                throw new IllegalStateException(
                        "Limpia el formulario antes de "
                                + "registrar un nuevo grupo."
                );
            }

            GrupoDirector grupo =
                    new GrupoDirector();

            grupo.setNombre(
                    txtNombreGrupo.getText()
            );

            grupo.setIdGrado(
                    obtenerIdObligatorio(
                            txtIdGrado,
                            "grado"
                    )
            );

            grupo.setIdCiclo(
                    obtenerIdObligatorio(
                            txtIdCiclo,
                            "ciclo escolar"
                    )
            );

            grupoService.registrarGrupo(grupo);

            mostrarInformacion(
                    "Grupo registrado correctamente."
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
    // MODIFICAR GRUPO
    // =====================================================

    @FXML
    private void onModificarGrupo() {

        try {

            obtenerUsuarioDirector();

            int idGrupo =
                    obtenerIdGrupoSeleccionado();

            if (!confirmarOperacion(
                    "Modificar grupo",
                    "Solo se modificará el nombre del grupo.\n\n"
                            + "El grado y el ciclo escolar "
                            + "permanecerán sin cambios.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            grupoService.modificarGrupo(
                    idGrupo,
                    txtNombreGrupo.getText()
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
    // ACTIVAR GRUPO
    // =====================================================

    @FXML
    private void onActivarGrupo() {

        try {

            obtenerUsuarioDirector();

            int idGrupo =
                    obtenerIdGrupoSeleccionado();

            if (!confirmarOperacion(
                    "Activar grupo",
                    "El grupo volverá a estar activo.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            grupoService.activarGrupo(idGrupo);

            mostrarInformacion(
                    "Grupo activado correctamente."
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
    // DESACTIVAR GRUPO
    // =====================================================

    @FXML
    private void onDesactivarGrupo() {

        try {

            obtenerUsuarioDirector();

            int idGrupo =
                    obtenerIdGrupoSeleccionado();

            if (!confirmarOperacion(
                    "Desactivar grupo",
                    "El grupo quedará inactivo.\n\n"
                            + "No se eliminará su información "
                            + "ni su historial académico.\n\n"
                            + "La operación será rechazada si "
                            + "existen inscripciones activas "
                            + "o asignaciones docentes pendientes.\n\n"
                            + "¿Deseas continuar?")) {

                return;
            }

            // El Service realiza las validaciones
            // definitivas dentro de la transaccion.

            grupoService.desactivarGrupo(idGrupo);

            mostrarInformacion(
                    "Grupo desactivado correctamente."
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
    // BUSCAR POR NOMBRE, GRADO Y CICLO
    // =====================================================

    @FXML
    private void onBuscarGrupo() {

        try {

            obtenerUsuarioDirector();

            int idGrado =
                    obtenerIdObligatorio(
                            txtFiltrarGrado,
                            "grado"
                    );

            int idCiclo =
                    obtenerIdObligatorio(
                            txtFiltrarCiclo,
                            "ciclo escolar"
                    );

            Optional<GrupoDirector> resultado =
                    grupoService.buscarPorNombreGradoCiclo(
                            txtBuscarNombre.getText(),
                            idGrado,
                            idCiclo
                    );

            limpiarFormulario();

            grupos.clear();

            if (resultado.isPresent()
                    && coincideEstado(
                    resultado.get(),
                    cmbEstado.getValue()
            )) {

                GrupoDirector grupo =
                        resultado.get();

                grupos.setAll(grupo);

                tblGrupos.getSelectionModel()
                        .select(grupo);

            } else {

                mostrarInformacion(
                        "No se encontró ningún grupo "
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
    // FILTRAR GRUPOS
    // =====================================================

    @FXML
    private void onFiltrarGrupos() {

        if (idUsuarioDirector == null) {

            return;
        }

        txtBuscarNombre.clear();

        cargarGrupos();
    }


    // =====================================================
    // ACTUALIZAR TABLA
    // =====================================================

    @FXML
    private void onActualizarTabla() {

        txtBuscarNombre.clear();

        cargarGrupos();
    }


    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    @FXML
    private void onLimpiarFiltros() {

        txtBuscarNombre.clear();

        txtFiltrarGrado.clear();

        txtFiltrarCiclo.clear();

        cmbEstado.setValue(TODOS);

        if (idUsuarioDirector != null) {

            cargarGrupos();
        }
    }


    // =====================================================
    // CONSULTAR RESTRICCIONES MANUALMENTE
    // =====================================================

    @FXML
    private void onConsultarRestricciones() {

        try {

            obtenerUsuarioDirector();

            obtenerIdGrupoSeleccionado();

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

        tblGrupos.getSelectionModel()
                .clearSelection();

        grupoSeleccionado = null;

        limpiarCampos();

        actualizarBotones();
    }


    private void limpiarCampos() {

        txtNombreGrupo.clear();

        txtIdGrado.clear();

        txtIdCiclo.clear();

        lblEstadoGrupo.setText(
                "Sin selección"
        );

        lblNivelEducativo.setText(
                "Sin información"
        );

        lblNombreGrado.setText(
                "Sin información"
        );

        lblNombreCiclo.setText(
                "Sin información"
        );

        lblInscripcionesActivas.setText(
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

        txtBuscarNombre.clear();

        cargarGrupos();
    }


    // =====================================================
    // ACTUALIZAR TOTAL
    // =====================================================

    private void actualizarTotal() {

        lblTotalGrupos.setText(
                "Grupos mostrados: " + grupos.size()
        );
    }


    // =====================================================
    // CONTROLAR DISPONIBILIDAD DE BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean hayUsuario =
                idUsuarioDirector != null;

        boolean haySeleccion =
                grupoSeleccionado != null;

        boolean grupoActivo =
                haySeleccion
                        && grupoSeleccionado.estaActivo();

        boolean grupoInactivo =
                haySeleccion
                        && grupoSeleccionado.estaInactivo();

        btnRegistrar.setDisable(
                !hayUsuario || haySeleccion
        );

        btnModificar.setDisable(
                !hayUsuario || !haySeleccion
        );

        btnActivar.setDisable(
                !hayUsuario || !grupoInactivo
        );

        btnDesactivar.setDisable(
                !hayUsuario || !grupoActivo
        );

        // El grado y el ciclo no pueden modificarse
        // cuando existe un grupo seleccionado.

        txtIdGrado.setDisable(
                !hayUsuario || haySeleccion
        );

        txtIdCiclo.setDisable(
                !hayUsuario || haySeleccion
        );

        txtNombreGrupo.setDisable(
                !hayUsuario
        );
    }


    // =====================================================
    // OBTENER GRUPO SELECCIONADO
    // =====================================================

    private int obtenerIdGrupoSeleccionado() {

        if (grupoSeleccionado == null
                || grupoSeleccionado.getIdGrupo() == null
                || grupoSeleccionado.getIdGrupo() <= 0) {

            throw new IllegalStateException(
                    "Debes seleccionar un grupo."
            );
        }

        return grupoSeleccionado.getIdGrupo();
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
    // VALIDAR IDENTIFICADORES DEL FORMULARIO
    // =====================================================

    private int obtenerIdObligatorio(
            TextField campo,
            String entidad) {

        Integer id =
                obtenerIdOpcional(campo, entidad);

        if (id == null) {

            throw new IllegalArgumentException(
                    "Debes indicar el ID de "
                            + entidad + "."
            );
        }

        return id;
    }


    private Integer obtenerIdOpcional(
            TextField campo,
            String entidad) {

        String texto = campo.getText();

        if (texto == null || texto.isBlank()) {

            return null;
        }

        try {

            int id =
                    Integer.parseInt(texto.strip());

            if (id <= 0) {

                throw new IllegalArgumentException(
                        "El ID de " + entidad
                                + " debe ser mayor que cero."
                );
            }

            return id;

        } catch (NumberFormatException error) {

            throw new IllegalArgumentException(
                    "El ID de " + entidad
                            + " debe ser un número entero válido."
            );
        }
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
                "Error en la administración de grupos.",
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