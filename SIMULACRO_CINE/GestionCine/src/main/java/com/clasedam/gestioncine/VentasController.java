package com.clasedam.gestioncine;

import java.io.File;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.StackPane;
import net.sf.jasperreports.engine.JasperPrint;
import javafx.embed.swing.SwingNode;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.swing.JRViewer;

/**
 * Controla la interfaz gráfica de gestión de informes, permitiendo seleccionar
 * una sala, generar y visualizar informes y exportarlos a PDF.
 *
 * @author Nerea Garcia Vergara
 */
public class VentasController {

    @FXML
    private ComboBox<String> cmbSala;

    @FXML
    private Button btnGenerar;

    @FXML
    private Button btnExportar;

    @FXML
    private StackPane contenedorInforme;

    private JasperPrint informeActual;
      @FXML
    private MenuItem miDatos;

    @FXML
    private MenuItem miJavadoc;

    @FXML
    private MenuItem miReferencia;

    @FXML
    private MenuItem miTutorial;

    @FXML
    private MenuItem miUsuario;


    /**
     * Inicializa la interfaz, carga las ciudades disponibles y selecciona la
     * opción de mostrar todas las salas por defecto. Configura los eventos de
     * los botones de generación y exportación de informes, así como los de las
     * opciones del menú de ayuda para consultar la documentación técnica y de
     * usuario. Si se produce un error durante la carga de las ciudades,
     * deshabilita los controles afectados e informa al usuario.
     */
    @FXML
    public void initialize() {
        try{
            //Cargamos las salas disponibles en la bbdd
            // CAMBIO: obtenerSalas() devuelve numeros (List<Integer>)
            // y el combo guarda textos, asi que recorremos la lista
            // y convertimos cada sala a texto con String.valueOf
            for(Integer sala:ConexionJDBC.obtenerSalas()){
                cmbSala.getItems().add(String.valueOf(sala));
            }
            
            // Añadimos al principio la opción de mostrar todos las salas.
            cmbSala.getItems().add(0, "Todas las salas");
            cmbSala.getSelectionModel().selectFirst();
        }catch(Exception e){
            // Deshabilitamos los controles que no pueden utilizarse
            // correctamente si ha fallado la carga de los datos.
            cmbSala.setDisable(true);
            btnGenerar.setDisable(true);
             // Informamos al usuario del problema.
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de carga");
            alerta.setHeaderText("No se han podido cargar las salas");
            alerta.setContentText("Compruebe la disponibilidad de los datos.");
            alerta.showAndWait();
            // Registramos los detalles técnicos para el desarrollador.
            e.printStackTrace();
        }
        //AL FINAL DEL INITIALICE VAN SIEMNPRE LOS BOTONES
        btnGenerar.setOnAction(event -> generarInforme());

        btnExportar.setOnAction(event -> exportarInforme());
        
        miUsuario.setOnAction(event-> mostrarAyuda("/ayuda/manual/Manualusuario.html","Manual de usuario"));

        miReferencia.setOnAction(event-> mostrarAyuda("/ayuda/referencia/Guiadereferencia.html","Guía de referencia"));

        miTutorial.setOnAction(event-> mostrarAyuda("/ayuda/tutorial/Tutorial.html","Tutorial"));

        miDatos.setOnAction(event-> mostrarAyuda("/ayuda/datos/Documentaciondedatos.html","Documentación de datos"));

        miJavadoc.setOnAction(event-> mostrarAyuda("/ayuda/javadoc/index.html","Documentación técnica (Javadoc)"));
        

    }

