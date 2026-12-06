package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a proveedores en MySQL.
 */
public class ProveedorDaoMySQL implements ProveedorDao {

    private static final String SQL_LISTAR =
            "SELECT id, nombre, comuna FROM proveedor ORDER BY nombre";
    private static final String SQL_INSERTAR =
            "INSERT INTO proveedor (nombre, comuna) VALUES (?, ?)";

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

    /**
     * [RF1] Inserta el proveedor y lee el id que generó AUTO_INCREMENT.
     */
    @Override
    public void insertar(Proveedor proveedor) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getComuna());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new SQLException("Se esperaba 1 fila al insertar el proveedor y se afectaron " + filas + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base de datos no devolvió el id del proveedor.");
                }
                proveedor.setId(claves.getInt(1));
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe el proveedor " + proveedor.getNombre() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el proveedor " + proveedor.getNombre() + ".", e);
        }
    }
}
