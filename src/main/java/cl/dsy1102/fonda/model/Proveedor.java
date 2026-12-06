package cl.dsy1102.fonda.model;

import java.util.Objects;

/**
 * [C4] Entidad relacionada: cada bebida tiene un proveedor y un proveedor
 * puede abastecer varias bebidas (relación uno a muchos).
 *
 * [IE 1.3.1] Atributos privados y tipados, constructor parametrizado y
 * métodos de acceso. La colaboración se da porque Bebida guarda una
 * referencia a un objeto Proveedor (no solo su id).
 *
 * Datos ficticios (C8): los proveedores no corresponden a empresas reales.
 *
 * [RF1] Un proveedor puede registrarse desde el formulario de bebida. Mientras
 * no se guarda en la base de datos su id es 0 (esNuevo() devuelve true); el
 * repositorio lo inserta y le asigna el id generado por la BD.
 */
public class Proveedor {

    public static final int LARGO_MAXIMO_NOMBRE = 60;

    private int id;
    private String nombre;
    private String comuna;

    /** Proveedor ya registrado (con id). */
    public Proveedor(int id, String nombre, String comuna) {
        setId(id);
        setNombre(nombre);
        setComuna(comuna);
    }

    /** [RF1] Proveedor nuevo, todavía sin id: lo asigna la base de datos. */
    public Proveedor(String nombre, String comuna) {
        this.id = 0;
        setNombre(nombre);
        setComuna(comuna);
    }

    /** Indica si el proveedor aún no se ha guardado. */
    public boolean esNuevo() {
        return id == 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new ValidacionException("proveedor", "El id del proveedor debe ser positivo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("proveedor", "El nombre del proveedor es obligatorio.");
        }
        if (nombre.trim().length() > LARGO_MAXIMO_NOMBRE) {
            throw new ValidacionException("proveedor",
                    "El nombre del proveedor admite hasta " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        if (comuna == null || comuna.isBlank()) {
            throw new ValidacionException("proveedor", "La comuna del proveedor es obligatoria.");
        }
        this.comuna = comuna.trim();
    }

    /**
     * Dos objetos Proveedor son el mismo proveedor si tienen el mismo id.
     * Sirve para que el ComboBox del formulario reconozca el proveedor de una
     * bebida aunque venga de otra consulta a la base de datos.
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Proveedor proveedor)) {
            return false;
        }
        if (esNuevo() || proveedor.esNuevo()) {
            return false; // dos proveedores sin guardar solo son iguales si son el mismo objeto
        }
        return id == proveedor.id;
    }

    @Override
    public int hashCode() {
        return esNuevo() ? System.identityHashCode(this) : Objects.hash(id);
    }

    /** El ComboBox muestra el texto de toString(). */
    @Override
    public String toString() {
        return nombre + " (" + comuna + ")";
    }
}