    /**
     * Valida la sala introducida por el usuario, genera el informe
     * correspondiente y lo muestra mediante un visor incrustado en la interfaz.
     *
     * Si la generación es correcta, habilita la exportación.
     */
    private void generarInforme() {
        try{
             // Recuperamos el texto escrito o seleccionado.
            String sala=cmbSala.getEditor().getText().trim();
            int numSala;
            
            if(sala.isEmpty()||sala.equalsIgnoreCase("Todas las salas")){
               numSala=0;
            }else{
                boolean encontrada=false;
                try{
                    // Convertimos el texto en numero
                    numSala=Integer.parseInt(sala);
                }catch(NumberFormatException e){
                    // HUECO 3: el usuario ha escrito algo que no es un numero.
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Aviso");
                    alerta.setHeaderText("Dato no válido");
                    alerta.setContentText("Escriba un número de sala.");
                    alerta.showAndWait();
                    // Salimos sin tocar el informe anterior.
                return;
                    
                }
                // Recorremos cada opcion del combo.
                for (String opcion : cmbSala.getItems()) {
                    // Si alguna coincide con lo que escribio el usuario...
                    if (opcion.equals(sala)) {
                        // ...la marcamos como encontrada
                        encontrada = true;
                        // y dejamos de buscar.
                        break;
                    }
                }
                if (!encontrada) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Sala no válida");
                    alerta.setHeaderText("La sala introducida no existe");
                    alerta.setContentText(
                            "Seleccione una sala de la lista.");
                    alerta.showAndWait();

                    cmbSala.requestFocus();
                    return;
                }
                
            }
            informeActual=GestorInformes.generarInforme(numSala);
            SwingNode visor= new SwingNode();
            SwingUtilities.invokeLater(()->{
                JRViewer visorJasper= new JRViewer(informeActual);
                visor.setContent(visorJasper);           
            });
            contenedorInforme.getChildren().setAll(visor);
            btnExportar.setDisable(false);
        } catch (Exception e) {

            // Informamos al usuario si se produce algún error.
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se ha podido generar el informe");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();

            // Mostramos los detalles técnicos en la consola.
            e.printStackTrace();
        }

    }
    /**
     * Permite al usuario seleccionar la ubicación y el nombre del archivo PDF y
     * exporta el informe actual.
     *
     * Informa del resultado de la operación y contempla la cancelación del
     * diálogo de guardado.
     */
    private void exportarInforme() {
        // Abrimos un diálogo para que el usuario pueda elegir
        // el nombre y la ubicación del archivo.
        FileChooser selector = new FileChooser();
        selector.setTitle("Exportar informe a PDF");
        selector.setInitialFileName("InformeVentas.pdf");

        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documentos PDF", "*.pdf"));

        File archivo = selector.showSaveDialog(btnExportar.getScene().getWindow());

        // Si el usuario cancela, no realizamos ninguna operación.
        if (archivo == null) {
            return;
        }

        try {
            // Exportamos el informe que ya tenemos generado.
            GestorInformes.exportarPDF(informeActual, archivo.getAbsolutePath());

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Exportación completada");
            alerta.setHeaderText("Informe exportado correctamente");
            alerta.setContentText("El archivo se ha guardado en:\n"+ archivo.getAbsolutePath());
            alerta.showAndWait();

        } catch (Exception e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de exportación");
            alerta.setHeaderText("No se ha podido exportar el informe");
            alerta.setContentText("Compruebe la ubicación y los permisos de escritura.");
            alerta.showAndWait();

            e.printStackTrace();
        }

    }
    private void mostrarAyuda(String ruta, String titulo){
        // Localizamos el documento HTML entre los recursos del proyecto.
        URL recurso = getClass().getResource(ruta);

        // Comprobamos que el documento existe antes de intentar cargarlo.
        if (recurso == null) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de ayuda");
            alerta.setHeaderText("No se encuentra el documento de ayuda");
            alerta.setContentText(
                    "El documento solicitado no está disponible.");
            alerta.showAndWait();

            // Finalizamos el método sin crear la ventana de ayuda.
            return;
        }

        // Creamos un visor capaz de interpretar documentos HTML.
        WebView visorAyuda = new WebView();

        // Cargamos el documento utilizando su URL.
        visorAyuda.getEngine().load(recurso.toExternalForm());

        // Creamos una ventana independiente para consultar la ayuda.
        Stage ventanaAyuda = new Stage();
        ventanaAyuda.setTitle(titulo);
        ventanaAyuda.setScene(new Scene(visorAyuda, 900, 700));

        // Mostramos la ventana sin bloquear la aplicación principal.
        ventanaAyuda.show();
    }
}
