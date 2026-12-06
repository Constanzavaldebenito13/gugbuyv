package cl.dsy1102.fonda.controller;

import cl.dsy1102.fonda.dao.PersistenciaException;
import cl.dsy1102.fonda.model.Bebida;

/**
 * Acción que el controlador principal entrega al formulario para guardar la
 * bebida (registrar o actualizar).
 *
 * Así el formulario puede mostrar en su propia ventana un rechazo del
 * repositorio (código repetido, R2, R3, error de BD) sin cerrarse ni perder
 * lo escrito, y sin conocer al repositorio: solo recibe "qué hacer al guardar".
 */
@FunctionalInterface
public interface GuardadoBebida {

    void guardar(Bebida bebida) throws PersistenciaException;
}
