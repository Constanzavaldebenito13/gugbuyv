package cl.dsy1102.fonda.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * [IE 3.2.2] Clase dedicada a la conexión con la base de datos.
 *
 * - Centraliza los parámetros como constantes: es el único lugar del
 *   proyecto donde aparecen la URL, el usuario y la clave.
 * - Expone un método para obtener la conexión y otro para cerrarla.
 * - Los DAO liberan los recursos con try-with-resources o con este
 *   método cerrar() en un bloque finally.
 *
 * Ajusta USUARIO y CLAVE a tu instalación (el script sql/01_mysql.sql crea
 * el usuario fonda_app con la clave de abajo).
 */
public final class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/fonda_san_belarmino?useSSL=false&serverTimezone=America/Santiago";
    private static final String USUARIO = "fonda_app";
    private static final String CLAVE = "Fonda.2026";

    private ConexionBD() {
        // Clase de utilidad: no se instancia.
    }

    /** Abre una conexión nueva. Quien la pide es responsable de cerrarla. */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra la conexión sin propagar errores (se usa en bloques finally). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Comprueba si la base de datos responde. AppFX lo usa al iniciar para
     * decidir qué implementación de DAO entregar al repositorio.
     */
    public static boolean probarConexion() {
        try (Connection conexion = obtenerConexion()) {
            return conexion.isValid(2);
        } catch (SQLException e) {
            System.err.println("Sin conexión a MySQL: " + e.getMessage());
            return false;
        }
    }
}
