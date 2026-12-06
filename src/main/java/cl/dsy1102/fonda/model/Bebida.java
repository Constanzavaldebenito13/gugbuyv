package cl.dsy1102.fonda.model;

/**
 * [C1] Elemento principal del caso. Toda bebida comparte código, nombre,
 * volumen, stock, estado y proveedor; el precio y la ficha de detalle dependen
 * del tipo concreto, por eso se declaran abstractos.
 *
 * [IE 1.1.1] Clase con tipificación estática en todos sus atributos y métodos.
 * [IE 1.3.1] Atributos privados, constructores parametrizados, getters y
 *            setters con validación, y referencia a Proveedor (colaboración).
 */
public abstract class Bebida {

    // [C5] Formato del identificador: FSB- y cuatro dígitos. Ej.: FSB-0001
    public static final String FORMATO_CODIGO = "FSB-\\d{4}";
    public static final String EJEMPLO_CODIGO = "FSB-0001";

    // [C7] Rangos de los datos numéricos, públicos para que el formulario
    // los use en sus mensajes sin repetir los números.
    public static final int VOLUMEN_MIN = 100;
    public static final int VOLUMEN_MAX = 3000;
    public static final int STOCK_MIN = 0;
    public static final int STOCK_MAX = 999;
    public static final int LARGO_MAXIMO_NOMBRE = 40;

    private final String codigo;      // no tiene setter: no se modifica (C5)
    private String nombre;
    private int volumenML;
    private int stock;
    private EstadoBebida estado;
    private Proveedor proveedor;      // colaboración entre objetos (C4)

    // [R4] Lo marca el repositorio cuando el proveedor tiene 3 o más bebidas.
    // No se guarda en la BD: depende de cuántas bebidas tiene el proveedor
    // y se recalcula después de cada operación.
    private double porcentajeDescuento;

    /**
     * Constructor para una bebida nueva: siempre parte en el estado inicial.
     */
    public Bebida(String codigo, String nombre, int volumenML, int stock, Proveedor proveedor) {
        this(codigo, nombre, volumenML, stock, EstadoBebida.inicial(), proveedor);
    }

    /**
     * Constructor completo, sobrecargado [IE 1.2.1]: lo usa el DAO al
     * reconstruir una bebida que ya existe con otro estado.
     */
    public Bebida(String codigo, String nombre, int volumenML, int stock,
                  EstadoBebida estado, Proveedor proveedor) {
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setVolumenML(volumenML);
        setStock(stock);
        setEstado(estado);
        setProveedor(proveedor);
    }

    // ------------------------------------------------------------------ código

