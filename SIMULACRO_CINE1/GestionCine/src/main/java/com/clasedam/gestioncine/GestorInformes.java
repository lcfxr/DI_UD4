package com.clasedam.gestioncine;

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
 * Gestiona la generacion y exportacion de informes mediante la biblioteca JasperReports
 * @author Nerea Garcia Vergara
 */
public class GestorInformes {

    /**
     * Genera un informe de pedidos filtrados por sala
     * @param sala sala seleccionada o 0 para todas las salas
     *@return informe generado con los datos correspondientes
     * @throws Exception si se produce un error durante la generación
     */
    public static JasperPrint generarInforme(int sala)throws Exception {
        //Establecemos la conexion co9n la base de datos y recuperamos el diseño del informe
        try(Connection conexion = ConexionJDBC.conectar();
            InputStream archivo=GestorInformes.class.getResourceAsStream("/informes/InformeVentas.jrxml")){
            
            //º. Compilamos el diseño creado en JasperStudio
            JasperReport informe = JasperCompileManager.compileReport(archivo);
            
            //2º Asignamos un valor al parametro sala
            Map<String, Object>parametros=new HashMap<>();
            parametros.put("Sala", sala);
            
            //3º Generamos el informe utilizando los parametros y los datos obtenidos mediante la conexion JDBC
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
