package conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/rutalimpia";
    private static final String USUARIO = "alumno_java_rutalimpia";
    private static final String CLAVE = "duoc2026";

    private ConexionBD() {
    }

    //abrir la conexion
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    //cerrar conexion
    public static void cerrarConexion(Connection conexion) throws SQLException {
        if (conexion != null) {
            conexion.close();
        }

    }
}
