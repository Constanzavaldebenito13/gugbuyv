package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Proveedor;

import java.util.List;

/**
 * Contrato de acceso a los proveedores (entidad relacionada, C4).
 */
public interface ProveedorDao {

    List<Proveedor> listar() throws PersistenciaException;

    /**
     * [RF1] Guarda un proveedor nuevo y le asigna el id generado.
     */
    void insertar(Proveedor proveedor) throws PersistenciaException;
}
