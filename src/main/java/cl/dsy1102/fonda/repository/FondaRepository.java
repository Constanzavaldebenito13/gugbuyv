package cl.dsy1102.fonda.repository;

import cl.dsy1102.fonda.config.Variantes;
import cl.dsy1102.fonda.dao.BebidaDao;
import cl.dsy1102.fonda.dao.PersistenciaException;
import cl.dsy1102.fonda.dao.ProveedorDao;
import cl.dsy1102.fonda.model.Bebida;
import cl.dsy1102.fonda.model.BebidaAlcoholica;
import cl.dsy1102.fonda.model.ConsumoResponsable;
import cl.dsy1102.fonda.model.EstadoBebida;
import cl.dsy1102.fonda.model.Proveedor;
import cl.dsy1102.fonda.model.ValidacionException;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * [IE 2.7.1] Repository: centraliza las operaciones sobre la colección de
 * bebidas y aplica las reglas del negocio. Es la única clase con la que
 * conversan los controladores.
 *
 * Recibe los DAO por el constructor y los guarda con el tipo de la INTERFAZ
 * (BebidaDao, ProveedorDao): no sabe si detrás hay MySQL o una lista en
 * memoria [IE 3.4.1]. También recibe las variantes activas (R1 a R4).
 *
 * Regla de escritura: primero se validan las reglas, luego se guarda en el
 * DAO y, solo si eso funciona, se actualiza la colección en memoria. Así la
 * tabla nunca muestra algo que no quedó persistido.
 *
 * [IE 1.6.1] Colecciones tipadas, cada una elegida por lo que necesita:
 *   List<Bebida>                 orden de llegada, recorrido y eliminación
 *   Set<String>                  códigos registrados: búsqueda de duplicados
 *   Map<Integer, Proveedor>      proveedores por id, en orden de lectura
 *   Map<EstadoBebida, Integer>   conteo por estado (EnumMap)
 *   Map<Proveedor, Integer>      bebidas por proveedor (R2 y R4)
 */
public class FondaRepository {

    private final BebidaDao bebidaDao;
    private final ProveedorDao proveedorDao;
    private final Variantes variantes;

    private final List<Bebida> bebidas = new ArrayList<>();
    private final Set<String> codigosRegistrados = new HashSet<>();
    private final Map<Integer, Proveedor> proveedores = new LinkedHashMap<>();

    public FondaRepository(BebidaDao bebidaDao, ProveedorDao proveedorDao, Variantes variantes) {
        this.bebidaDao = bebidaDao;
        this.proveedorDao = proveedorDao;
        this.variantes = variantes;
    }

    /** Constructor del caso base, sin variantes. */
    public FondaRepository(BebidaDao bebidaDao, ProveedorDao proveedorDao) {
        this(bebidaDao, proveedorDao, Variantes.ninguna());
    }

    public Variantes getVariantes() {
        return variantes;
    }

    /** Carga bebidas y proveedores desde la fuente de datos. */
    public void cargar() throws PersistenciaException {
        bebidas.clear();
        codigosRegistrados.clear();
        proveedores.clear();

        for (Proveedor proveedor : proveedorDao.listar()) {
            proveedores.put(proveedor.getId(), proveedor);
        }
        for (Bebida bebida : bebidaDao.listar()) {
            bebidas.add(bebida);
            codigosRegistrados.add(bebida.getCodigo());
        }
        recalcularDescuentos();
    }

    // ---------------------------------------------------------------- consultas

    /** Copia de la colección: quien la recibe no puede alterar la original. */
    public List<Bebida> listar() {
        return new ArrayList<>(bebidas);
    }

    public List<Proveedor> listarProveedores() {
        return new ArrayList<>(proveedores.values());
    }

    public Set<String> codigosRegistrados() {
        return new HashSet<>(codigosRegistrados);
    }

    public boolean existeCodigo(String codigo) {
        return codigo != null && codigosRegistrados.contains(codigo.trim().toUpperCase());
    }

    /** [IE 1.2.1] Recorrido con for-each y condición de término. */
    public Bebida buscarPorCodigo(String codigo) {
        for (Bebida bebida : bebidas) {
            if (bebida.getCodigo().equalsIgnoreCase(codigo)) {
                return bebida;
            }
        }
        throw new ValidacionException("codigo", "No existe la bebida " + codigo + ".");
    }

    /** Cuántas bebidas abastece un proveedor (relación uno a muchos, C4). */
    public int contarBebidasDe(Proveedor proveedor) {
        int total = 0;
        for (Bebida bebida : bebidas) {
            if (bebida.getProveedor().equals(proveedor)) {
                total++;
            }
        }
        return total;
    }

