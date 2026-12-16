package com.clasedam.gestionhotel;

import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

public class GestorInformes {

    public static JasperPrint generarInforme(int planta)throws Exception {

        try (Connection conexion = ConexionJDBC.conectar(); 
                InputStream archivo = GestorInformes.class.getResourceAsStream("/informes/InformeReservas.jrxml")) {

            JasperReport informe= JasperCompileManager.compileReport(archivo);

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("Planta", planta);

            return JasperFillManager.fillReport(informe, parametros, conexion);
        }
    }

    public static void exportarPDF(JasperPrint informe, String ruta)throws JRException {
        
        JasperExportManager.exportReportToPdfFile(informe, ruta);

    }
}
