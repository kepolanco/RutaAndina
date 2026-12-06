package cl.duoc.rutaandina.controller;

import cl.duoc.rutaandina.bbdd.DataException;
import cl.duoc.rutaandina.dao.PasajeroDAO;
import cl.duoc.rutaandina.dao.PasajeroDAOImpl;
import cl.duoc.rutaandina.model.Pasajero;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class PasajerosController {

    private final PasajeroDAO dao = new PasajeroDAOImpl();

    @FXML
    private TextField txtRut, txtNombreCompleto, txtTelefono, txtCorreo;

    @FXML
    private Button btnCrear, btnEditar, btnEliminar, btnLimpiar;

    @FXML
    private Label lblMensaje;

    @FXML
    private TableView<Pasajero> tblPasajeros;

    @FXML
    private TableColumn<Pasajero, String> colRut, colNombreCompleto, colTelefono, colCorreo;

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombreCompleto.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        tblPasajeros.setPlaceholder(new Label("No hay pasajeros para mostrar."));

        tblPasajeros.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrarEnFormulario(actual);
            }
        });

        btnCrear.setOnAction(event -> guardarPasajero());
        btnEditar.setOnAction(event -> modificarPasajero());
        btnEliminar.setOnAction(event -> eliminarPasajero());
        btnLimpiar.setOnAction(event -> {
            limpiarCampos();
            mostrarInfo("Formulario listo para registrar un nuevo pasajero.");
        });

        limpiarCampos();
        listarPasajeros();
    }


    private void guardarPasajero() {
        if (tblPasajeros.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un pasajero seleccionado: presione LIMPIAR para registrar uno nuevo o EDITAR para guardar cambios.");
            return;
        }
        try {
            Pasajero pasajero = crearDesdeFormulario();
            dao.insertar(pasajero);
            listarPasajeros();
            limpiarCampos();
            mostrarExito("Pasajero " + pasajero.getNombreCompleto() + " registrado correctamente.");
        } catch (IllegalArgumentException | DataException e) {
            mostrarError(e.getMessage());
        }
    }

    private void modificarPasajero() {
        Pasajero seleccionado = tblPasajeros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pasajero de la tabla para editar.");
            return;
        }
        try {
            Pasajero pasajero = crearDesdeFormulario();
            dao.actualizar(pasajero);
            listarPasajeros();
            limpiarCampos();
            mostrarExito("Pasajero " + pasajero.getNombreCompleto() + " actualizado correctamente.");
        } catch (IllegalArgumentException | DataException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarPasajero() {
        Pasajero seleccionado = tblPasajeros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un pasajero de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar al pasajero " + seleccionado.getNombreCompleto() + "?");
        confirmacion.setContentText("RUT: " + seleccionado.getRut());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getRut());
            listarPasajeros();
            limpiarCampos();
            mostrarExito("Pasajero " + seleccionado.getNombreCompleto() + " eliminado correctamente.");
        } catch (DataException e) {
            mostrarError(e.getMessage());
        }
    }

    private void listarPasajeros() {
        try {
            tblPasajeros.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (DataException e) {
            tblPasajeros.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Pasajero crearDesdeFormulario() {
        return new Pasajero(txtRut.getText(), txtNombreCompleto.getText(), txtTelefono.getText(), txtCorreo.getText());
    }

    private void mostrarEnFormulario(Pasajero pasajero) {
        txtRut.setText(pasajero.getRut());
        txtRut.setDisable(true);
        txtNombreCompleto.setText(pasajero.getNombreCompleto());
        txtTelefono.setText(pasajero.getTelefono());
        txtCorreo.setText(pasajero.getCorreo());
        mostrarInfo("Editando a " + pasajero.getNombreCompleto() + ". Modifique los datos y presione EDITAR.");
    }

    private void limpiarCampos() {
        tblPasajeros.getSelectionModel().clearSelection();
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombreCompleto.clear();
        txtTelefono.clear();
        txtCorreo.clear();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}