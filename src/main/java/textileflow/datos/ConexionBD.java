package textileflow.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private ConexionBD() {
    }

    public static Connection abrir() throws SQLException {
        String url = System.getenv().getOrDefault(
            "DB_URL", "jdbc:mysql://localhost:3306/textileflow_erp"
        );
        String usuario = System.getenv("DB_USUARIO");
        String clave = System.getenv("DB_CLAVE");

        if (usuario == null || usuario.isBlank() || clave == null) {
            throw new SQLException("Configura DB_USUARIO y DB_CLAVE antes de conectar.");
        }

        return DriverManager.getConnection(url, usuario, clave);
    }
}