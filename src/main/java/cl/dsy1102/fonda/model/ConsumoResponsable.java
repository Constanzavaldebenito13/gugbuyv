package cl.dsy1102.fonda.model;

/**
 * [C3] Comportamiento común expresado como contrato: los productos sujetos a
 * control de consumo responsable.
 *
 * Hoy solo lo implementa BebidaAlcoholica, pero el repositorio pregunta por
 * la interfaz (instanceof ConsumoResponsable) y no por la clase concreta:
 * si mañana la fonda agrega "Bebida energética" con límite de venta, basta
 * con que implemente esta interfaz.
 */
public interface ConsumoResponsable {

    int LIMITE_UNIDADES_POR_CLIENTE = 3;

    boolean tieneVentaRestringida();

    void setVentaRestringida(boolean ventaRestringida);

    /** Indica si las unidades pedidas superan el límite por cliente. */
    default boolean superaLimite(int unidades) {
        return unidades > LIMITE_UNIDADES_POR_CLIENTE;
    }
}
