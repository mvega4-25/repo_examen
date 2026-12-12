package cl.duoc.valhallafit.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a MySQL y entrega conexiones.
 * Ninguna otra clase del proyecto contiene estos datos.
 */
public class ConexionVF {

    // =====================================================================
    // Cambia estos tres valores por los de tu MySQL (aquí la clave es la misma del ejemplo ServicioTecnico: system).
    //   URL: jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    // La base se llama valhallafit (la crea el script scripts/valhallafit_mysql.sql).
    // =====================================================================
    private static final String URL = "jdbc:mysql://localhost:3306/valhallafit";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";

    private ConexionVF() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Prueba rápida: ejecuta esta clase para comprobar que la conexión se abre. */
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Conexión establecida con " + con.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("No fue posible conectarse a la base de datos: " + e.getMessage());
        }
    }
}
