package com.clasedam.gestioninformes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.Date;
import java.math.BigDecimal;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 ** Gestiona la conexión con la base de datos HSQLDB en memoria y la carga de
 * los pedidos desde un archivo CSV.
 *
 * @author Celia
 */
public class ConexionJDBC {

    /**
     * Establece una conexión con la base de datos en memoria, crea la tabla de
     * pedidos y carga los datos del archivo CSV.
     *
     * @return conexión con la base de datos preparada para su uso
     * @throws Exception si se produce un error durante la conexión o la carga
     * de los datos
     */
    public static Connection conectar() throws Exception {

        Connection conexion = DriverManager.getConnection(
                "jdbc:hsqldb:mem:pedidos", "sa", "");

        try (Statement st = conexion.createStatement()) {

            st.executeUpdate("DROP TABLE IF EXISTS ORDERS");

            st.executeUpdate("""
                CREATE TABLE ORDERS (
                    ORDERID INTEGER PRIMARY KEY,
                    CUSTOMERID VARCHAR(20),
                    ORDERDATE TIMESTAMP,
                    SHIPCITY VARCHAR(100),
                    FREIGHT DECIMAL(10,2)
                )
                """);
        }

        String sql = "INSERT INTO ORDERS VALUES (?, ?, ?, ?, ?)";

        DateTimeFormatter formato
                = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        ConexionJDBC.class.getResourceAsStream(
                                "/informes/Pedidos.csv"),
                        StandardCharsets.UTF_8)); PreparedStatement ps = conexion.prepareStatement(sql)) {

            br.readLine();

            String linea;

            while ((linea = br.readLine()) != null) {

                String[] datos = linea.split(",", -1);

                ps.setInt(1, Integer.parseInt(datos[0]));
                ps.setString(2, datos[1]);
                ps.setDate(3, Date.valueOf(
                        LocalDate.parse(datos[2], formato)));
                ps.setString(4, datos[3]);
                ps.setBigDecimal(5, new BigDecimal(datos[4]));

                ps.executeUpdate();
            }
        }

        return conexion;
    }

    /**
     * Recupera las ciudades disponibles en la base de datos, sin duplicados y
     * ordenadas alfabéticamente.
     *
     * @return lista de ciudades disponibles
     * @throws Exception si se produce un error al consultar la base de datos
     */
    public static List<String> obtenerCiudades() throws Exception {

        List<String> ciudades = new ArrayList<>();

        // Recuperamos las ciudades sin duplicados
        // y ordenadas alfabéticamente.
        String sql = """
        SELECT DISTINCT SHIPCITY
        FROM ORDERS
        ORDER BY SHIPCITY
        """;

        try (Connection conexion = conectar(); Statement st = conexion.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            // Recorremos los resultados de la consulta
            // y añadimos cada ciudad a la lista.
            while (rs.next()) {
                ciudades.add(rs.getString("SHIPCITY"));
            }
        }

        return ciudades;
    }
}
