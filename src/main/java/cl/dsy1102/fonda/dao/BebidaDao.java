package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Bebida;

import java.util.List;

/**
 * [IE 2.7.1] Contrato de acceso a datos de las bebidas.
 *
 * El repositorio solo conoce esta interfaz. Hay dos implementaciones:
 *   - BebidaDaoMemoria: datos en una lista (sin base de datos).
 *   - BebidaDaoMySQL:   datos en MySQL con JDBC [IE 3.4.1].
 * Cambiar una por otra no obliga a tocar el repositorio ni los controladores.
 */
public interface BebidaDao {

    List<Bebida> listar() throws PersistenciaException;

    void insertar(Bebida bebida) throws PersistenciaException;

    void actualizar(Bebida bebida) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
