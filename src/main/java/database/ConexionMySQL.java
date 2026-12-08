package database;

import exception.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMySQL {
    private static final String URL = "jdbc:mysql://localhost:3306/sellocraft";
    private static final String USUARIO = "sellocraft_user";
    private static final String CONTRASENA = "sellocraft123";

    private ConexionMySQL() {
    }

    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar a la base de datos MySQL. Verifica que el servidor esté encendido y las credenciales sean correctas.",
                    e
            );
        }
    }
    // para cumplir agregue el metodo cerrar, pero los DAO cierran la
    // conexión automáticamente con try-with-resources.
    public static void cerrar(Connection conexion) throws SQLException {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                throw new SQLException ("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
