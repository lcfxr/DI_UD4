/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.clasedam.gestioninformes;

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
 *Creacion de la clase GestorInformes para poder generar los informes en PDF de el archivo añadido sobre pedidos de ciudades.
 * @author Nerea Garcia Vergara
 */
public class GestorInformes {

    /**
     * Metodo para generar el informe filtrado por la ciudad
     * @param ciudad nombre de la ciudad para filtrar, o "%" para todas
     * @return devuelve el informe de la ciudad elegida o todas las ciudades
     * @throws Exception  Falla si hay un error al conectar, compilar o rellenar el informe
     */
    public static JasperPrint generarInforme(String ciudad) throws Exception{
        try(Connection conexion = ConexionJDBC.conectar();
            InputStream archivo = GestorInformes.class.getResourceAsStream("/informes/InformePedidos.jrxml")){
            
            //1. Compilar el jrxml
            JasperReport informe=JasperCompileManager.compileReport(archivo);
            
            //2. Preparar los parametros
            Map<String, Object>parametros=new HashMap<>();
            parametros.put("Ciudad", ciudad);
            
            //3. Rellenar el informe con los datos
            return JasperFillManager.fillReport(informe,parametros, conexion );
  
        } 
    }
    

    /**
     * Metodo para guardar el informe ya generado como PDF
     * @param informe informe realizado anteriormente
     * @param ruta Es la ruta donde se va aguardr el archivo
     * @throws JRException al no poder exportar el PDF
     */
    public static void exportarPDF(JasperPrint informe, String ruta) throws JRException{
         //Escribe el informe en PDF de la ruta indicada
         JasperExportManager.exportReportToPdfFile(informe, ruta);
    }
}
