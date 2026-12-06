package cl.duoc.rutaandina.controller;

import cl.duoc.rutaandina.bbdd.DataException;
import cl.duoc.rutaandina.dao.PasajeroDAO;
import cl.duoc.rutaandina.dao.PasajeroDAOImpl;
import cl.duoc.rutaandina.dao.ReservaDAO;
import cl.duoc.rutaandina.dao.ReservaDAOImpl;
import cl.duoc.rutaandina.model.Gastronomico;
import cl.duoc.rutaandina.model.Pasajero;
import cl.duoc.rutaandina.model.Reserva;
import cl.duoc.rutaandina.model.Trekking;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

public class ReservasController {

    private final ReservaDAO dao = new ReservaDAOImpl();
    private final PasajeroDAO pasajeroDao = new PasajeroDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private final ObservableList<Reserva> reservas = FXCollections.observableArrayList();
    private final FilteredList<Reserva> reservasFiltradas = new FilteredList<>(reservas, r -> true);

    @FXML
    private ComboBox<String> cmbTipo, cmbDificultad;

    @FXML
    private ComboBox<Pasajero> cmbPasajero;

    @FXML
    private TextField txtCodigo, txtNombre, txtDistanciaKm, txtBuscar;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private Spinner<Integer> spnPersonas, spnDegustaciones;

    @FXML
    private CheckBox chkIncluyeVino;

    @FXML
    private Button btnCrear, btnEditar, btnEliminar, btnLimpiar, btnAvanzarEstado;

    @FXML
    private Label lblMensaje, lblCantidadReservas, lblSumaTotal;

    @FXML
    private TableView<Reserva> tblReservas;

    @FXML
    private TableColumn<Reserva, String> colCodigo, colTipo, colNombre, colPasajero, colEstado, colPrecio;

    @FXML
    private TableColumn<Reserva, LocalDate> colFecha;