    /**
     * Verifica el formato del código. Es estático porque se usa también en el
     * formulario, antes de crear el objeto.
     */
    public static boolean esCodigoValido(String codigo) {
        return codigo != null && codigo.trim().toUpperCase().matches(FORMATO_CODIGO);
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("codigo", "El código es obligatorio.");
        }
        if (!esCodigoValido(codigo)) {
            throw new ValidacionException("codigo",
                    "El código debe tener el formato " + EJEMPLO_CODIGO + " (FSB- y cuatro dígitos).");
        }
        return codigo.trim().toUpperCase();
    }

    public String getCodigo() {
        return codigo;
    }

    // ------------------------------------------------------- getters y setters

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("nombre", "El nombre es obligatorio.");
        }
        if (nombre.trim().length() > LARGO_MAXIMO_NOMBRE) {
            throw new ValidacionException("nombre",
                    "El nombre admite hasta " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public int getVolumenML() {
        return volumenML;
    }

    public void setVolumenML(int volumenML) {
        if (volumenML < VOLUMEN_MIN || volumenML > VOLUMEN_MAX) {
            throw new ValidacionException("volumen",
                    "El volumen debe estar entre " + VOLUMEN_MIN + " y " + VOLUMEN_MAX + " ml.");
        }
        this.volumenML = volumenML;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < STOCK_MIN || stock > STOCK_MAX) {
            throw new ValidacionException("stock",
                    "El stock debe estar entre " + STOCK_MIN + " y " + STOCK_MAX + " unidades.");
        }
        this.stock = stock;
    }

    public EstadoBebida getEstado() {
        return estado;
    }

    public void setEstado(EstadoBebida estado) {
        if (estado == null) {
            throw new ValidacionException("estado", "El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    /** [R4] Lo usa FondaRepository al recalcular los descuentos por cantidad. */
    public void setPorcentajeDescuento(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new ValidacionException("descuento", "El descuento debe estar entre 0 y 50 %.");
        }
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new ValidacionException("proveedor", "Debe seleccionar un proveedor.");
        }
        this.proveedor = proveedor;
    }

    // ------------------------------------------------------ reglas del negocio

    /**
     * [C6] Avanza la bebida al estado siguiente: bodega → barra → agotada.
     * [IE 1.2.1] Estructura condicional sobre el estado actual.
     */
    public void avanzarEstado() {
        if (estado == EstadoBebida.EN_BODEGA && stock == 0) {
            throw new ValidacionException("estado",
                    "No se puede llevar a barra una bebida sin stock.");
        }
        estado = estado.siguiente();
    }

    /**
     * Descuenta unidades vendidas. Si el stock llega a cero, la bebida pasa
     * a AGOTADA automáticamente.
     */
    public void descontarStock(int unidades) {
        if (unidades <= 0) {
            throw new ValidacionException("unidades", "Las unidades deben ser mayores que cero.");
        }
        if (unidades > stock) {
            throw new ValidacionException("unidades",
                    "Stock insuficiente: quedan " + stock + " unidades de " + nombre + ".");
        }
        stock -= unidades;
        if (stock == 0) {
            estado = EstadoBebida.AGOTADA;
        }
    }

    /**
     * [IE 1.2.1] Sobrecarga de métodos: mismo nombre, distinta lista de
     * parámetros. Esta versión calcula el total sin descuento...
     */
    public double calcularTotal(int unidades) {
        return calcularTotal(unidades, 0);
    }

    /**
     * ...y esta aplica un porcentaje de descuento (0 a 50).
     */
    public double calcularTotal(int unidades, double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new ValidacionException("descuento", "El descuento debe estar entre 0 y 50 %.");
        }
        double bruto = calcularPrecioFinal() * unidades;
        return Math.round(bruto * (1 - porcentajeDescuento / 100.0));
    }

    // ------------------------------------------------ métodos polimórficos (C2)

    /** [C2] Cada tipo calcula su precio con su propia regla. */
    public abstract double calcularPrecio();

    /**
     * Valor calculado que muestra la aplicación: el precio de la regla del
     * tipo (polimórfico) menos el descuento por cantidad, si corresponde (R4).
     */
    public double calcularPrecioFinal() {
        double precio = calcularPrecio();
        if (porcentajeDescuento > 0) {
            precio = Math.round(precio * (1 - porcentajeDescuento / 100.0));
        }
        return precio;
    }

    /** Nombre del tipo para mostrarlo en la tabla. */
    public abstract String getTipo();

    /** Ficha completa de la bebida; cada tipo agrega sus datos propios. */
    public abstract String obtenerDetalle();

    /** Datos comunes de la ficha, reutilizados por las subclases. */
    protected String detalleComun() {
        return "Código: " + codigo
                + "\nNombre: " + nombre
                + "\nTipo: " + getTipo()
                + "\nVolumen: " + volumenML + " ml"
                + "\nStock: " + stock + " unidades"
                + "\nEstado: " + estado
                + "\nProveedor: " + proveedor;
    }

    /** Desglose del precio, reutilizado al final de cada ficha. */
    protected String detallePrecio() {
        String texto = "\nPrecio según tipo: $" + String.format("%,.0f", calcularPrecio());
        if (porcentajeDescuento > 0) {
            texto += "\nDescuento por cantidad: -" + String.format("%.0f", porcentajeDescuento) + " %"
                    + " (proveedor con 3 o más bebidas)";
        }
        return texto + "\nPrecio final: $" + String.format("%,.0f", calcularPrecioFinal());
    }

    @Override
    public String toString() {
        return codigo + " · " + nombre;
    }
}
