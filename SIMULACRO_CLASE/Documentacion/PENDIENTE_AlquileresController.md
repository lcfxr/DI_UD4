# Simulacro SportRent · Dónde lo dejamos (martes 15-dic, 08:00)

## Hecho
- Pasos 1-11: Docker, MySQL (DBeaver), conector, adaptador DeporteMySQL, informe InformeAlquileres.jrxml completo (título, cabeceras, detalle, parámetro Material, Summary, gráfico).
- Paso 12: el .jrxml copiado a la app y la app arranca.
- Paso 13: GestorInformes terminada.
- Paso 14: initialize() terminado.
- Paso 15: generarInforme() a medias (validación hecha, falta generar y mostrar).

## Correcciones de AlquileresController
1. initialize(): correcto. Se puede borrar el comentario "//AÑADIR LA ACTIVACION DE LOS BOTONES" (ya está hecho).
2. Javadoc de initialize(): no es exacto. Mejor: "Carga los materiales en el combo, selecciona «Todos los materiales» y conecta los botones con sus métodos. Si falla la carga, desactiva el combo y el botón Generar."
3. generarInforme(): la validación está BIEN y cumple el enunciado (si el material no existe, sale el aviso y el return sale ANTES de tocar el informe anterior).
4. Texto del aviso: "Material no encontradi" -> "Material no encontrado".
5. Faltan los pasos 3 a 6 de generarInforme() (añadidos abajo, marcados con NUEVO).
6. Falta exportarInforme() (siguiente paso: lo hacemos juntas).
7. Erratas en tus comentarios (no las he tocado): "Su esta", "lo9s", "materiale sperfectamente".

## Código corregido (tus comentarios tal cual; lo nuevo marcado con NUEVO)

```java
package com.clasedam.gestionalquileres;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.StackPane;
import net.sf.jasperreports.engine.JasperPrint;
import javafx.embed.swing.SwingNode;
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
     * Carga los materiales en el combo, selecciona "Todos los materiales"
     * y conecta los botones con sus metodos. Si falla la carga,
     * desactiva el combo y el boton Generar.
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

            // NUEVO 3. Genera el informe y lo guarda (para exportarlo despues)
            informeActual = GestorInformes.generarInforme(material);

            // NUEVO 4. SwingNode: adaptador para meter el visor (Swing) en JavaFX
            SwingNode visor = new SwingNode();
            SwingUtilities.invokeLater(() -> {
                JRViewer visorJasper = new JRViewer(informeActual);
                visor.setContent(visorJasper);
            });

            // NUEVO 5. Quita el informe anterior y pone el nuevo
            //    (esto cumple "sustituye el anterior al generar otro")
            contenedorInforme.getChildren().setAll(visor);

            // NUEVO 6. Ya hay un informe valido: se puede exportar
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

    // SIGUIENTE PASO: exportarInforme() con FileChooser (lo hacemos juntas)
    private void exportarInforme() {

    }
}
```

## Lo que queda
1. exportarInforme() (FileChooser + aviso) + probar: Todos (10 · 200,00 €), Raqueta (3 · 36,00 €), "raqueta" en minúsculas, un material que no existe.
2. Tooltips en el combo y los 2 botones.
3. MenuButton "? Ayuda" arriba a la derecha (en el HBox vacío del FXML) con 5 opciones + mostrarAyuda().
4. Documentación: 4 plantillas + Javadoc + pasarlas a HTML.
5. Comentario con las herramientas usadas para la ayuda.
6. Chuletario de todos los pasos.
