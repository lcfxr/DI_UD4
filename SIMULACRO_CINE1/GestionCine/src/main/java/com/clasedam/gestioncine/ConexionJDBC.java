package com.clasedam.gestioncine;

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
 * Gestiona el acceso a los datos de las ventas de entradas. Carga la
 * información del fichero CSV en una base de datos HSQLDB en memoria.
 *
 * @author Profesorado DI
 */
public class ConexionJDBC {

    /**
     * Crea una conexión con la base de datos en memoria y carga los registros
     * del fichero Ventas.csv.
     *
     * @return conexión con la base de datos
     * @throws SQLException si se produce un error de acceso a los datos
     * @throws IOException si no se puede leer el fichero CSV
     */
    public static Connection conectar()
            throws SQLException, IOException {

        Connection conexion = DriverManager.getConnection(
                "jdbc:hsqldb:mem:cine", "sa", "");

        try {
            // Creamos la estructura de la tabla.
            try (Statement sentencia = conexion.createStatement()) {

                sentencia.executeUpdate("DROP TABLE IF EXISTS VENTAS");

                sentencia.executeUpdate("""
                    CREATE TABLE VENTAS (
                        ID INTEGER PRIMARY KEY,
                        PELICULA VARCHAR(100) NOT NULL,
                        SALA INTEGER NOT NULL,
                        FECHA DATE NOT NULL,
                        ENTRADAS INTEGER NOT NULL,
                        IMPORTE DECIMAL(10,2) NOT NULL
                    )
                    """);
            }

            // Localizamos el fichero entre los recursos.
            InputStream recurso = ConexionJDBC.class
                    .getResourceAsStream("/informes/Ventas.csv");

            if (recurso == null) {
                throw new IOException("No se encuentra el fichero Ventas.csv");
            }

            String sql = """
                INSERT INTO VENTAS
                (ID, PELICULA, SALA, FECHA, ENTRADAS, IMPORTE)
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
                    sentencia.setInt(3, Integer.parseInt(datos[2]));
                    sentencia.setDate(4, Date.valueOf(
                            LocalDate.parse(datos[3], formato)));
                    sentencia.setInt(5, Integer.parseInt(datos[4]));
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
     * Obtiene los números de sala que tienen ventas, sin duplicados y
     * ordenados de menor a mayor.
     *
     * @return lista de números de sala
     * @throws SQLException si falla la consulta
     * @throws IOException si falla la carga de los datos
     */
    public static List<Integer> obtenerSalas()
            throws SQLException, IOException {

        List<Integer> salas = new ArrayList<>();

        String sql = """
            SELECT DISTINCT SALA
            FROM VENTAS
            ORDER BY SALA
            """;

        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                salas.add(resultado.getInt("SALA"));
            }
        }

        return salas;
    }
}
