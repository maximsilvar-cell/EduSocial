package cl.duoc.equipo10.edusocial.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/xe";
    private static final String USUARIO = "EXAMENTRANS";
    private static final String CLAVE = "EXAMENTRANS";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
