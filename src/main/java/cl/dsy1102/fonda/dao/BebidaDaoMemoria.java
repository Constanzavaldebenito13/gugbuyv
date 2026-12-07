package cl.dsy1102.fonda.dao;

import cl.dsy1102.fonda.model.Bebida;
import cl.dsy1102.fonda.model.BebidaAlcoholica;
import cl.dsy1102.fonda.model.BebidaSinAlcohol;
import cl.dsy1102.fonda.model.EstadoBebida;

import java.util.ArrayList;
import java.util.List;

import static cl.dsy1102.fonda.dao.ProveedorDaoMemoria.CHICHERIA_EL_HUASO;
import static cl.dsy1102.fonda.dao.ProveedorDaoMemoria.DULCES_DONA_ROSA;
import static cl.dsy1102.fonda.dao.ProveedorDaoMemoria.VINA_LOS_AROMOS;

/**
 * [IE 2.7.1] Implementación del DAO en memoria. Cumple el mismo contrato que
 * BebidaDaoMySQL; la aplicación la usa cuando no hay conexión a la base de
 * datos, así se puede probar la interfaz sin MySQL.
 *
 * Los datos se pierden al cerrar la aplicación.
 */
public class BebidaDaoMemoria implements BebidaDao {

    //holaa
    private final List<Bebida> datos = new ArrayList<>();

    public BebidaDaoMemoria() {
        datos.add(new BebidaAlcoholica("FSB-0001", "Chicha de Curacaví", 1000, 40, EstadoBebida.EN_BARRA,
                CHICHERIA_EL_HUASO, 12.0, false, true));
        datos.add(new BebidaAlcoholica("FSB-0002", "Pisco Sour", 500, 25, EstadoBebida.EN_BARRA,
                VINA_LOS_AROMOS, 18.0, true, false));
        datos.add(new BebidaAlcoholica("FSB-0003", "Terremoto", 500, 30, EstadoBebida.EN_BODEGA,
                VINA_LOS_AROMOS, 9.5, true, false));
        datos.add(new BebidaSinAlcohol("FSB-0004", "Mote con Huesillo", 400, 50, EstadoBebida.EN_BARRA,
                DULCES_DONA_ROSA, 70, true));
        datos.add(new BebidaSinAlcohol("FSB-0005", "Chicha sin alcohol", 1000, 60, EstadoBebida.EN_BODEGA,
                CHICHERIA_EL_HUASO, 95, false));
        datos.add(new BebidaSinAlcohol("FSB-0006", "Jugo de Murta", 300, 0, EstadoBebida.AGOTADA,
                DULCES_DONA_ROSA, 60, false));
    }

    @Override
    public List<Bebida> listar() {
        return new ArrayList<>(datos);
    }

    @Override
    public void insertar(Bebida bebida) throws PersistenciaException {
        for (Bebida existente : datos) {
            if (existente.getCodigo().equals(bebida.getCodigo())) {
                throw new PersistenciaException("Ya existe una bebida con el código " + bebida.getCodigo() + ".");
            }
        }
        datos.add(bebida);
    }

    @Override
    public void actualizar(Bebida bebida) throws PersistenciaException {
        for (int i = 0; i < datos.size(); i++) {
            if (datos.get(i).getCodigo().equals(bebida.getCodigo())) {
                datos.set(i, bebida);
                return;
            }
        }
        throw new PersistenciaException("No existe la bebida " + bebida.getCodigo() + ".");
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        boolean eliminada = datos.removeIf(b -> b.getCodigo().equals(codigo));
        if (!eliminada) {
            throw new PersistenciaException("No existe la bebida " + codigo + ".");
        }
    }
}
