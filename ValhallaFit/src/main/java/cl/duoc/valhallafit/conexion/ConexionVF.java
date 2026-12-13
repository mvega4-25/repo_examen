package cl.duoc.valhallafit.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a MySQL y entrega conexiones.
 * Esta conexion es unica.
 */
public class ConexionVF {

    private static final String URL = "jdbc:mysql://localhost:3306/valhallafit";
    private static final String USUARIO = "root";
    private static final String CLAVE = "elmatypro5";

    private ConexionVF() {
    }

    /**
     * @return la conexión abierta a la base de datos.
     * @throws SQLException si no se pudo conectar de manera correcta.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Conexión establecida con " + con.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("No fue posible conectarse a la base de datos: " + e.getMessage());
        }
    }
}