    /** Cantidad de bebidas en cada estado, en el orden del enum. */
    public Map<EstadoBebida, Integer> contarPorEstado() {
        Map<EstadoBebida, Integer> conteo = new EnumMap<>(EstadoBebida.class);
        for (EstadoBebida estado : EstadoBebida.values()) {
            conteo.put(estado, 0);
        }
        for (Bebida bebida : bebidas) {
            conteo.merge(bebida.getEstado(), 1, Integer::sum);
        }
        return conteo;
    }

    /**
     * [IE 1.5.1] Polimorfismo sobre una colección de distintos subtipos: la
     * misma llamada calcularPrecioFinal() ejecuta la regla de cada clase.
     */
    public double valorizarInventario() {
        double total = 0;
        for (Bebida bebida : bebidas) {
            total += bebida.calcularPrecioFinal() * bebida.getStock();
        }
        return total;
    }

    /** [I4] Suma del valor calculado (precio final) de todas las bebidas. */
    public double sumarPrecios() {
        double total = 0;
        for (Bebida bebida : bebidas) {
            total += bebida.calcularPrecioFinal();
        }
        return total;
    }

    /** [R1] Indica si la bebida ya no admite edición ni eliminación. */
    public boolean estaBloqueada(Bebida bebida) {
        return variantes.r1AvanceEstado() && !bebida.getEstado().tieneSiguiente();
    }

    // ------------------------------------------------------------- escrituras

    /**
     * [RF1] Registra una bebida. Si su proveedor es nuevo, lo registra antes.
     */
    public void agregar(Bebida bebida) throws PersistenciaException {
        if (existeCodigo(bebida.getCodigo())) {
            throw new ValidacionException("codigo",
                    "Ya existe una bebida con el código " + bebida.getCodigo() + ".");
        }
        validarLimitePorProveedor(bebida.getProveedor(), null);   // R2
        validarCapacidadPorTipo(bebida);                          // R3

        Proveedor proveedor = bebida.getProveedor();
        if (proveedor.esNuevo()) {
            validarNombreProveedorLibre(proveedor);
            proveedorDao.insertar(proveedor);                     // la BD le asigna el id
            proveedores.put(proveedor.getId(), proveedor);
        }
        bebidaDao.insertar(bebida);
        bebidas.add(bebida);
        codigosRegistrados.add(bebida.getCodigo());
        recalcularDescuentos();                                   // R4
    }

    /**
     * Reemplaza la bebida que tiene el mismo código. El código no cambia
     * nunca (C5), por eso sirve para encontrar la bebida a reemplazar.
     */
    public void actualizar(Bebida bebidaEditada) throws PersistenciaException {
        Bebida actual = buscarPorCodigo(bebidaEditada.getCodigo());
        validarNoBloqueada(actual, "editar");                     // R1
        validarLimitePorProveedor(bebidaEditada.getProveedor(), actual);  // R2 si cambia el proveedor

        Proveedor proveedor = bebidaEditada.getProveedor();
        if (proveedor.esNuevo()) {
            validarNombreProveedorLibre(proveedor);
            proveedorDao.insertar(proveedor);
            proveedores.put(proveedor.getId(), proveedor);
        }
        bebidaDao.actualizar(bebidaEditada);
        bebidas.set(bebidas.indexOf(actual), bebidaEditada);
        recalcularDescuentos();
    }

    public void eliminar(String codigo) throws PersistenciaException {
        Bebida bebida = buscarPorCodigo(codigo);
        validarNoBloqueada(bebida, "eliminar");                   // R1
        bebidaDao.eliminar(codigo);
        bebidas.removeIf(b -> b.getCodigo().equals(codigo));
        codigosRegistrados.remove(codigo);
        recalcularDescuentos();
    }

    /**
     * [C6] Avanza al estado siguiente (nunca salta estados ni retrocede, R1).
     * Si la base falla, se restaura el estado anterior.
     */
    public void avanzarEstado(String codigo) throws PersistenciaException {
        Bebida bebida = buscarPorCodigo(codigo);
        EstadoBebida anterior = bebida.getEstado();
        bebida.avanzarEstado();
        try {
            bebidaDao.actualizar(bebida);
        } catch (PersistenciaException e) {
            bebida.setEstado(anterior);
            throw e;
        }
    }

