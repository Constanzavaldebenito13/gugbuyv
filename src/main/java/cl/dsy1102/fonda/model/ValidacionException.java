package cl.dsy1102.fonda.model;

/**
 * Error de validación de un dato del modelo.
 *
 * [IE 1.5.1] Excepción específica del caso: el modelo la lanza cuando un dato
 * no cumple su regla y los controladores la capturan por su nombre (no con un
 * catch (Exception e) genérico) para mostrar al usuario qué debe corregir.
 *
 * Es no verificada (extiende RuntimeException) para que los setters y
 * constructores puedan lanzarla sin obligar a declarar throws en cada llamada.
 */
public class ValidacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String campo;

    public ValidacionException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    /** Nombre del dato que falló (por ejemplo "codigo" o "stock"). */
    public String getCampo() {
        return campo;
    }
}
