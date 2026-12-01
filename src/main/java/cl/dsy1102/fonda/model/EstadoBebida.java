package cl.dsy1102.fonda.model;

/**
 * [C6] Estado de una bebida: lista cerrada con un orden definido.
 * Toda bebida se registra en el primer estado (EN_BODEGA).
 *
 *   EN_BODEGA  →  EN_BARRA  →  AGOTADA
 */
public enum EstadoBebida {

    EN_BODEGA("En bodega"),
    EN_BARRA("En barra"),
    AGOTADA("Agotada");

    private final String etiqueta;

    EstadoBebida(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** El estado con el que se registra toda bebida nueva. */
    public static EstadoBebida inicial() {
        return values()[0];
    }

    /** Indica si existe un estado posterior a este. */
    public boolean tieneSiguiente() {
        return ordinal() < values().length - 1;
    }

    /**
     * Devuelve el estado que sigue en el orden definido.
     *
     * @throws ValidacionException si ya es el último estado
     */
    public EstadoBebida siguiente() {
        if (!tieneSiguiente()) {
            throw new ValidacionException("estado",
                    "La bebida ya está en el último estado (" + etiqueta + ").");
        }
        return values()[ordinal() + 1];
    }

    /** Busca un estado por su nombre en la base de datos (por ejemplo "EN_BARRA"). */
    public static EstadoBebida desdeNombre(String nombre) {
        for (EstadoBebida estado : values()) {
            if (estado.name().equalsIgnoreCase(nombre)) {
                return estado;
            }
        }
        throw new ValidacionException("estado", "Estado desconocido: " + nombre);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
