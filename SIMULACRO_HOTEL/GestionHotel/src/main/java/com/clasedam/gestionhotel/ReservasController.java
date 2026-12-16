package com.clasedam.gestionhotel;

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

public class ReservasController {

    @FXML
    private ComboBox<String> cmbPlanta;

    @FXML
    private Button btnGenerar;

    @FXML
    private Button btnExportar;

    @FXML
    private StackPane contenedorInforme;
    
      @FXML
    private MenuItem miDatos;

    @FXML
    private MenuItem miJavadoc;

    @FXML
    private MenuItem miManual;

    @FXML
    private MenuItem miReferencia;

    @FXML
    private MenuItem miUsuario;

    private JasperPrint informeActual;

    @FXML
    public void initialize() {
        
         try {
            
             for(Integer planta: ConexionJDBC.obtenerPlantas()){
                 cmbPlanta.getItems().add(String.valueOf(planta));
             }

            cmbPlanta.getItems().add(0, "Todas las reservas");
            cmbPlanta.getSelectionModel().selectFirst();

        } catch (Exception e) {

            cmbPlanta.setDisable(true);
            btnGenerar.setDisable(true);

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de carga");
            alerta.setHeaderText("No se han podido cargar las reservas");
            alerta.setContentText("Compruebe la disponibilidad de los datos.");
            alerta.showAndWait();

            e.printStackTrace();
        }

        btnGenerar.setOnAction(event -> generarInforme());

        btnExportar.setOnAction(event -> exportarInforme());

        miUsuario.setOnAction(event-> mostrarAyuda("/ayuda/manual/Manualusuario.html","Manual de usuario"));

        miReferencia.setOnAction(event-> mostrarAyuda("/ayuda/referencia/Guiadereferencia.html","Guía de referencia"));

        miManual.setOnAction(event-> mostrarAyuda("/ayuda/tutorial/Tutorial.html","Tutorial"));

        miDatos.setOnAction(event-> mostrarAyuda("/ayuda/datos/Documentaciondedatos.html","Documentación de datos"));

        miJavadoc.setOnAction(event-> mostrarAyuda("/ayuda/javadoc/index.html","Documentación técnica (Javadoc)"));

    }

    private void generarInforme() {
        try{
            String planta=cmbPlanta.getEditor().getText().trim();
            int numPlanta;
            
            if(planta.isEmpty()||planta.equalsIgnoreCase("Todas las plantas")){
                numPlanta=0;
            }else{
                boolean encontrada=false;
                try{
                    numPlanta=Integer.parseInt(planta);
                }catch(NumberFormatException e){
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Aviso");
                    alerta.setHeaderText("Dato no válido");
                    alerta.setContentText("Escriba un número de planta.");
                    alerta.showAndWait();
                    return;
                }
                for(String opcion:cmbPlanta.getItems()){
                    if(opcion.equals(planta)){
                        encontrada=true;
                        break;
                    }
                }
                if (!encontrada) {
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Planta no válida");
                    alerta.setHeaderText("La planta introducida no existe");
                    alerta.setContentText("Seleccione una planta de la lista.");
                    alerta.showAndWait();
                    cmbPlanta.requestFocus();
                    return;
                }
                informeActual=GestorInformes.generarInforme(numPlanta);
                SwingNode visor= new SwingNode();
                SwingUtilities.invokeLater(()->{
                    JRViewer visorJasper= new JRViewer(informeActual);
                    visor.setContent(visorJasper);           
                });
                contenedorInforme.getChildren().setAll(visor);
                btnExportar.setDisable(false);
                
            }
            
        }catch(Exception e){
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se ha podido generar el informe");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();

            e.printStackTrace();
        
        }

    }

    private void exportarInforme() {
        
        FileChooser selector = new FileChooser();
        selector.setTitle("Exportar informe a PDF");
        selector.setInitialFileName("InformeReservas.pdf");

        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documentos PDF", "*.pdf"));

        File archivo = selector.showSaveDialog(btnExportar.getScene().getWindow());

        if (archivo == null) {
            return;
        }

        try {
            GestorInformes.exportarPDF(informeActual, archivo.getAbsolutePath());

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Exportación completada");
            alerta.setHeaderText("Informe exportado correctamente");
            alerta.setContentText( "El archivo se ha guardado en:\n"+ archivo.getAbsolutePath());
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
    
    private void mostrarAyuda (String ruta, String titulo){
        

        URL recurso = getClass().getResource(ruta);

        if (recurso == null) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de ayuda");
            alerta.setHeaderText("No se encuentra el documento de ayuda");
            alerta.setContentText("El documento solicitado no está disponible.");
            alerta.showAndWait();

            return;
        }

        WebView visorAyuda = new WebView();

        visorAyuda.getEngine().load(recurso.toExternalForm());

        Stage ventanaAyuda = new Stage();
        ventanaAyuda.setTitle(titulo);
        ventanaAyuda.setScene(new Scene(visorAyuda, 900, 700));

        ventanaAyuda.show();
        
    }
}
