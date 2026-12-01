package cl.dsy1102.fonda.model;

/**
 * [C1] Tipo de bebida con dos datos propios: azúcar por litro y si se sirve
 * con hielo.
 *
 * [C2] Regla de precio: $2.000 por cada 500 ml; si supera 80 g de azúcar por
 * litro tiene un recargo de 10 %, y servida con hielo suma $300 fijos.
 */
public class BebidaSinAlcohol extends Bebida {

    public static final int AZUCAR_MIN = 0;
    public static final int AZUCAR_MAX = 200;

    private static final double PRECIO_POR_500_ML = 2000;
    private static final double RECARGO_AZUCAR = 0.10;
    private static final int LIMITE_AZUCAR = 80;
    private static final double CARGO_HIELO = 300;

    private int azucarPorLitro;
    private boolean conHielo;

    /** Constructor para una bebida nueva (estado inicial). */
    public BebidaSinAlcohol(String codigo, String nombre, int volumenML, int stock, Proveedor proveedor,
                            int azucarPorLitro, boolean conHielo) {
        super(codigo, nombre, volumenML, stock, proveedor);
        setAzucarPorLitro(azucarPorLitro);
        setConHielo(conHielo);
    }

    /** Constructor completo, para reconstruir desde la base de datos. */
    public BebidaSinAlcohol(String codigo, String nombre, int volumenML, int stock, EstadoBebida estado,
                            Proveedor proveedor, int azucarPorLitro, boolean conHielo) {
        super(codigo, nombre, volumenML, stock, estado, proveedor);
        setAzucarPorLitro(azucarPorLitro);
        setConHielo(conHielo);
    }

    public int getAzucarPorLitro() {
        return azucarPorLitro;
    }

    public void setAzucarPorLitro(int azucarPorLitro) {
        if (azucarPorLitro < AZUCAR_MIN || azucarPorLitro > AZUCAR_MAX) {
            throw new ValidacionException("azucar",
                    "El azúcar debe estar entre " + AZUCAR_MIN + " y " + AZUCAR_MAX + " g/L.");
        }
        this.azucarPorLitro = azucarPorLitro;
    }

    public boolean isConHielo() {
        return conHielo;
    }

    public void setConHielo(boolean conHielo) {
        this.conHielo = conHielo;
    }

    // [IE 1.5.1] Misma firma que en Bebida, regla distinta a la de BebidaAlcoholica.
    @Override
    public double calcularPrecio() {
        double base = PRECIO_POR_500_ML * getVolumenML() / 500.0;
        if (azucarPorLitro > LIMITE_AZUCAR) {
            base = base * (1 + RECARGO_AZUCAR);
        }
        if (conHielo) {
            base = base + CARGO_HIELO;
        }
        return Math.round(base);
    }

    @Override
    public String getTipo() {
        return "Sin alcohol";
    }

    @Override
    public String obtenerDetalle() {
        return detalleComun()
                + "\nAzúcar: " + azucarPorLitro + " g/L"
                + (azucarPorLitro > LIMITE_AZUCAR ? " (recargo 10 %)" : "")
                + "\nCon hielo: " + (conHielo ? "Sí (+$300)" : "No")
                + "\nPrecio unitario: $" + String.format("%,.0f", calcularPrecio());
    }
}
