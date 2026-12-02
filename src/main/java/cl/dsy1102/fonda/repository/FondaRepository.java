package cl.dsy1102.fonda.repository;

import cl.dsy1102.fonda.dao.BebidaDao;
import cl.dsy1102.fonda.dao.PersistenciaException;
import cl.dsy1102.fonda.dao.ProveedorDao;
import cl.dsy1102.fonda.model.Bebida;
import cl.dsy1102.fonda.model.ConsumoResponsable;
import cl.dsy1102.fonda.model.EstadoBebida;
import cl.dsy1102.fonda.model.Proveedor;
import cl.dsy1102.fonda.model.ValidacionException;

import java.util.ArrayList;
import java.util.EnumMap;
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
 * memoria [IE 3.4.1].
 *
 * Regla de escritura: primero se guarda en el DAO y, solo si eso funciona,
 * se actualiza la colección en memoria. Así la tabla nunca muestra algo que
 * no quedó persistido.
 *
 * [IE 1.6.1] Colecciones tipadas, cada una elegida por lo que necesita:
 *   List<Bebida>                 orden de llegada, recorrido y eliminación
 *   Set<String>                  códigos registrados: búsqueda de duplicados
 *   Map<Integer, Proveedor>      proveedores por id, en orden de lectura
 *   Map<EstadoBebida, Integer>   conteo por estado (EnumMap)
 */
public class FondaRepository {

    private final BebidaDao bebidaDao;
    private final ProveedorDao proveedorDao;

    private final List<Bebida> bebidas = new ArrayList<>();
    private final Set<String> codigosRegistrados = new HashSet<>();
    private final Map<Integer, Proveedor> proveedores = new LinkedHashMap<>();

    public FondaRepository(BebidaDao bebidaDao, ProveedorDao proveedorDao) {
        this.bebidaDao = bebidaDao;
        this.proveedorDao = proveedorDao;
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
     * misma llamada calcularPrecio() ejecuta la regla de cada clase.
     */
    public double valorizarInventario() {
        double total = 0;
        for (Bebida bebida : bebidas) {
            total += bebida.calcularPrecio() * bebida.getStock();
        }
        return total;
    }

    // ------------------------------------------------------------- escrituras

    public void agregar(Bebida bebida) throws PersistenciaException {
        if (existeCodigo(bebida.getCodigo())) {
            throw new ValidacionException("codigo",
                    "Ya existe una bebida con el código " + bebida.getCodigo() + ".");
        }
        bebidaDao.insertar(bebida);
        bebidas.add(bebida);
        codigosRegistrados.add(bebida.getCodigo());
    }

    /**
     * Reemplaza la bebida que tiene el mismo código. El código no cambia
     * nunca (C5), por eso sirve para encontrar la bebida a reemplazar.
     */
    public void actualizar(Bebida bebidaEditada) throws PersistenciaException {
        Bebida actual = buscarPorCodigo(bebidaEditada.getCodigo());
        bebidaDao.actualizar(bebidaEditada);
        bebidas.set(bebidas.indexOf(actual), bebidaEditada);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        buscarPorCodigo(codigo); // valida que exista
        bebidaDao.eliminar(codigo);
        bebidas.removeIf(b -> b.getCodigo().equals(codigo));
        codigosRegistrados.remove(codigo);
    }

    /** [C6] Avanza el estado; si la base falla, se restaura el anterior. */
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
}
