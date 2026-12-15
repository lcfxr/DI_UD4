package com.clasedam.gestioncine;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Clase principal de la aplicación CineLuz.
 *
 * @author Profesorado DI
 */
public class App extends Application {

    /**
     * Carga la interfaz principal y muestra la aplicación.
     *
     * @param stage ventana principal
     * @throws IOException si no se puede cargar la interfaz
     */
    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("ventas.fxml"));

        Scene scene = new Scene(loader.load());

        stage.setTitle("CineLuz - Gestión de ventas");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args argumentos de ejecución
     */
    public static void main(String[] args) {
        launch(args);
    }
}
