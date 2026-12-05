package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lectura de proveedores desde MySQL.
 */
public class ProveedorDaoMySQL implements ProveedorDao {

    private static final String SQL_LISTAR =
            "SELECT id, nombre, comuna FROM proveedor ORDER BY nombre";

    @Override
    public List<Proveedor> listar() throws PersistenciaException {
        List<Proveedor> proveedores = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                proveedores.add(new Proveedor(rs.getInt("id"), rs.getString("nombre"), rs.getString("comuna")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los proveedores.", e);
        }
        return proveedores;
    }
}
