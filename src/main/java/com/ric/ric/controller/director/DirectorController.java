package com.ric.ric.controller.director;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;

import java.util.Optional;

import java.util.logging.Level;
import java.util.logging.Logger;

public class DirectorController {

    // =====================================================
    // CONSTANTES Y REGISTRO DE ERRORES
    // =====================================================

    private static final Logger LOGGER =
            Logger.getLogger(
                    DirectorController.class.getName()
            );

    private static final String RUTA_VISTAS =
            "/fxml/director/";


    // =====================================================
    // VISTAS DEL MODULO DIRECTOR
    // =====================================================

    private enum VistaDirector {

        ALUMNOS(
                "alumnos-view.fxml",
                "Administración de alumnos"
        ),

        GRUPOS(
                "grupos-view.fxml",
                "Administración de grupos"
        ),

        INSCRIPCIONES(
                "inscripciones-view.fxml",
                "Inscripciones de alumnos"
        ),

        PROFESORES(
                "profesores-view.fxml",
                "Administración de profesores"
        ),

        MATERIAS(
                "materias-view.fxml",
                "Catálogo de materias"
        ),

        ASIGNACIONES_DOCENTES(
                "asignaciones-docentes-view.fxml",
                "Asignaciones docentes"
        ),

        MATERIAS_ASIGNADAS(
                "materias-asignadas-view.fxml",
                "Materias asignadas"
        ),

        HISTORIAL_ALUMNOS(
                "historial-alumnos-view.fxml",
                "Historial de alumnos"
        ),

        PERIODOS(
                "periodos-view.fxml",
                "Periodos escolares"
        );

        private final String archivo;

        private final String titulo;

        VistaDirector(String archivo, String titulo) {

            this.archivo = archivo;

            this.titulo = titulo;
        }

        public String getRuta() {

            return RUTA_VISTAS + archivo;
        }

        public String getTitulo() {

            return titulo;
        }
    }


    // =====================================================
    // SESION DEL DIRECTOR
    // =====================================================

    private Integer idUsuarioDirector;

    private String nombreDirector;

    private VistaDirector vistaActual;

    private Object controladorActual;

    private Runnable accionCerrarSesion;


    // =====================================================
    // COMPONENTES PRINCIPALES
    // =====================================================

    @FXML
    private StackPane contenedorContenido;

    @FXML
    private Label lblNombreDirector;

    @FXML
    private Label lblTituloSeccion;

    @FXML
    private Label lblEstadoSesion;


    // =====================================================
    // BOTONES DE NAVEGACION
    // =====================================================

    @FXML
    private Button btnInicio;

    @FXML
    private Button btnAlumnos;

    @FXML
    private Button btnGrupos;

    @FXML
    private Button btnInscripciones;

    @FXML
    private Button btnProfesores;

    @FXML
    private Button btnMaterias;

    @FXML
    private Button btnAsignacionesDocentes;

    @FXML
    private Button btnMateriasAsignadas;

    @FXML
    private Button btnHistorialAlumnos;

    @FXML
    private Button btnPeriodos;

    @FXML
    private Button btnActualizar;

    @FXML
    private Button btnCerrarSesion;


    // =====================================================
    // INICIALIZACION
    // =====================================================

    @FXML
    public void initialize() {

        lblNombreDirector.setText("Director");

        lblTituloSeccion.setText(
                "Panel de administración"
        );

        lblEstadoSesion.setText(
                "Sesión no establecida"
        );

        actualizarBotones();
    }


    // =====================================================
    // ESTABLECER SESION DEL DIRECTOR
    // =====================================================

    public void establecerSesionDirector(
            int idUsuarioDirector,
            String nombreDirector) {

        if (idUsuarioDirector <= 0) {

            throw new IllegalArgumentException(
                    "El identificador del Director no es válido."
            );
        }

        if (nombreDirector == null
                || nombreDirector.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del Director es obligatorio."
            );
        }

        this.idUsuarioDirector = idUsuarioDirector;

        this.nombreDirector = nombreDirector.strip();

        lblNombreDirector.setText(
                this.nombreDirector
        );

        lblEstadoSesion.setText(
                "Sesión activa"
        );

        mostrarInicio();

