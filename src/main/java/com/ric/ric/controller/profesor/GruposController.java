package com.ric.ric.controller.profesor;

import com.ric.ric.model.profesor.Alumno;
import com.ric.ric.model.profesor.Grupo;
import com.ric.ric.service.profesor.GrupoService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class GruposController {

    @FXML
    private ComboBox<Grupo> cmbGrupos;

    @FXML
    private TableView<Alumno> tblAlumnos;

    @FXML
    private TableColumn<Alumno, String> colMatricula;

    @FXML
    private TableColumn<Alumno, String> colNombre;

    private final GrupoService grupoService = new GrupoService();

    private int idProfesor;

    @FXML
    public void initialize() {

        colMatricula.setCellValueFactory(
                new PropertyValueFactory<>("matricula")
        );

        colNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        cmbGrupos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> {

                    if (seleccionado != null) {
                        cargarAlumnos(seleccionado.getId());
                    }
                });
    }

    /**
     * Recibe el identificador del profesor autenticado
     * y carga únicamente sus grupos asignados.
     */
    public void cargarGrupos(int idProfesor) {

        if (idProfesor <= 0) {
            mostrarError("El identificador del profesor no es válido.");
            return;
        }

        this.idProfesor = idProfesor;

        try {

            ObservableList<Grupo> grupos =
                    FXCollections.observableArrayList(
                            grupoService.obtenerGruposPorProfesor(idProfesor)
                    );

            cmbGrupos.setItems(grupos);

            tblAlumnos.getItems().clear();

            if (!grupos.isEmpty()) {
                cmbGrupos.getSelectionModel().selectFirst();
            }

        } catch (SQLException e) {

            mostrarError(
                    "No fue posible cargar los grupos del profesor: "
                            + e.getMessage()
            );
        }
    }

    private void cargarAlumnos(int idGrupo) {

        try {

            ObservableList<Alumno> alumnos =
                    FXCollections.observableArrayList(
                            grupoService.obtenerAlumnosPorGrupo(
                                    idProfesor,
                                    idGrupo
                            )
                    );

            tblAlumnos.setItems(alumnos);

        } catch (SQLException e) {

            mostrarError(
                    "No fue posible cargar los alumnos: "
                            + e.getMessage()
            );
        }
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Error");
        alerta.setHeaderText("Módulo de grupos");
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}