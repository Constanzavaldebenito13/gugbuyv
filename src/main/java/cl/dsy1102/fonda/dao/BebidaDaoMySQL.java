package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Bebida;
import cl.dsy1102.fonda.model.BebidaAlcoholica;
import cl.dsy1102.fonda.model.BebidaSinAlcohol;
import cl.dsy1102.fonda.model.EstadoBebida;
import cl.dsy1102.fonda.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/**
 * [IE 3.4.1] DAO concreto con conectividad a MySQL.
 *
 * - Implementa todos los métodos de la interfaz BebidaDao.
 * - Es la única clase que contiene SQL de bebidas: ni el controlador, ni el
 *   repositorio, ni el modelo saben que existe una base de datos.
 *
 * [IE 3.3.1] Todas las sentencias son PreparedStatement con parámetros "?":
 * los valores nunca se concatenan en el texto SQL. Las escrituras verifican
 * las filas afectadas que devuelve executeUpdate().
 *
 * La jerarquía se guarda en tres tablas (ver docs/modelo-datos.md):
 *   bebida               datos comunes + proveedor_id (FK)
 *   bebida_alcoholica    datos propios de BebidaAlcoholica
 *   bebida_sin_alcohol   datos propios de BebidaSinAlcohol
 */
public class BebidaDaoMySQL implements BebidaDao {

    private static final String TIPO_ALCOHOLICA = "ALCOHOLICA";
    private static final String TIPO_SIN_ALCOHOL = "SIN_ALCOHOL";

    private static final String SQL_LISTAR =
            "SELECT b.codigo, b.nombre, b.volumen_ml, b.stock, b.estado, b.tipo, "
            + "       p.id AS proveedor_id, p.nombre AS proveedor_nombre, p.comuna AS proveedor_comuna, "
            + "       a.grados_alcohol, a.certificada, a.venta_restringida, "
            + "       s.azucar_por_litro, s.con_hielo "
            + "FROM bebida b "
            + "JOIN proveedor p ON p.id = b.proveedor_id "
            + "LEFT JOIN bebida_alcoholica a ON a.codigo = b.codigo "
            + "LEFT JOIN bebida_sin_alcohol s ON s.codigo = b.codigo "
            + "ORDER BY b.codigo";

    private static final String SQL_INSERTAR_BEBIDA =
            "INSERT INTO bebida (codigo, nombre, volumen_ml, stock, estado, tipo, proveedor_id) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_ALCOHOLICA =
            "INSERT INTO bebida_alcoholica (codigo, grados_alcohol, certificada, venta_restringida) "
            + "VALUES (?, ?, ?, ?)";
    private static final String SQL_INSERTAR_SIN_ALCOHOL =
            "INSERT INTO bebida_sin_alcohol (codigo, azucar_por_litro, con_hielo) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_BEBIDA =
            "UPDATE bebida SET nombre = ?, volumen_ml = ?, stock = ?, estado = ?, proveedor_id = ? "
            + "WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_ALCOHOLICA =
            "UPDATE bebida_alcoholica SET grados_alcohol = ?, certificada = ?, venta_restringida = ? "
            + "WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_SIN_ALCOHOL =
            "UPDATE bebida_sin_alcohol SET azucar_por_litro = ?, con_hielo = ? WHERE codigo = ?";

    // Las filas de bebida_alcoholica / bebida_sin_alcohol se borran solas
    // por ON DELETE CASCADE.
    private static final String SQL_ELIMINAR = "DELETE FROM bebida WHERE codigo = ?";

    // ------------------------------------------------------------------ READ

