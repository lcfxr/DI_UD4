/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.clasedam.gestioninformes;

import java.io.File;
import java.net.URL;
import javafx.embed.swing.SwingNode;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;

/**
 * Esta clase es la que controla los botones y todas las funcionalidades de la ventana
 * @author Nerea Garcia Vergara
 */
public class InformesController {
     @FXML
    private Button btnExportar;

    @FXML
    private Button btnGenerar;

    @FXML
    private ComboBox<String> cmbCiudad;

    @FXML
    private StackPane contenedorInforme;

    @FXML
    private MenuItem miDocumentacionDatos;

    @FXML
    private MenuItem miGuiaReferencia;

    @FXML
    private MenuItem miJavadoc;

    @FXML
    private MenuItem miManualUsuario;

    @FXML
    private MenuItem miTutorial;

    
    //Guarda el ultimo informe generado para poder exportarlo despues a PDF
    private JasperPrint informeActual;
    
    /**
     * Este metodo prepara los botones para que se activen al pulsarlos, tambien prepara la visualizacion de la ventana
     */
    @FXML
    public void initialize(){
        try{
            // Mete en el combo todas las ciudades de la BD
            cmbCiudad.getItems().addAll(ConexionJDBC.obtenerCiudades());
            
            //Añade todas las ciudades en la posicion 0 que sera la 1º de la lista
            cmbCiudad.getItems().add(0, "Todas las ciudades");
            
            //Deja seleccionada la 1º opcion
            cmbCiudad.getSelectionModel().selectFirst();
        }catch (Exception e){
            //Si falla la bbdd desactiva el combo y el boton
            cmbCiudad.setDisable(true);
            btnGenerar.setDisable(true);
            e.printStackTrace();
            System.out.println("ERROR: " +e.getMessage());
            
        }
        btnGenerar.setOnAction(event->generarInforme());//Cuando se pulse el boton Generar se ejecuta generarInformes
        btnExportar.setOnAction(event -> exportarPDF());//Cuando le demos a exportar se ejecuta exportarPdf
        //Botones de la ayuda
        miManualUsuario.setOnAction(event -> mostrarAyuda("/ayuda/manual/Manualusuario.html","Manual de usuario"));
        miGuiaReferencia.setOnAction(event -> mostrarAyuda("/ayuda/referencia/Guiadereferencia.html","Guía de referencia"));
        miTutorial.setOnAction(event -> mostrarAyuda("/ayuda/tutorial/Tutorial.html","Tutorial"));
        miDocumentacionDatos.setOnAction(event -> mostrarAyuda("/ayuda/datos/Documentaciondedatos.html","Documentación de datos"));
        miJavadoc.setOnAction(event -> mostrarAyuda("/ayuda/javadoc/index.html","Documentación técnica (Javadoc)"));
    }
    
    /**
     * Metodo que se ejecuta al pulsar generar informe.
     * Valida la ciudad, genera el informe y lo enseña en el visor.
     */
    private void generarInforme(){
        try{
            //1º Textos elegidos en el combo, sin espacios
            String ciudad=cmbCiudad.getEditor().getText().trim();
            
            //2º Si esta vacio o es "Todas las ciudades usamos un comodi para que salgan todas
            if(ciudad.isEmpty()||ciudad.equals("Todas las ciudades")){
                ciudad="%";
            }else{
                //Esta parte es para que no tengamos que poner la ciudad perfctamente, no importan las mayúsculas: "madrid" vale igual que "Madrid"
                boolean encontrada=false;
                for(String nombre: cmbCiudad.getItems()){
                    if(nombre.equalsIgnoreCase(ciudad)){
                        ciudad=nombre;
                        encontrada=true;
                        break;
                    }
                }
                if(!encontrada){
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Ciudad no encontrada");
                    alerta.setHeaderText("La ciudad introducida no existe");
                    alerta.setContentText("Selecciona una ciudad valida");
                    alerta.showAndWait();
                    cmbCiudad.requestFocus();//Pone el cursor en el combo para que corrija
                    return;
                }
            }
             System.out.println("Ciudad elegida: [" + ciudad + "]");
            
            //3º Genera el informe y lo guarda
            informeActual=GestorInformes.generarInforme(ciudad);
            
            //4º Swing Node: Adaptador para meter Swng en JavaFC
            SwingNode visor = new SwingNode();
            
            //JRViewer es de Swing: se crea en el hilo Swing
            SwingUtilities.invokeLater(()->{
                JRViewer visorJasper = new JRViewer(informeActual);
                visor.setContent(visorJasper);
            });
            
            //5º Quita el label del centro y pone el visor
            contenedorInforme.getChildren().setAll(visor);
            
            //6º Si hay un informe se activa el boton de exportar
            btnExportar.setDisable(false);
        }catch(Exception e){
            System.out.println("ERROR: " +e.getMessage());
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se ha podido generar el informe");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
            e.printStackTrace();
        }
    }
    
    /**
     * Metodo para exportar el PDF.
     * En este metodo se pide donde guardar el PDF, tiene avisos si ha habido algun error y exporta el PDF.
     */
    public void exportarPDF(){
        
        //Preparar a ventana de guardar como
        FileChooser selector= new FileChooser();
        selector.setTitle("Exportar informe a PDF");
        selector.setInitialFileName("InformePedidos.pdf");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documentos PDF", "*.pdf"));
        
        //Abre la ventana encima de la nuestra
        File archivo = selector.showSaveDialog(btnExportar.getScene().getWindow());
        
        // Si pulsa cancelar el archivo es null y salimos
        if(archivo==null){
            return;
        }
        
        try{
            //Exporta el infomre guardado a la ruta elegida
            GestorInformes.exportarPDF(informeActual, archivo.getAbsolutePath());//informeActual es el infomre que se genero y path es la ruta completa
            
            //Ahora avisamos de que esta todo bien
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Exportacion completada");
            alerta.setContentText("Guardado en " +archivo.getAbsolutePath());
            alerta.showAndWait();
            
        }catch(Exception e){
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de exportacion");
            alerta.setHeaderText("No se ha podido exportar el informe");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
            e.printStackTrace();
            
        }
    }
    
    public void mostrarAyuda(String ruta, String titulo){
        
        //1º Busca el HTML dentro de resources y devuelve la direccion si existe
        URL recurso=getClass().getResource(ruta);
        
        //2º Si no lo encuentra avisa y sale del metodo
        if(recurso==null){
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de ayuda");
            alerta.setHeaderText(
                    "No se encuentra el documento de ayuda");
            alerta.setContentText(
                    "El documento no está disponible.");
            alerta.showAndWait();
            return; // sale sin crear la ventana
        }
        
        //3º Crea un mini navegador
        WebView visorAyuda=new WebView();
        visorAyuda.getEngine().load(recurso.toExternalForm());//el motor del navegador, carga la pagina y convierte la URL a texto.
        
        //4º Crea la ventana NUEVA
        Stage ventanaAyuda= new Stage();
        
        //Titulo de la ventana
        ventanaAyuda.setTitle(titulo);
        ventanaAyuda.setScene(new Scene(visorAyuda, 900, 700));
        
        //5º Enseña la ventana 
        ventanaAyuda.show();
        
              
    }
    
}
