package com.clasedam.gestionalquileres;

import java.io.File;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.StackPane;
import net.sf.jasperreports.engine.JasperPrint;
import javafx.embed.swing.SwingNode;
import javafx.stage.FileChooser;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.swing.JRViewer;

/**
 * Esta clase es la que controla los botones y todas las funcionalidades de la ventana
 * @author Nerea Garcia Vergara
 */
public class AlquileresController {

    @FXML
    private ComboBox<String> cmbMaterial;

    @FXML
    private Button btnGenerar;

    @FXML
    private Button btnExportar;

    @FXML
    private StackPane contenedorInforme;

    //Guarda el ultimo informe generado para poder exportarlo despues a PDF
    private JasperPrint informeActual;

     /**
     * Este metodo prepara los botones para que se activen al pulsarlos, tambien prepara la visualizacion de la ventana
     */
    @FXML
    public void initialize() {
        try{
            //Mete en el combo todos los materiales de la BD
            cmbMaterial.getItems().addAll(ConexionJDBC.obtenerMateriales());
            //Añade todos los materiales en la posicion 0 que sera la 1º de la lista
            cmbMaterial.getItems().add(0, "Todos los materiales");
            //Deja seleccionado la 1º opcion
            cmbMaterial.getSelectionModel().selectFirst();
            
        }catch(Exception e){
            //Si falla la bbdd desactiva el combo y el boton
            cmbMaterial.setDisable(true);
            btnGenerar.setDisable(true);
            e.printStackTrace();
            System.out.println("Error: " +e.getMessage());
        }
        //AÑADIR LA ACTIVACION DE LOS BOTONES
        btnGenerar.setOnAction(event->generarInforme());
        btnExportar.setOnAction(event->exportarInforme());
        

    }

    /**
     * Metodo que se ejecuta al pulsar generar informe.
     * Valida el material, genera el informe y lo enseña en el visor.
     */
    private void generarInforme() {
        try{
            //1º Textos elegidos en el combo sin espacios
            String material=cmbMaterial.getEditor().getText().trim();
            
            //2º Su esta vacio o es "Todos los materiales usamos un comodin para que salgan todos lo9s materiales
            if(material.isEmpty()|| material.equals("Todos los materiales")){
                material="%";
            }else{
                //Esta parte es para que no tengamos que poner lo9s materiale sperfectamente
                boolean encontrada=false;
                for(String nombre:cmbMaterial.getItems()){
                    if(nombre.equalsIgnoreCase(material)){
                        material=nombre;
                        encontrada=true;
                        break;
                    }
                }
                if(!encontrada){
                    Alert alerta = new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Material no encontrado");
                    alerta.setHeaderText("El material introducido no existe");
                    alerta.setContentText("Selecciona un material valido");
                    alerta.showAndWait();
                    cmbMaterial.requestFocus();//Pone el cursor en el combo para que corrija
                    return;
                    
                }
            }
            System.out.println("Material elegido: [" + material + "]");

            //3º Genera el info9rme y lo guarda
            informeActual=GestorInformes.generarInforme(material);
            
            //4º SwingNode -> Adaptador para meter Swng en JavaFC
            SwingNode visor= new SwingNode();
            
            //se crea en el hilo Swing
            SwingUtilities.invokeLater(()->{
                JRViewer visorJasper = new JRViewer(informeActual);
                visor.setContent(visorJasper);
            });
            
            //5º Quita el label del centro y pone el visorç
            contenedorInforme.getChildren().setAll(visor);
            
            //6º. Si hay un informe se activa el bo9ton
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
    private void exportarInforme() {
        
        //Preparar la ventana de guardar como
        FileChooser selector= new FileChooser();
        selector.setTitle("Exportar informe a PDF");
        selector.setInitialFileName("InformeAlquileres.pdf");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documentos PDF","*.pdf"));
        
        //Abre una ventana encima 
        File archivo=selector.showSaveDialog(btnExportar.getScene().getWindow());
        
        //Si pulsa cancelar el archivo es null y salimos
        if(archivo==null){
            return;
        }
        
        try{
            //Exporta el informe guardado a la ruta elegida
            GestorInformes.exportarPDF(informeActual, archivo.getAbsolutePath());
            
            //Avisamos de que esta todo bien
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
}