    @FXML
    private TableColumn<Reserva, Integer> colPersonas;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll(Trekking.TIPO, Gastronomico.TIPO);
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> habilitarCamposPorTipo());
        cmbDificultad.getItems().addAll(Trekking.DIFICULTADES);

        spnPersonas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 15, 1));
        spnDegustaciones.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(3, 10, 3));

        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colPersonas.setCellValueFactory(new PropertyValueFactory<>("cantidadPersonas"));
        colPasajero.setCellValueFactory(new PropertyValueFactory<>("nombrePasajero"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getDescripcion()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPesos(c.getValue().calcularPrecioTotal())));
        tblReservas.setPlaceholder(new Label("No hay reservas para mostrar."));

        tblReservas.setItems(reservasFiltradas);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        tblReservas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrarEnFormulario(actual);
            }
        });

        btnCrear.setOnAction(event -> guardarReserva());
        btnEditar.setOnAction(event -> modificarReserva());
        btnEliminar.setOnAction(event -> eliminarReserva());
        btnAvanzarEstado.setOnAction(event -> avanzarEstado());
        btnLimpiar.setOnAction(event -> {
            cargarPasajeros();
            limpiarCampos();
            mostrarInfo("Formulario listo para registrar una nueva reserva.");
        });

        cargarPasajeros();
        limpiarCampos();
        listarReservas();
    }

    private void guardarReserva() {
        if (tblReservas.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay una reserva seleccionada: presione LIMPIAR para registrar una nueva o EDITAR para guardar cambios.");
            return;
        }
        try {
            Reserva.validarFechaNoPasada(dpFecha.getValue());
            Reserva reserva = crearDesdeFormulario();
            dao.insertar(reserva);
            listarReservas();
            limpiarCampos();
            mostrarExito(describir(reserva) + " registrada correctamente. Precio total: "
                    + formatearPesos(reserva.calcularPrecioTotal()) + ".");
        } catch (IllegalArgumentException | DataException e) {
            mostrarError(e.getMessage());
        }
    }

    private void modificarReserva() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una reserva de la tabla para editar.");
            return;
        }
        if (!seleccionada.esEditable()) {
            mostrarError("La reserva " + seleccionada.getCodigo() + " está Realizada: no se puede editar.");
            return;
        }
        try {
            if (!seleccionada.getFecha().equals(dpFecha.getValue())) {
                Reserva.validarFechaNoPasada(dpFecha.getValue());
            }
            Reserva reserva = crearDesdeFormulario(); // el código no cambia (campo bloqueado)
            reserva.setEstado(seleccionada.getEstado());
            dao.actualizar(reserva);
            listarReservas();
            limpiarCampos();
            mostrarExito(describir(reserva) + " actualizada correctamente. Nuevo precio: "
                    + formatearPesos(reserva.calcularPrecioTotal()) + ".");
        } catch (IllegalArgumentException | DataException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarReserva() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una reserva de la tabla para eliminar.");
            return;
        }
        if (!seleccionada.esEditable()) {
            mostrarError("La reserva " + seleccionada.getCodigo() + " está Realizada: no se puede eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar " + describir(seleccionada) + "?");
        confirmacion.setContentText("Código: " + seleccionada.getCodigo());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            dao.eliminar(seleccionada.getCodigo());
            listarReservas();
            limpiarCampos();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (DataException e) {
            mostrarError(e.getMessage());
        }
    }

    private void avanzarEstado() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una reserva de la tabla para avanzar su estado.");
            return;
        }
        if (!seleccionada.esEditable()) {
            mostrarError("La reserva " + seleccionada.getCodigo() + " ya está Realizada: no tiene un estado siguiente.");
            return;
        }

        String estadoSiguiente = seleccionada.getEstado().siguiente().getDescripcion();
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar cambio de estado");
        confirmacion.setHeaderText("¿Cambiar " + describir(seleccionada) + " a " + estadoSiguiente + "?");
        confirmacion.setContentText("Estado actual: " + seleccionada.getEstado().getDescripcion());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            seleccionada.avanzarEstado();
            dao.actualizar(seleccionada);
            listarReservas();
            limpiarCampos();
            mostrarExito("La reserva " + seleccionada.getCodigo() + " ahora está " + estadoSiguiente + ".");
        } catch (IllegalArgumentException | DataException e) {
            listarReservas();
            mostrarError(e.getMessage());
        }
    }

    private void listarReservas() {
        try {
            reservas.setAll(dao.obtenerTodos());
        } catch (DataException e) {
            reservas.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        double suma = 0;
        for (Reserva reserva : reservas) {
            suma += reserva.calcularPrecioTotal();
        }
        lblCantidadReservas.setText("Reservas registradas: " + reservas.size());
        lblSumaTotal.setText("Suma de precios: " + formatearPesos(suma));
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        reservasFiltradas.setPredicate(r -> texto.isEmpty()
                || r.getCodigo().toLowerCase().contains(texto)
                || r.getNombre().toLowerCase().contains(texto)
                || r.getNombrePasajero().toLowerCase().contains(texto));
    }

    private void cargarPasajeros() {
        try {
            cmbPasajero.getItems().setAll(pasajeroDao.obtenerTodos());
        } catch (DataException e) {
            cmbPasajero.getItems().clear();
            mostrarError("Error al leer los pasajeros: " + e.getMessage());
        }
    }

    private Reserva crearDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de reserva.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        LocalDate fecha = dpFecha.getValue();
        int personas = spnPersonas.getValue();
        Pasajero pasajero = cmbPasajero.getValue();

        if (Trekking.TIPO.equals(tipo)) {
            double distancia = leerDecimal(txtDistanciaKm.getText(), "La distancia debe ser un número (use punto o coma decimal).");
            return new Trekking(codigo, nombre, fecha, personas, pasajero, cmbDificultad.getValue(), distancia);
        }
        return new Gastronomico(codigo, nombre, fecha, personas, pasajero,
                spnDegustaciones.getValue(), chkIncluyeVino.isSelected());
    }

    private void mostrarEnFormulario(Reserva reserva) {
        cmbTipo.setValue(reserva.getTipo());
        cmbTipo.setDisable(true);   // el tipo no se cambia al editar
        txtCodigo.setText(reserva.getCodigo());
        txtCodigo.setDisable(true); // el código no se puede modificar (C5)
        txtNombre.setText(reserva.getNombre());
        dpFecha.setValue(reserva.getFecha());
        spnPersonas.getValueFactory().setValue(reserva.getCantidadPersonas());
        cmbPasajero.setValue(reserva.getPasajero());
        if (reserva instanceof Trekking trekking) {
            cmbDificultad.setValue(trekking.getDificultad());
            txtDistanciaKm.setText(String.valueOf(trekking.getDistanciaKm()));
        } else if (reserva instanceof Gastronomico gastronomico) {
            spnDegustaciones.getValueFactory().setValue(gastronomico.getDegustaciones());
            chkIncluyeVino.setSelected(gastronomico.isIncluyeVino());
        }
        mostrarInfo("Editando " + describir(reserva) + ". Modifique los datos y presione EDITAR.");
    }

    private void habilitarCamposPorTipo() {
        boolean esTrekking = Trekking.TIPO.equals(cmbTipo.getValue());
        boolean esGastronomico = Gastronomico.TIPO.equals(cmbTipo.getValue());
        cmbDificultad.setDisable(!esTrekking);
        txtDistanciaKm.setDisable(!esTrekking);
        spnDegustaciones.setDisable(!esGastronomico);
        chkIncluyeVino.setDisable(!esGastronomico);
    }

    private void limpiarCampos() {
        tblReservas.getSelectionModel().clearSelection();
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        dpFecha.setValue(null);
        spnPersonas.getValueFactory().setValue(1);
        cmbPasajero.setValue(null);
        cmbDificultad.setValue(null);
        txtDistanciaKm.clear();
        spnDegustaciones.getValueFactory().setValue(3);
        chkIncluyeVino.setSelected(false);
        habilitarCamposPorTipo();
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private String describir(Reserva reserva) {
        return "La reserva " + reserva.getCodigo() + " (" + reserva.getTipo() + ")";
    }

    private String formatearPesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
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