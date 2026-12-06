package cl.duoc.rutaandina;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class RutaAndinaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(RutaAndinaApplication.class.getResource(
                "/cl/duoc/rutaandina/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Agencia de turismo RutaAndina — Inicio");
        stage.setScene(scene);
        stage.show();
    }
}