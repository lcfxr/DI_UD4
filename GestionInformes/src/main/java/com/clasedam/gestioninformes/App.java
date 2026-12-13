package com.clasedam.gestioninformes;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase principal de la app.
 * Arranca la app y abre la ventana principal.
 * @author Nerea Garcia Vergara
 */
public class App extends Application {

    private static Scene scene;

    /**
     * Este metodo es para cargar la ventana de informes.fxml
     * @param stage Ventana principal de la app
     * @throws IOException Si no puede cargar la ventana lanza un error
     */
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("informes"), 1000, 750);
        
        stage.setTitle("Gestión de informes");//Titulo de arriba de la ventana
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Cambia el contenido de la ventana por otro archivo fxml
     * @param fxml Nombre del archivo
     * @throws IOException Si no puede cargar la ventana lanza un error
     */
    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    /**
     * Carga un archivo fxml situado en la misma carpeta que la clase App.
     * @param fxml nombre del archivo fxml
     * @return contenido de la interfaz cargado y listo para mostrar
     * @throws IOException Si no puede cargar la ventana lanza un error
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
        
    }

    /**
     * Inicia JavaFX
     * @param args argumentos de la linea de comandos
     */
    public static void main(String[] args) {
        launch();
    }

}