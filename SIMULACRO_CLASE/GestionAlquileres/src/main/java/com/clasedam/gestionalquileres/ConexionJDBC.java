package com.clasedam.gestionalquileres;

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
 * Gestiona el acceso a los datos de los alquileres. Carga la información del
 * fichero CSV en una base de datos HSQLDB en memoria.
 *
 * @author Celia
 */
public class ConexionJDBC {

    /**
     * Crea una conexión con la base de datos en memoria y carga los registros
     * del fichero Alquileres.csv.
     *
     * @return conexión con la base de datos
     * @throws SQLException si se produce un error de acceso a los datos
     * @throws IOException si no se puede leer el fichero CSV
     */
    public static Connection conectar()
            throws SQLException, IOException {

        Connection conexion = DriverManager.getConnection(
                "jdbc:hsqldb:mem:alquileres", "sa", "");

        try {
            // Creamos la estructura de la tabla.
            try (Statement sentencia = conexion.createStatement()) {

                sentencia.executeUpdate(
                        "DROP TABLE IF EXISTS ALQUILERES");

                sentencia.executeUpdate("""
                    CREATE TABLE ALQUILERES (
                        ID INTEGER PRIMARY KEY,
                        MATERIAL VARCHAR(100) NOT NULL,
                        FECHA DATE NOT NULL,
                        UNIDADES INTEGER NOT NULL,
                        IMPORTE DECIMAL(10,2) NOT NULL
                    )
                    """);
            }

            // Localizamos el fichero entre los recursos.
            InputStream recurso = ConexionJDBC.class
                    .getResourceAsStream("/informes/Alquileres.csv");

            if (recurso == null) {
                throw new IOException(
                        "No se encuentra el fichero Alquileres.csv");
            }

            String sql = """
                INSERT INTO ALQUILERES
                (ID, MATERIAL, FECHA, UNIDADES, IMPORTE)
                VALUES (?, ?, ?, ?, ?)
                """;

            DateTimeFormatter formato
                    = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // Leemos e incorporamos los registros del CSV.
            try (BufferedReader lector = new BufferedReader(
                    new InputStreamReader(
                            recurso, StandardCharsets.UTF_8)); PreparedStatement sentencia
                    = conexion.prepareStatement(sql)) {

                // Omitimos la cabecera del fichero.
                lector.readLine();

                String linea;

                while ((linea = lector.readLine()) != null) {

                    String[] datos = linea.split(",", -1);

                    sentencia.setInt(1,
                            Integer.parseInt(datos[0]));

                    sentencia.setString(2, datos[1]);

                    sentencia.setDate(3, Date.valueOf(
                            LocalDate.parse(datos[2], formato)));

                    sentencia.setInt(4,
                            Integer.parseInt(datos[3]));

                    sentencia.setBigDecimal(5,
                            new BigDecimal(datos[4]));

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
     * Obtiene los tipos de material disponibles, sin duplicados y ordenados
     * alfabéticamente.
     *
     * @return lista de materiales disponibles
     * @throws SQLException si falla la consulta
     * @throws IOException si falla la carga de los datos
     */
    public static List<String> obtenerMateriales()
            throws SQLException, IOException {

        List<String> materiales = new ArrayList<>();

        String sql = """
            SELECT DISTINCT MATERIAL
            FROM ALQUILERES
            ORDER BY MATERIAL
            """;

        try (Connection conexion = conectar(); Statement sentencia = conexion.createStatement(); ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                materiales.add(resultado.getString("MATERIAL"));
            }
        }

        return materiales;
    }
}
