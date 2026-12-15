package com.clasedam.gestionalquileres;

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
 *Creacion de la clase GestorInformes para poder generar los informes en PDF de el archivo añadido sobre los alquileres de los materiales.
 * @author Nerea Garcia Vergara
 */
public class GestorInformes {
    
    /**
     * Metodo para generar el informe filtrado por el material
     * @param material nombre del material para filtrar
     * @return devuelve el informe del material elegido o todos los materiales
     * @throws Exception Falla si hay un error al conectar, compilar o rellenar el informe
     */
    public static JasperPrint generarInforme(String material)throws Exception {
        try(Connection conexion = ConexionJDBC.conectar();
            InputStream archivo=GestorInformes.class.getResourceAsStream("/informes/InformeAlquileres.jrxml")){
                
            //1º Compilar el jrxml
            JasperReport informe = JasperCompileManager.compileReport(archivo);
            
            //2º Preparar los parametros
            Map<String, Object>parametros=new HashMap<>();
            parametros.put("Material", material);
            
            //3º Rellenar el informe con los datos
            return JasperFillManager.fillReport(informe, parametros, conexion);
                
        }
    }

    /**
     * Metodo para guardar el informe ya generado como PDF
     * @param informe informe realizado anteriormente
     * @param ruta Es la ruta donde se va a guardar el archivo
     * @throws JRException al no poder exportar el PDF
     */
    public static void exportarPDF(JasperPrint informe, String ruta)throws JRException {
        //Escribe el informe PDF de la ruta indicada
        JasperExportManager.exportReportToPdfFile(informe, ruta);

    }
}
