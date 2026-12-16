package com.clasedam.gestionveterinaria;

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
/**
 ** Gestiona la generación y exportación de informes mediante la biblioteca
 * JasperReports.
 *
 * @author Nerea Garcia Vergara
 */
public class GestorInformes {
    /**
     * Genera un informe de pedidos filtrado por ciudad.
     *
     * @param especie especie seleccionada o comodín % para todos los pedidos
     * @return informe generado con los datos correspondientes
     * @throws Exception si se produce un error durante la generación
     */
    public static JasperPrint generarInforme(String especie)throws Exception {
        // Establecemos la conexión con la base de datos y recuperamos el diseño del informe.
        try(Connection conexion = ConexionJDBC.conectar();
            InputStream archivo = GestorInformes.class.getResourceAsStream("/informes/InformeConsultas.jrxml")){
            
            //1º Compilamos el diseño creado en Jaspersoft Studio.
            JasperReport informe = JasperCompileManager.compileReport(archivo);
            
            //2ºAsignamos un valor al parámetro Especie que definimos en el diseño del informe.
            Map<String,Object>parametros= new HashMap<>();
            parametros.put("Especie", especie);
            
            // 3. Generamos el informe utilizando los parámetros y los datos obtenidos mediante la conexión JDBC.
            return JasperFillManager.fillReport(informe, parametros, conexion);
        }

    }

    /**
     * Exporta un informe previamente generado a un archivo PDF.
     *
     * @param informe informe que se desea exportar
     * @param ruta ruta de destino del archivo PDF
     * @throws JRException si se produce un error durante la exportación
     */
    public static void exportarPDF(JasperPrint informe, String ruta)throws JRException {
        JasperExportManager.exportReportToPdfFile(informe, ruta);

    }
}