    /**
     * Registra una venta y devuelve el total cobrado.
     *
     * [C3] El control de consumo se resuelve por la interfaz
     * ConsumoResponsable, no por la clase concreta.
     * [IE 1.2.1] switch sobre el estado + condiciones encadenadas.
     */
    public double vender(String codigo, int unidades) throws PersistenciaException {
        Bebida bebida = buscarPorCodigo(codigo);

        switch (bebida.getEstado()) {
            case EN_BODEGA:
                throw new ValidacionException("estado", bebida.getNombre()
                        + " sigue en bodega: llévala a barra antes de venderla.");
            case AGOTADA:
                throw new ValidacionException("estado", bebida.getNombre() + " está agotada.");
            default:
                break; // EN_BARRA: se puede vender
        }

        if (bebida instanceof ConsumoResponsable controlada) {
            if (controlada.tieneVentaRestringida()) {
                throw new ValidacionException("unidades",
                        "Venta rechazada: " + bebida.getNombre() + " tiene la venta restringida.");
            }
            if (controlada.superaLimite(unidades)) {
                throw new ValidacionException("unidades", "Venta rechazada: " + unidades
                        + " unidades superan el límite de " + ConsumoResponsable.LIMITE_UNIDADES_POR_CLIENTE
                        + " por cliente.");
            }
        }

        int stockAnterior = bebida.getStock();
        EstadoBebida estadoAnterior = bebida.getEstado();
        double total = bebida.calcularTotal(unidades);
        bebida.descontarStock(unidades);
        try {
            bebidaDao.actualizar(bebida);
        } catch (PersistenciaException e) {
            bebida.setStock(stockAnterior);
            bebida.setEstado(estadoAnterior);
            throw e;
        }
        return total;
    }

    // ------------------------------------------------------------- variantes

    /**
     * [R1] Avance de estado: una bebida en el último estado (Agotada) no se
     * puede editar ni eliminar.
     */
    private void validarNoBloqueada(Bebida bebida, String accion) {
        if (estaBloqueada(bebida)) {
            throw new ValidacionException("estado", "No se puede " + accion + " " + bebida.getNombre()
                    + ": está en el último estado (" + bebida.getEstado() + ").");
        }
    }

    /**
     * [R2] Límite por entidad relacionada: un proveedor puede tener como
     * máximo la cantidad de bebidas indicada en la ficha.
     *
     * @param bebidaActual la bebida que se edita (no se cuenta dos veces si
     *                     conserva el mismo proveedor), o null si es nueva
     */
    private void validarLimitePorProveedor(Proveedor proveedor, Bebida bebidaActual) {
        if (!variantes.r2LimitePorProveedor() || proveedor.esNuevo()) {
            return;
        }
        if (bebidaActual != null && bebidaActual.getProveedor().equals(proveedor)) {
            return; // edición sin cambio de proveedor: la cantidad no cambia
        }
        int maximo = variantes.r2MaximoPorProveedor();
        int actuales = contarBebidasDe(proveedor);
        if (actuales >= maximo) {
            throw new ValidacionException("proveedor", "Registro rechazado: " + proveedor.getNombre()
                    + " ya tiene " + actuales + " bebidas y el máximo por proveedor es " + maximo + ".");
        }
    }

    /**
     * [R3] Capacidad por tipo: cada tipo admite como máximo la cantidad
     * indicada en la ficha, sin contar las que están en el último estado.
     */
    private void validarCapacidadPorTipo(Bebida nueva) {
        if (!variantes.r3CapacidadPorTipo()) {
            return;
        }
        int capacidad = nueva instanceof BebidaAlcoholica
                ? variantes.r3CapacidadAlcoholica()
                : variantes.r3CapacidadSinAlcohol();
        int activas = 0;
        for (Bebida bebida : bebidas) {
            boolean mismoTipo = bebida.getClass() == nueva.getClass();
            if (mismoTipo && bebida.getEstado().tieneSiguiente()) {   // no está en el último estado
                activas++;
            }
        }
        if (activas >= capacidad) {
            throw new ValidacionException("tipo", "Registro rechazado: ya hay " + activas
                    + " bebidas de tipo " + nueva.getTipo() + " no agotadas y la capacidad es " + capacidad + ".");
        }
    }

    /**
     * [R4] Descuento por cantidad: si un proveedor tiene 3 o más bebidas,
     * el precio de cada una baja 10 %. Se llama después de cada operación
     * que cambia cuántas bebidas tiene cada proveedor.
     */
    private void recalcularDescuentos() {
        Map<Proveedor, Integer> bebidasPorProveedor = new HashMap<>();
        for (Bebida bebida : bebidas) {
            bebidasPorProveedor.merge(bebida.getProveedor(), 1, Integer::sum);
        }
        for (Bebida bebida : bebidas) {
            boolean aplica = variantes.r4DescuentoPorCantidad()
                    && bebidasPorProveedor.get(bebida.getProveedor()) >= Variantes.R4_MINIMO_BEBIDAS;
            bebida.setPorcentajeDescuento(aplica ? Variantes.R4_PORCENTAJE : 0);
        }
    }

    /** [RF1] Un proveedor nuevo no puede repetir el nombre de uno existente. */
    private void validarNombreProveedorLibre(Proveedor nuevo) {
        for (Proveedor existente : proveedores.values()) {
            if (existente.getNombre().equalsIgnoreCase(nuevo.getNombre())) {
                throw new ValidacionException("proveedor",
                        "Ya existe el proveedor " + existente.getNombre() + ": selecciónalo en la lista.");
            }
        }
    }
}
