package cl.duoc.quebradaverde.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {

    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USUARIO = "quebrada";

    private ConexionBD() { }

    
    // Abre la conexión a Oracle con la clave definida en QUEBRADA_CLAVE.
    public static Connection obtener() throws SQLException {
        String clave = System.getenv("QUEBRADA_CLAVE");
        if (clave == null || clave.isBlank()) {
            throw new SQLException("Configura QUEBRADA_CLAVE en el entorno de ejecución y reinicia la aplicación.");
        }
        return DriverManager.getConnection(URL, USUARIO, clave);
    }
}
