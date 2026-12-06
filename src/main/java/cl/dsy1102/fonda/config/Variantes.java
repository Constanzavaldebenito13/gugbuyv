package cl.dsy1102.fonda.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Variantes de la EFT activas en esta ejecución, leídas desde
 * src/main/resources/cl/dsy1102/fonda/variantes.properties.
 *
 * En un proyecto real la pareja programa solo SU regla y SU requisito de
 * interfaz, sin este archivo. Aquí existe para poder mostrar las ocho
 * variantes en un mismo proyecto y activarlas o desactivarlas.
 *
 *   R1 Avance de estado            I1 Tema acorde al contexto
 *   R2 Límite por proveedor        I2 Estado visible en la tabla
 *   R3 Capacidad por tipo          I3 Filtro por tipo
 *   R4 Descuento por cantidad      I4 Indicadores permanentes
 */
public final class Variantes {

    private static final String ARCHIVO = "/cl/dsy1102/fonda/variantes.properties";

    /** R4: cantidad de bebidas del proveedor desde la que aplica el descuento. */
    public static final int R4_MINIMO_BEBIDAS = 3;
    /** R4: porcentaje de descuento. */
    public static final double R4_PORCENTAJE = 10;

    private final boolean r1;
    private final boolean r2;
    private final int r2MaximoPorProveedor;
    private final boolean r3;
    private final int r3CapacidadAlcoholica;
    private final int r3CapacidadSinAlcohol;
    private final boolean r4;
    private final boolean i1;
    private final boolean i2;
    private final boolean i3;
    private final boolean i4;

    public Variantes(boolean r1, boolean r2, int r2MaximoPorProveedor, boolean r3,
                     int r3CapacidadAlcoholica, int r3CapacidadSinAlcohol, boolean r4,
                     boolean i1, boolean i2, boolean i3, boolean i4) {
        this.r1 = r1;
        this.r2 = r2;
        this.r2MaximoPorProveedor = r2MaximoPorProveedor;
        this.r3 = r3;
        this.r3CapacidadAlcoholica = r3CapacidadAlcoholica;
        this.r3CapacidadSinAlcohol = r3CapacidadSinAlcohol;
        this.r4 = r4;
        this.i1 = i1;
        this.i2 = i2;
        this.i3 = i3;
        this.i4 = i4;
    }

    /** Sin ninguna variante: el caso base. */
    public static Variantes ninguna() {
        return new Variantes(false, false, 0, false, 0, 0, false, false, false, false, false);
    }

    /** Lee el archivo de configuración; si no existe, no activa ninguna variante. */
    public static Variantes cargar() {
        Properties p = new Properties();
        try (InputStream entrada = Variantes.class.getResourceAsStream(ARCHIVO)) {
            if (entrada == null) {
                System.err.println("No se encontró " + ARCHIVO + ": se usa el caso base sin variantes.");
                return ninguna();
            }
            p.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("No se pudo leer " + ARCHIVO + ": " + e.getMessage());
            return ninguna();
        }
        return new Variantes(
                activa(p, "R1"), activa(p, "R2"), entero(p, "R2.maximoPorProveedor", 3),
                activa(p, "R3"), entero(p, "R3.capacidad.alcoholica", 4), entero(p, "R3.capacidad.sinAlcohol", 4),
                activa(p, "R4"),
                activa(p, "I1"), activa(p, "I2"), activa(p, "I3"), activa(p, "I4"));
    }

    private static boolean activa(Properties p, String codigo) {
        return Boolean.parseBoolean(p.getProperty(codigo + ".activa", "false").trim());
    }

    private static int entero(Properties p, String clave, int porDefecto) {
        try {
            return Integer.parseInt(p.getProperty(clave, String.valueOf(porDefecto)).trim());
        } catch (NumberFormatException e) {
            System.err.println("Valor inválido para " + clave + ": se usa " + porDefecto + ".");
            return porDefecto;
        }
    }

    public boolean r1AvanceEstado() { return r1; }
    public boolean r2LimitePorProveedor() { return r2; }
    public int r2MaximoPorProveedor() { return r2MaximoPorProveedor; }
    public boolean r3CapacidadPorTipo() { return r3; }
    public int r3CapacidadAlcoholica() { return r3CapacidadAlcoholica; }
    public int r3CapacidadSinAlcohol() { return r3CapacidadSinAlcohol; }
    public boolean r4DescuentoPorCantidad() { return r4; }
    public boolean i1Tema() { return i1; }
    public boolean i2EstadoEnTabla() { return i2; }
    public boolean i3FiltroPorTipo() { return i3; }
    public boolean i4Indicadores() { return i4; }

    /** Texto para la barra superior, por ejemplo "R1 R2 R3 R4 · I1 I2 I3 I4". */
    public String resumen() {
        StringBuilder sb = new StringBuilder();
        if (r1) sb.append("R1 ");
        if (r2) sb.append("R2 ");
        if (r3) sb.append("R3 ");
        if (r4) sb.append("R4 ");
        sb.append("· ");
        if (i1) sb.append("I1 ");
        if (i2) sb.append("I2 ");
        if (i3) sb.append("I3 ");
        if (i4) sb.append("I4 ");
        String texto = sb.toString().trim();
        return texto.equals("·") ? "ninguna" : texto;
    }
}
