/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.clasedam.gestioninformes;

import javafx.embed.swing.SwingNode;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.StackPane;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;

/**
 *
 * @author nerea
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
    
    //Guarda el ultimo informe generado para poder exportarlo despues a PDF
    private JasperPrint informeActual;
    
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
    }
    
    //Metodo que se ejecuta al pulsar generar informe
    private void generarInforme(){
        try{
            //1º Textos elegidos en el combo, sin espacios
            String ciudad=cmbCiudad.getEditor().getText().trim();
            
            //2º Si esta vacio o es "Todas las ciudades usamos un comodi para que salgan todas
            if(ciudad.isEmpty()||ciudad.equals("Todas las ciudades")){
                ciudad="%";
            }
            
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
    
}
