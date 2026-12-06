package cl.duoc.rutaandina.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private MenuItem itemAdministrarPasajeros;

    @FXML
    private MenuItem itemAdministrarReservas;

    @FXML
    private MenuItem itemCerrarSesion;

    @FXML
    public void initialize() {
        itemAdministrarPasajeros.setOnAction(event ->
                abrirVentana("pasajeros-view.fxml", "RutaAndina — Administración de pasajeros"));
        itemAdministrarReservas.setOnAction(event ->
                abrirVentana("reservas-view.fxml", "RutaAndina — Administración de reservas"));
        itemCerrarSesion.setOnAction(event -> cerrarSesion());
    }

    private void abrirVentana(String archivoFxml, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/rutaandina/view/" + archivoFxml)
            );
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle(titulo);
            ventana.setScene(new Scene(root));

            ventana.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cerrarSesion() {
        Platform.exit();
    }
}