package cl.dsy1102.fonda.model;

/**
 * [C1] Tipo de bebida con dos datos propios: grados de alcohol y si está
 * certificada. [C3] Implementa el contrato ConsumoResponsable.
 *
 * [C2] Regla de precio: $3.500 por cada 500 ml; las no certificadas tienen
 * un recargo de 20 %.
 */
public class BebidaAlcoholica extends Bebida implements ConsumoResponsable {

    public static final double GRADOS_MIN = 0.5;
    public static final double GRADOS_MAX = 45;

    private static final double PRECIO_POR_500_ML = 3500;
    private static final double RECARGO_SIN_CERTIFICAR = 0.20;

    private double gradosAlcohol;
    private boolean certificada;
    private boolean ventaRestringida;

    /** Constructor para una bebida nueva (estado inicial). */
    public BebidaAlcoholica(String codigo, String nombre, int volumenML, int stock, Proveedor proveedor,
                            double gradosAlcohol, boolean certificada) {
        super(codigo, nombre, volumenML, stock, proveedor);
        setGradosAlcohol(gradosAlcohol);
        setCertificada(certificada);
    }

    /** Constructor completo, para reconstruir desde la base de datos. */
    public BebidaAlcoholica(String codigo, String nombre, int volumenML, int stock, EstadoBebida estado,
                            Proveedor proveedor, double gradosAlcohol, boolean certificada,
                            boolean ventaRestringida) {
        super(codigo, nombre, volumenML, stock, estado, proveedor);
        setGradosAlcohol(gradosAlcohol);
        setCertificada(certificada);
        setVentaRestringida(ventaRestringida);
    }

    public double getGradosAlcohol() {
        return gradosAlcohol;
    }

    public void setGradosAlcohol(double gradosAlcohol) {
        if (gradosAlcohol < GRADOS_MIN || gradosAlcohol > GRADOS_MAX) {
            throw new ValidacionException("grados",
                    "Los grados de alcohol deben estar entre " + GRADOS_MIN + " y " + GRADOS_MAX + ".");
        }
        this.gradosAlcohol = gradosAlcohol;
    }

    public boolean isCertificada() {
        return certificada;
    }

    public void setCertificada(boolean certificada) {
        this.certificada = certificada;
    }

    // [IE 1.5.1] Redefinición con comportamiento diferenciado observable:
    // el mismo mensaje calcularPrecio() da resultados distintos según el tipo.
    @Override
    public double calcularPrecio() {
        double base = PRECIO_POR_500_ML * getVolumenML() / 500.0;
        if (!certificada) {
            base = base * (1 + RECARGO_SIN_CERTIFICAR);
        }
        return Math.round(base);
    }

    @Override
    public String getTipo() {
        return "Alcohólica";
    }

    @Override
    public String obtenerDetalle() {
        return detalleComun()
                + "\nGrados: " + gradosAlcohol + "°"
                + "\nCertificada: " + (certificada ? "Sí" : "No (recargo 20 %)")
                + "\nVenta restringida: " + (ventaRestringida ? "Sí" : "No")
                + "\nLímite por cliente: " + LIMITE_UNIDADES_POR_CLIENTE + " unidades"
                + "\nPrecio unitario: $" + String.format("%,.0f", calcularPrecio());
    }

    // ------------------------------------------------ ConsumoResponsable (C3)

    @Override
    public boolean tieneVentaRestringida() {
        return ventaRestringida;
    }

    @Override
    public void setVentaRestringida(boolean ventaRestringida) {
        this.ventaRestringida = ventaRestringida;
    }
}
