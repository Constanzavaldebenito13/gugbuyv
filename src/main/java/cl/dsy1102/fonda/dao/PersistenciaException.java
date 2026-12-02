package cl.dsy1102.fonda.dao;

/**
 * Error al leer o escribir los datos.
 *
 * [IE 1.5.1] Excepción específica de la capa de persistencia. Es verificada
 * (extiende Exception): quien llama a un DAO está obligado a decidir qué hacer
 * si la base de datos falla. Envuelve la SQLException original como causa,
 * para que el controlador no dependa de clases de JDBC.
 */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