        actualizarBotones();
    }


    public void establecerUsuarioDirector(
            int idUsuarioDirector) {

        establecerSesionDirector(
                idUsuarioDirector,
                "Director"
        );
    }


    // =====================================================
    // CONFIGURAR CIERRE DE SESION
    //
    // El modulo Login proporcionara la accion
    // necesaria para regresar a su pantalla.
    // =====================================================

    public void establecerAccionCerrarSesion(
            Runnable accionCerrarSesion) {

        if (accionCerrarSesion == null) {

            throw new IllegalArgumentException(
                    "La acción de cierre de sesión es obligatoria."
            );
        }

        this.accionCerrarSesion = accionCerrarSesion;

        actualizarBotones();
    }


    // =====================================================
    // MOSTRAR INICIO
    // =====================================================

    @FXML
    private void onInicio() {

        ejecutarNavegacion(this::mostrarInicio);
    }


    private void mostrarInicio() {

        obtenerUsuarioDirector();

        contenedorContenido.getChildren().clear();

        vistaActual = null;

        controladorActual = null;

        lblTituloSeccion.setText(
                "Panel de administración"
        );

        Label bienvenida = new Label(
                "Bienvenido al módulo Director de R.I.C.\n\n"
                        + nombreDirector
                        + "\n\nSelecciona una sección "
                        + "del menú para continuar."
        );

        bienvenida.setWrapText(true);

        contenedorContenido.getChildren().add(
                bienvenida
        );

        actualizarBotones();
    }


    // =====================================================
    // NAVEGACION: ALUMNOS
    // =====================================================

    @FXML
    private void onAlumnos() {

        abrirVista(VistaDirector.ALUMNOS);
    }


    // =====================================================
    // NAVEGACION: GRUPOS
    // =====================================================

    @FXML
    private void onGrupos() {

        abrirVista(VistaDirector.GRUPOS);
    }


    // =====================================================
    // NAVEGACION: INSCRIPCIONES
    // =====================================================

    @FXML
    private void onInscripciones() {

        abrirVista(VistaDirector.INSCRIPCIONES);
    }


    // =====================================================
    // NAVEGACION: PROFESORES
    // =====================================================

    @FXML
    private void onProfesores() {

        abrirVista(VistaDirector.PROFESORES);
    }


    // =====================================================
    // NAVEGACION: MATERIAS
    // =====================================================

    @FXML
    private void onMaterias() {

        abrirVista(VistaDirector.MATERIAS);
    }


    // =====================================================
    // NAVEGACION: ASIGNACIONES DOCENTES
    // =====================================================

    @FXML
    private void onAsignacionesDocentes() {

        abrirVista(
                VistaDirector.ASIGNACIONES_DOCENTES
        );
    }


    // =====================================================
    // NAVEGACION: MATERIAS ASIGNADAS
    // =====================================================

    @FXML
    private void onMateriasAsignadas() {

        abrirVista(
                VistaDirector.MATERIAS_ASIGNADAS
        );
    }


    // =====================================================
    // NAVEGACION: HISTORIAL DE ALUMNOS
    // =====================================================

    @FXML
    private void onHistorialAlumnos() {

        abrirVista(
                VistaDirector.HISTORIAL_ALUMNOS
        );
    }


    // =====================================================
    // NAVEGACION: PERIODOS ESCOLARES
    // =====================================================

    @FXML
    private void onPeriodos() {

        abrirVista(VistaDirector.PERIODOS);
    }


    // =====================================================
    // ABRIR VISTA
    // =====================================================

    private void abrirVista(VistaDirector vista) {

        ejecutarNavegacion(
                () -> cargarVista(vista)
        );
    }


    private void cargarVista(VistaDirector vista)
            throws IOException {

        obtenerUsuarioDirector();

        URL recurso = getClass().getResource(
                vista.getRuta()
        );

        if (recurso == null) {

            throw new IOException(
                    "No se encontró el archivo FXML: "
                            + vista.getRuta()
            );
        }

        FXMLLoader cargador =
                new FXMLLoader(recurso);

        Parent contenido = cargador.load();

        Object controlador =
                cargador.getController();

        if (controlador == null) {

            throw new IllegalStateException(
                    "La vista no tiene un controlador asociado."
            );
        }

        transmitirSesion(vista, controlador);

        // Sustituir la vista anterior solamente
        // despues de cargar la nueva correctamente.

        contenedorContenido.getChildren().setAll(
                contenido
        );

        vistaActual = vista;

        controladorActual = controlador;

        lblTituloSeccion.setText(
                vista.getTitulo()
        );

        actualizarBotones();
    }


    // =====================================================
    // TRANSMITIR SESION A LOS CONTROLADORES
    // =====================================================

    private void transmitirSesion(
            VistaDirector vista,
            Object controlador) {

        int idUsuario = obtenerUsuarioDirector();

        switch (vista) {

            case ALUMNOS -> {

                AlumnoDirectorController destino =
                        verificarControlador(
                                controlador,
                                AlumnoDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case GRUPOS -> {

                GrupoDirectorController destino =
                        verificarControlador(
                                controlador,
                                GrupoDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case INSCRIPCIONES -> {

                InscripcionDirectorController destino =
                        verificarControlador(
                                controlador,
                                InscripcionDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case PROFESORES -> {

                ProfesorDirectorController destino =
                        verificarControlador(
                                controlador,
                                ProfesorDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case MATERIAS -> {

                MateriaDirectorController destino =
                        verificarControlador(
                                controlador,
                                MateriaDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case ASIGNACIONES_DOCENTES -> {

                AsignacionDocenteDirectorController destino =
                        verificarControlador(
                                controlador,
                                AsignacionDocenteDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case MATERIAS_ASIGNADAS -> {

                MateriaAsignadaDirectorController destino =
                        verificarControlador(
                                controlador,
                                MateriaAsignadaDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case HISTORIAL_ALUMNOS -> {

                HistorialAlumnoDirectorController destino =
                        verificarControlador(
                                controlador,
                                HistorialAlumnoDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }

            case PERIODOS -> {

                PeriodoDirectorController destino =
                        verificarControlador(
                                controlador,
                                PeriodoDirectorController.class
                        );

                destino.establecerUsuarioDirector(
                        idUsuario
                );
            }
        }
    }


    // =====================================================
    // VERIFICAR TIPO DE CONTROLADOR
    // =====================================================

    private <T> T verificarControlador(
            Object controlador,
            Class<T> tipoEsperado) {

        if (!tipoEsperado.isInstance(controlador)) {

            throw new IllegalStateException(
                    "El controlador asociado al FXML "
                            + "no corresponde al esperado: "
                            + tipoEsperado.getSimpleName()
            );
        }

        return tipoEsperado.cast(controlador);
    }


    // =====================================================
    // ABRIR HISTORIAL DE UN ALUMNO ESPECIFICO
    // =====================================================

    public void abrirHistorialAlumno(int idAlumno) {

        ejecutarNavegacion(() -> {

            validarIdentificador(idAlumno);

            cargarVista(
                    VistaDirector.HISTORIAL_ALUMNOS
            );

            HistorialAlumnoDirectorController controlador =
                    verificarControlador(
                            controladorActual,
                            HistorialAlumnoDirectorController.class
                    );

            controlador.filtrarPorAlumno(idAlumno);
        });
    }


    // =====================================================
    // ABRIR MATERIAS DE UNA ASIGNACION DOCENTE
    // =====================================================

    public void abrirMateriasPorAsignacion(
            int idAsignacion) {

        ejecutarNavegacion(() -> {

            validarIdentificador(idAsignacion);

            cargarVista(
                    VistaDirector.MATERIAS_ASIGNADAS
            );

            MateriaAsignadaDirectorController controlador =
                    verificarControlador(
                            controladorActual,
                            MateriaAsignadaDirectorController.class
                    );

            controlador.filtrarPorAsignacion(
                    idAsignacion
            );
        });
    }


    // =====================================================
    // ABRIR ASIGNACIONES DE UNA MATERIA
    // =====================================================

    public void abrirAsignacionesPorMateria(
            int idMateria) {

        ejecutarNavegacion(() -> {

            validarIdentificador(idMateria);

            cargarVista(
                    VistaDirector.MATERIAS_ASIGNADAS
            );

            MateriaAsignadaDirectorController controlador =
                    verificarControlador(
                            controladorActual,
                            MateriaAsignadaDirectorController.class
                    );

            controlador.filtrarPorMateria(
                    idMateria
            );
        });
    }


    // =====================================================
    // ABRIR PERIODOS POR NIVEL Y CICLO
    // =====================================================

    public void abrirPeriodosPorNivelYCiclo(
            int idNivel,
            int idCiclo) {

        ejecutarNavegacion(() -> {

            validarIdentificador(idNivel);

            validarIdentificador(idCiclo);

            cargarVista(VistaDirector.PERIODOS);

            PeriodoDirectorController controlador =
                    verificarControlador(
                            controladorActual,
                            PeriodoDirectorController.class
                    );

            controlador.filtrarPorNivelYCiclo(
                    idNivel,
                    idCiclo
            );
        });
    }


    // =====================================================
    // ACTUALIZAR VISTA ACTUAL
    // =====================================================

    @FXML
    private void onActualizar() {

        ejecutarNavegacion(() -> {

            obtenerUsuarioDirector();

            if (vistaActual == null) {

                mostrarInicio();

                return;
            }

            if (!confirmarOperacion(
                    "Actualizar sección",
                    "Se recargará la sección actual."
                            + "\nLos filtros y datos no guardados "
                            + "del formulario se perderán."
                            + "\n\n¿Deseas continuar?")) {

                return;
            }

            cargarVista(vistaActual);
        });
    }


    // =====================================================
    // CERRAR SESION
    // =====================================================

    @FXML
    private void onCerrarSesion() {

        ejecutarNavegacion(() -> {

            obtenerUsuarioDirector();

            if (accionCerrarSesion == null) {

                throw new IllegalStateException(
                        "El cierre de sesión todavía no está "
                                + "conectado con el módulo Login."
                );
            }

            if (!confirmarOperacion(
                    "Cerrar sesión",
                    "¿Deseas cerrar la sesión del Director?")) {

                return;
            }

            accionCerrarSesion.run();

            limpiarSesion();
        });
    }


    private void limpiarSesion() {

        idUsuarioDirector = null;

        nombreDirector = null;

        vistaActual = null;

        controladorActual = null;

        accionCerrarSesion = null;

        contenedorContenido.getChildren().clear();

        lblNombreDirector.setText("Director");

        lblTituloSeccion.setText(
                "Panel de administración"
        );

        lblEstadoSesion.setText(
                "Sesión finalizada"
        );

        actualizarBotones();
    }


    // =====================================================
    // CONTROLAR DISPONIBILIDAD DE BOTONES
    // =====================================================

    private void actualizarBotones() {

        boolean sesionActiva =
                idUsuarioDirector != null;

        btnInicio.setDisable(!sesionActiva);

        btnAlumnos.setDisable(!sesionActiva);

        btnGrupos.setDisable(!sesionActiva);

        btnInscripciones.setDisable(!sesionActiva);

        btnProfesores.setDisable(!sesionActiva);

        btnMaterias.setDisable(!sesionActiva);

        btnAsignacionesDocentes.setDisable(
                !sesionActiva
        );

        btnMateriasAsignadas.setDisable(
                !sesionActiva
        );

        btnHistorialAlumnos.setDisable(
                !sesionActiva
        );

        btnPeriodos.setDisable(!sesionActiva);

        btnActualizar.setDisable(!sesionActiva);

        btnCerrarSesion.setDisable(
                !sesionActiva
                        || accionCerrarSesion == null
        );
    }


    // =====================================================
    // CONSULTAR SESION
    // =====================================================

    public boolean tieneSesionActiva() {

        return idUsuarioDirector != null
                && idUsuarioDirector > 0;
    }


    public int obtenerUsuarioDirector() {

        if (!tieneSesionActiva()) {

            throw new IllegalStateException(
                    "No se ha establecido la sesión del Director."
            );
        }

        return idUsuarioDirector;
    }


    public String obtenerNombreDirector() {

        obtenerUsuarioDirector();

        return nombreDirector;
    }


    // =====================================================
    // VALIDAR IDENTIFICADORES
    // =====================================================

    private void validarIdentificador(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "El identificador debe ser mayor que cero."
            );
        }
    }


    // =====================================================
    // EJECUTAR NAVEGACION Y CONTROLAR ERRORES
    // =====================================================

    @FunctionalInterface
    private interface OperacionNavegacion {

        void ejecutar() throws IOException;
    }


    private void ejecutarNavegacion(
            OperacionNavegacion operacion) {

        try {

            operacion.ejecutar();

        } catch (IOException error) {

            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible cargar la vista del Director.",
                    error
            );

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de navegación",
                    "No fue posible abrir la sección solicitada."
                            + "\n\nVerifica que su archivo FXML "
                            + "esté disponible y correctamente "
                            + "configurado."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Advertencia",
                    error.getMessage()
            );

        } catch (RuntimeException error) {

            LOGGER.log(
                    Level.SEVERE,
                    "Error inesperado en el módulo Director.",
                    error
            );

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error del sistema",
                    "No fue posible completar la operación."
                            + "\nConsulta el registro técnico."
            );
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