package com.clasedam.gestionveterinaria;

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
 * Controla la interfaz gráfica de gestión de informes, permitiendo seleccionar una especie, generar y visualizar informes y exportarlos a PDF.
 *
 * @author Nerea Garcia Vergara
 */
public class ConsultasController {

    @FXML
    private ComboBox<String> cmbEspecie;

    @FXML
    private Button btnGenerar;

    @FXML
    private Button btnExportar;
    
     @FXML
    private MenuItem miDatos;

    @FXML
    private MenuItem miJavadoc;

    @FXML
    private MenuItem miManual;

    @FXML
    private MenuItem miReferencia;

    @FXML
    private MenuItem miTutorial;


    @FXML
    private StackPane contenedorInforme;

    private JasperPrint informeActual;

    /**
     * Inicializa la interfaz, carga las especies disponibles y selecciona la
     * opción de mostrar todos las consultas por defecto. Configura los eventos de
     * los botones de generación y exportación de informes, así como los de las
     * opciones del menú de ayuda para consultar la documentación técnica y de
     * usuario. Si se produce un error durante la carga de las especies,
     * deshabilita los controles afectados e informa al usuario.
     */
    @FXML
    public void initialize() {
        try{
            // Cargamos las especies disponibles en la base de datos.
            cmbEspecie.getItems().addAll(ConexionJDBC.obtenerEspecies());
            
            // Añadimos al principio la opción de mostrar todos las consultas.
            cmbEspecie.getItems().add(0, "Todas las especies");
            cmbEspecie.getSelectionModel().selectFirst();
        }catch (Exception e){
            //Deshabilitamos los controles que no pueden utilizarse correctamente si ha fallado la carga de los datos.
            cmbEspecie.setDisable(true);
            btnGenerar.setDisable(true);
            
            //Informamos al usuario del problema.
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de carga");
            alerta.setHeaderText("No se han podido cargar las especies");
            alerta.setContentText("Compruebe la disponibilidad de los datos");
            alerta.showAndWait();
            //Registramos los detalles técnicos para el desarrollador.
            e.printStackTrace();
        }
        //BOTONES
        btnGenerar.setOnAction(event->generarInforme());
        btnExportar.setOnAction(event->exportarInforme());
        miManual.setOnAction(event-> mostrarAyuda("/ayuda/manual/Manualusuario.html","Manual de usuario"));

        miReferencia.setOnAction(event-> mostrarAyuda("/ayuda/referencia/Guiadereferencia.html","Guía de referencia"));

        miTutorial.setOnAction(event-> mostrarAyuda("/ayuda/tutorial/Tutorial.html","Tutorial"));

        miDatos.setOnAction(event-> mostrarAyuda("/ayuda/datos/Documentaciondedatos.html","Documentación de datos"));

        miJavadoc.setOnAction(event-> mostrarAyuda("/ayuda/javadoc/index.html","Documentación técnica (Javadoc)"));

    }

    /**
     * Valida la especie introducida por el usuario, genera el informe correspondiente y lo muestra mediante un visor incrustado en la interfaz.
     *
     * Si la generación es correcta, habilita la exportación.
     */
    private void generarInforme() {
        try{
            // Recuperamos el texto escrito o seleccionado.
            String especie = cmbEspecie.getEditor().getText().trim();
            
            // Comprobamos si se solicitan todas las especies.
            if(especie.isEmpty()||especie.equals("Todas las especies")){
                
                especie="%";
                
                boolean encontrada=false;
                
                // Buscamos la especie sin distinguir mayúsculas y minúsculas.
                for(String nombre:cmbEspecie.getItems()){
                    if(nombre.equalsIgnoreCase(especie)){
                        especie=nombre;
                        encontrada=true;
                        break;
                    }
                }
                // Si la especie no existe, informamos al usuario y detenemos la generación del informe.
                if(!encontrada){
                    Alert alerta=new Alert(Alert.AlertType.WARNING);
                    alerta.setTitle("Especie no valida");
                    alerta.setHeaderText("La especie introducida no existe");
                    alerta.setContentText("Seleccione una especie de la lista");
                    alerta.showAndWait();
                    
                    cmbEspecie.requestFocus();
                    return;
                }
                
            }
            // Generamos el informe con los datos correspondientes.
            informeActual=GestorInformes.generarInforme(especie);
            
            // SwingNode permite incorporar componentes Swing dentro de una interfaz desarrollada con JavaFX.
            SwingNode visor=new SwingNode();
            
            // JRViewer es un componente Swing y debe crearse en el hilo de ejecución propio de Swing.
            SwingUtilities.invokeLater(()->{
                JRViewer visorJasper= new JRViewer(informeActual);
                visor.setContent(visorJasper);
            });
            
            // Sustituimos el mensaje inicial por el visor.
            contenedorInforme.getChildren().setAll(visor);
            btnExportar.setDisable(false);
            
        }catch(Exception e){
            //Informamos al usuario del problema.
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de carga");
            alerta.setHeaderText("No se han podido cargar las especies");
            alerta.setContentText("Compruebe la disponibilidad de los datos");
            alerta.showAndWait();
            //Registramos los detalles técnicos para el desarrollador.
            e.printStackTrace();  
        }
    }

    /**
     * Permite al usuario seleccionar la ubicación y el nombre del archivo PDF y exporta el informe actual.
     *
     * Informa del resultado de la operación y contempla la cancelación del diálogo de guardado.
     */
    private void exportarInforme() {
        
        // Abrimos un diálogo para que el usuario pueda elegir el nombre y la ubicación del archivo.
        FileChooser selector = new FileChooser();
        selector.setTitle("Exportar informe a PDF");
        selector.setInitialFileName("InformeConsultas.pdf");
        
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Docuementos PDF", "*.pdf"));
        
        File archivo=selector.showSaveDialog(btnExportar.getScene().getWindow());
        
        // Si el usuario cancela, no realizamos ninguna operación.
        if(archivo==null){
            return;
        }
        
        try{
            // Exportamos el informe que ya tenemos generado.
            GestorInformes.exportarPDF(informeActual, archivo.getAbsolutePath());
            
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Exportación completada");
            alerta.setHeaderText("Informe exportado correctamente");
            alerta.setContentText("El archivo se ha guardado en:\n"+ archivo.getAbsolutePath());
            alerta.showAndWait();
            
        }catch(Exception e){
            //Informamos al usuario del problema.
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de exportacion");
            alerta.setHeaderText("No se han podido exportar el informe");
            alerta.setContentText("Compruebe la ubicacion y los permisos de escritura");
            alerta.showAndWait();
            //Registramos los detalles técnicos para el desarrollador.
            e.printStackTrace();
        }
        
    }
    
    /**
     * Muestra un documento de ayuda HTML en una ventana independiente,
     * permitiendo su consulta sin cerrar la aplicación principal ni perder el
     * informe generado. Si el documento no se encuentra entre los recursos de
     * la aplicación, informa al usuario mediante un mensaje de error.
     *
     * @param ruta ruta del documento HTML dentro de los recursos de la aplicación
     * @param titulo título de la ventana de ayuda
     */
    private void mostrarAyuda(String ruta, String titulo){
        
        // Localizamos el documento HTML entre los recursos del proyecto.
        URL recurso=getClass().getResource(ruta);
        
        // Comprobamos que el documento existe antes de intentar cargarlo.
        if (recurso == null) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de ayuda");
            alerta.setHeaderText("No se encuentra el documento de ayuda");
            alerta.setContentText("El documento solicitado no está disponible.");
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
