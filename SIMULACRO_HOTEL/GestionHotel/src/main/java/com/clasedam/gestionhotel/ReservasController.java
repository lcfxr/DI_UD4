package com.clasedam.gestionhotel;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.StackPane;
import net.sf.jasperreports.engine.JasperPrint;
import javafx.embed.swing.SwingNode;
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

    private JasperPrint informeActual;

    @FXML
    public void initialize() {

    }

    private void generarInforme() {

    }

    private void exportarInforme() {

    }
}