    @Override
    public List<Bebida> listar() throws PersistenciaException {
        List<Bebida> bebidas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                bebidas.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer las bebidas desde la base de datos.", e);
        }
        return bebidas;
    }

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo,
     * eligiendo la subclase según la columna tipo.
     */
    private Bebida mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        int volumen = rs.getInt("volumen_ml");
        int stock = rs.getInt("stock");
        EstadoBebida estado = EstadoBebida.desdeNombre(rs.getString("estado"));
        Proveedor proveedor = new Proveedor(rs.getInt("proveedor_id"),
                rs.getString("proveedor_nombre"), rs.getString("proveedor_comuna"));

        String tipo = rs.getString("tipo");
        switch (tipo) {
            case TIPO_ALCOHOLICA:
                return new BebidaAlcoholica(codigo, nombre, volumen, stock, estado, proveedor,
                        rs.getDouble("grados_alcohol"), rs.getBoolean("certificada"),
                        rs.getBoolean("venta_restringida"));
            case TIPO_SIN_ALCOHOL:
                return new BebidaSinAlcohol(codigo, nombre, volumen, stock, estado, proveedor,
                        rs.getInt("azucar_por_litro"), rs.getBoolean("con_hielo"));
            default:
                throw new SQLException("Tipo de bebida desconocido en la base de datos: " + tipo);
        }
    }

    // ---------------------------------------------------------------- CREATE

    /**
     * Inserta en dos tablas dentro de una transacción: si falla la segunda
     * inserción, se deshace la primera (rollback) y no queda una bebida a medias.
     */
    @Override
    public void insertar(Bebida bebida) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_BEBIDA)) {
                ps.setString(1, bebida.getCodigo());
                ps.setString(2, bebida.getNombre());
                ps.setInt(3, bebida.getVolumenML());
                ps.setInt(4, bebida.getStock());
                ps.setString(5, bebida.getEstado().name());
                ps.setString(6, tipoDe(bebida));
                ps.setInt(7, bebida.getProveedor().getId());
                verificarUnaFila(ps.executeUpdate(), "insertar la bebida " + bebida.getCodigo());
            }
            insertarDatosPropios(conexion, bebida);

            conexion.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacer(conexion);
            throw new PersistenciaException("Ya existe una bebida con el código " + bebida.getCodigo()
                    + " o el proveedor no es válido.", e);
        } catch (SQLException e) {
            deshacer(conexion);
            throw new PersistenciaException("No se pudo registrar la bebida " + bebida.getCodigo() + ".", e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private void insertarDatosPropios(Connection conexion, Bebida bebida) throws SQLException {
        if (bebida instanceof BebidaAlcoholica alcoholica) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_ALCOHOLICA)) {
                ps.setString(1, alcoholica.getCodigo());
                ps.setDouble(2, alcoholica.getGradosAlcohol());
                ps.setBoolean(3, alcoholica.isCertificada());
                ps.setBoolean(4, alcoholica.tieneVentaRestringida());
                verificarUnaFila(ps.executeUpdate(), "insertar los datos de alcohólica");
            }
        } else if (bebida instanceof BebidaSinAlcohol sinAlcohol) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_SIN_ALCOHOL)) {
                ps.setString(1, sinAlcohol.getCodigo());
                ps.setInt(2, sinAlcohol.getAzucarPorLitro());
                ps.setBoolean(3, sinAlcohol.isConHielo());
                verificarUnaFila(ps.executeUpdate(), "insertar los datos de sin alcohol");
            }
        }
    }

    // ---------------------------------------------------------------- UPDATE

    @Override
    public void actualizar(Bebida bebida) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_BEBIDA)) {
                ps.setString(1, bebida.getNombre());
                ps.setInt(2, bebida.getVolumenML());
                ps.setInt(3, bebida.getStock());
                ps.setString(4, bebida.getEstado().name());
                ps.setInt(5, bebida.getProveedor().getId());
                ps.setString(6, bebida.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar la bebida " + bebida.getCodigo());
            }
            actualizarDatosPropios(conexion, bebida);

            conexion.commit();
        } catch (SQLException e) {
            deshacer(conexion);
            throw new PersistenciaException("No se pudo actualizar la bebida " + bebida.getCodigo() + ".", e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private void actualizarDatosPropios(Connection conexion, Bebida bebida) throws SQLException {
        if (bebida instanceof BebidaAlcoholica alcoholica) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_ALCOHOLICA)) {
                ps.setDouble(1, alcoholica.getGradosAlcohol());
                ps.setBoolean(2, alcoholica.isCertificada());
                ps.setBoolean(3, alcoholica.tieneVentaRestringida());
                ps.setString(4, alcoholica.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos de alcohólica");
            }
        } else if (bebida instanceof BebidaSinAlcohol sinAlcohol) {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_SIN_ALCOHOL)) {
                ps.setInt(1, sinAlcohol.getAzucarPorLitro());
                ps.setBoolean(2, sinAlcohol.isConHielo());
                ps.setString(3, sinAlcohol.getCodigo());
                verificarUnaFila(ps.executeUpdate(), "actualizar los datos de sin alcohol");
            }
        }
    }

    // ---------------------------------------------------------------- DELETE

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            verificarUnaFila(ps.executeUpdate(), "eliminar la bebida " + codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la bebida " + codigo + ".", e);
        }
    }

    // ------------------------------------------------------------- auxiliares

    private String tipoDe(Bebida bebida) {
        return bebida instanceof BebidaAlcoholica ? TIPO_ALCOHOLICA : TIPO_SIN_ALCOHOL;
    }

    /** Una escritura sobre una bebida debe afectar exactamente una fila. */
    private void verificarUnaFila(int filasAfectadas, String operacion) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("Se esperaba 1 fila al " + operacion + " y se afectaron " + filasAfectadas + ".");
        }
    }

    private void deshacer(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
            }
        }
    }
}
