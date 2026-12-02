package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Proveedor;

import java.util.List;

/**
 * Contrato de acceso a los proveedores (entidad relacionada, C4).
 * La aplicación solo los consulta para llenar el ComboBox del formulario.
 */
public interface ProveedorDao {

    List<Proveedor> listar() throws PersistenciaException;
}
