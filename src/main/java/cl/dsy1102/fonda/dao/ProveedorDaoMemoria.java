package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Proveedor;

import java.util.ArrayList;
import java.util.List;

/**
 * Proveedores en memoria: los mismos tres que carga el script SQL.
 */
public class ProveedorDaoMemoria implements ProveedorDao {

    public static final Proveedor VINA_LOS_AROMOS = new Proveedor(1, "Viña Los Aromos", "Pirque");
    public static final Proveedor CHICHERIA_EL_HUASO = new Proveedor(2, "Chichería El Huaso", "Curacaví");
    public static final Proveedor DULCES_DONA_ROSA = new Proveedor(3, "Dulces Doña Rosa", "Lampa");

    private final List<Proveedor> datos =
            new ArrayList<>(List.of(VINA_LOS_AROMOS, CHICHERIA_EL_HUASO, DULCES_DONA_ROSA));

    @Override
    public List<Proveedor> listar() {
        return new ArrayList<>(datos);
    }

    @Override
    public void insertar(Proveedor proveedor) throws PersistenciaException {
        int mayorId = 0;
        for (Proveedor existente : datos) {
            if (existente.getNombre().equalsIgnoreCase(proveedor.getNombre())) {
                throw new PersistenciaException("Ya existe el proveedor " + proveedor.getNombre() + ".");
            }
            mayorId = Math.max(mayorId, existente.getId());
        }
        proveedor.setId(mayorId + 1);
        datos.add(proveedor);
    }
}
