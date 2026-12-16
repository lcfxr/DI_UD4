package com.clasedam.gestionhotel;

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
 * Gestiona el acceso a los datos de Hotel Mirador. Carga la información del
 * fichero CSV en una base de datos HSQLDB en memoria.
 *
 * @author Profesorado DI
 */
public class ConexionJDBC {

    /**
     * Crea una conexión con la base de datos en memoria y carga los registros
     * del fichero Reservas.csv.
     *
     * @return conexión con la base de datos
     * @throws SQLException si se produce un error de acceso a los datos
     * @throws IOException si no se puede leer el fichero CSV
     */
    public static Connection conectar()
            throws SQLException, IOException {

        Connection conexion = DriverManager.getConnection(
                "jdbc:hsqldb:mem:hotel", "sa", "");

        try {
            // Creamos la estructura de la tabla.
            try (Statement sentencia = conexion.createStatement()) {

                sentencia.executeUpdate("DROP TABLE IF EXISTS RESERVAS");

                sentencia.executeUpdate("""
                    CREATE TABLE RESERVAS (
                        ID INTEGER PRIMARY KEY,
                        CLIENTE VARCHAR(60) NOT NULL,
                        PLANTA INTEGER NOT NULL,
                        TIPO VARCHAR(20) NOT NULL,
                        FECHA DATE NOT NULL,
                        NOCHES INTEGER NOT NULL,
                        IMPORTE DECIMAL(10,2) NOT NULL
                    )
                    """);
            }

            // Localizamos el fichero entre los recursos.
            InputStream recurso = ConexionJDBC.class
                    .getResourceAsStream("/informes/Reservas.csv");

            if (recurso == null) {
                throw new IOException("No se encuentra el fichero Reservas.csv");
            }

            String sql = """
                INSERT INTO RESERVAS
                (ID, CLIENTE, PLANTA, TIPO, FECHA, NOCHES, IMPORTE)
                VALUES (?, ?, ?, ?, ?, ?, ?)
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
                    sentencia.setInt(3, Integer.parseInt(datos[2]));
                    sentencia.setString(4, datos[3]);
                    sentencia.setDate(5, Date.valueOf(
                            LocalDate.parse(datos[4], formato)));
                    sentencia.setInt(6, Integer.parseInt(datos[5]));
                    sentencia.setBigDecimal(7, new BigDecimal(datos[6]));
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
     * Obtiene los números de planta que tienen reservas, sin duplicados y ordenados de menor a mayor.
     *
     * @return lista de valores para el selector
     * @throws SQLException si falla la consulta
     * @throws IOException si falla la carga de los datos
     */
    public static List<Integer> obtenerPlantas()
            throws SQLException, IOException {

        List<Integer> lista = new ArrayList<>();

        String sql = """
            SELECT DISTINCT PLANTA
            FROM RESERVAS
            ORDER BY PLANTA
            """;

        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                lista.add(resultado.getInt("PLANTA"));
            }
        }

        return lista;
    }
}
