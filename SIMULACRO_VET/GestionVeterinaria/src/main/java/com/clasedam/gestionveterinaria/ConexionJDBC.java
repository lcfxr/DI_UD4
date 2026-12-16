package com.clasedam.gestionveterinaria;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona el acceso a los datos de VetSur. Carga la información del
 * fichero CSV en una base de datos HSQLDB en memoria.
 *
 * @author Profesorado DI
 */
public class ConexionJDBC {

    /**
     * Crea una conexión con la base de datos en memoria y carga los registros
     * del fichero Consultas.csv.
     *
     * @return conexión con la base de datos
     * @throws SQLException si se produce un error de acceso a los datos
     * @throws IOException si no se puede leer el fichero CSV
     */
    public static Connection conectar()
            throws SQLException, IOException {

        Connection conexion = DriverManager.getConnection(
                "jdbc:hsqldb:mem:veterinaria", "sa", "");

        try {
            // Creamos la estructura de la tabla.
            try (Statement sentencia = conexion.createStatement()) {

                sentencia.executeUpdate("DROP TABLE IF EXISTS CONSULTAS");

                sentencia.executeUpdate("""
                    CREATE TABLE CONSULTAS (
                        ID INTEGER PRIMARY KEY,
                        MASCOTA VARCHAR(50) NOT NULL,
                        ESPECIE VARCHAR(30) NOT NULL,
                        FECHA DATE NOT NULL,
                        TRATAMIENTO VARCHAR(50) NOT NULL,
                        IMPORTE DECIMAL(10,2) NOT NULL
                    )
                    """);
            }

            // Localizamos el fichero entre los recursos.
            InputStream recurso = ConexionJDBC.class
                    .getResourceAsStream("/informes/Consultas.csv");

            if (recurso == null) {
                throw new IOException("No se encuentra el fichero Consultas.csv");
            }

            String sql = """
                INSERT INTO CONSULTAS
                (ID, MASCOTA, ESPECIE, FECHA, TRATAMIENTO, IMPORTE)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // Leemos e incorporamos los registros del CSV.
            try (BufferedReader lector = new BufferedReader(
                    new InputStreamReader(recurso, StandardCharsets.UTF_8));
                 PreparedStatement sentencia = conexion.prepareStatement(sql)) {

                // Omitimos la cabecera del fichero.
                lector.readLine();

                String linea;
                while ((linea = lector.readLine()) != null) {
                    String[] datos = linea.split(",", -1);
                    sentencia.setInt(1, Integer.parseInt(datos[0]));
                    sentencia.setString(2, datos[1]);
                    sentencia.setString(3, datos[2]);
                    sentencia.setDate(4, Date.valueOf(
                            LocalDate.parse(datos[3], formato)));
                    sentencia.setString(5, datos[4]);
                    sentencia.setBigDecimal(6, new BigDecimal(datos[5]));
                    sentencia.executeUpdate();
                }
            }

            return conexion;

        } catch (SQLException | IOException | RuntimeException e) {
            conexion.close();
            throw e;
        }
    }

    /**
     * Obtiene las especies que tienen consultas, sin duplicados y ordenadas alfabéticamente.
     *
     * @return lista de valores para el selector
     * @throws SQLException si falla la consulta
     * @throws IOException si falla la carga de los datos
     */
    public static List<String> obtenerEspecies()
            throws SQLException, IOException {

        List<String> lista = new ArrayList<>();

        String sql = """
            SELECT DISTINCT ESPECIE
            FROM CONSULTAS
            ORDER BY ESPECIE
            """;

        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                lista.add(resultado.getString("ESPECIE"));
            }
        }

        return lista;
    }
}
